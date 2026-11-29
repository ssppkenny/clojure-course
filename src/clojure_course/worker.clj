(ns clojure-course.worker
  "Entry point of the worker JVM. It runs a prepl on localhost and prints its port.
  Learner code is evaluated here, never in the server JVM, so a runaway loop
  can be stopped by killing this process."
  (:require [clojure.core.async :as a]
            [clojure.core.server :as server]
            [clojure.spec.alpha :as s]
            [clojure.spec.gen.alpha]
            [clojure.spec.test.alpha]
            [clojure.test :as t]
            ;; preloaded so that the first Check of a spec or test.check exercise is not slow
            [clojure.test.check]
            [clojure.test.check.clojure-test]
            [clojure.test.check.generators]
            [clojure.test.check.properties]))

(defn takes-within
  "Take one value from ch, or :timed-out after ms (default 1000). Never hangs a check."
  ([ch] (takes-within ch 1000))
  ([ch ms]
   (let [limit (a/timeout ms)
         [v port] (a/alts!! [ch limit])]
     (if (= port limit) :timed-out v))))

(defonce ^:private before (atom nil))       ; namespaces that existed before the last session started
(defonce ^:private specs-before (atom nil)) ; keys of the spec registry before the last session started

(defn fresh-ns!
  "Starts a clean session for one exercise. Every namespace that the previous session
  created (the exercise's own, and any the learner made with ns or loaded with require)
  is removed, and also forgotten by require, so a stale definition can never make a later
  attempt pass. Then creates ns-sym, refers clojure.core into it and makes it current."
  [ns-sym]
  ;; the spec registry is JVM-wide: forget what the previous session registered
  (when-let [b @specs-before]
    (doseq [k (remove b (keys (s/registry)))]
      (s/def-impl k nil nil)))
  (reset! specs-before (set (keys (s/registry))))
  (let [loaded-libs @#'clojure.core/*loaded-libs*]
    (doseq [n (when-let [b @before] (remove b (all-ns)))
            :let [sym (ns-name n)]]
      (remove-ns sym)
      (dosync (alter loaded-libs disj sym)))
    (reset! before (set (all-ns)))
    (let [n (create-ns ns-sym)]
      (binding [*ns* n] (refer 'clojure.core))
      (in-ns ns-sym))))

(defn run-learner-tests
  "Runs the clojure.test tests defined in the current namespace, silently.
  Returns the summary map {:test :pass :fail :error :type :out}, where :out is the report text."
  []
  (let [w (java.io.StringWriter.)
        summary (binding [t/*test-out* w] (t/run-tests *ns*))]
    (assoc summary :out (str w))))

(def ^:private max-items 100)

(defn show
  "pr-str that is safe for infinite lazy sequences: shows at most 100 items of a collection."
  [x]
  (binding [*print-length* max-items] (pr-str x)))

(defn run-check
  "Run one check. expect-fn and actual-fn are thunks. Always returns a map of strings."
  [check-name expect-fn actual-fn]
  (try
    (let [expect (expect-fn)
          actual (actual-fn)]
      {:name check-name
       :ok? (= expect actual)
       :expect (show expect)
       :got (show actual)})
    (catch Throwable t
      {:name check-name
       :ok? false
       :error (or (ex-message t) (str (class t)))})))

(defn- warm-up! []
  (try (doall (s/exercise int? 1)) (catch Throwable _)))

(defn -main [& _]
  (warm-up!)
  (let [ss (server/start-server {:name "course"
                                 :address "127.0.0.1"
                                 :port 0
                                 :accept 'clojure.core.server/io-prepl
                                 ;; values are printed by `show`, so an infinite sequence can't hang a Run
                                 :args [:valf show]})]
    (println (.getLocalPort ss))
    (flush)
    ;; the parent holds our stdin: when it dies, so do we
    (let [in System/in]
      (while (not= -1 (.read in)))
      (System/exit 0))))
