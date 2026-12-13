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

(defn- library?
  "True for a namespace that comes from a file on the classpath."
  [sym]
  (let [path (.replace (.replace (name sym) \- \_) \. \/)]
    (boolean (some #(.getResource (.getContextClassLoader (Thread/currentThread)) (str path %))
                   [".clj" ".cljc" "__init.class"]))))

(defn fresh-ns!
  "Starts a clean session for one exercise. Every namespace that the previous session
  created (the exercise's own, and any the learner made with ns) is removed, and also
  forgotten by require, so a stale definition can never make a later attempt pass.
  Libraries stay loaded: a precompiled one cannot be loaded again once removed.
  Then creates ns-sym, refers clojure.core into it and makes it current."
  [ns-sym]
  ;; the spec registry is JVM-wide: forget what the previous session registered
  (when-let [b @specs-before]
    (doseq [k (remove b (keys (s/registry)))]
      (s/def-impl k nil nil)))
  (reset! specs-before (set (keys (s/registry))))
  (let [loaded-libs @#'clojure.core/*loaded-libs*]
    (doseq [n (when-let [b @before] (remove b (all-ns)))
            :let [sym (ns-name n)]
            :when (not (library? sym))]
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

(defn- replace-symbols [renames form]
  (cond
    (symbol? form) (get renames form form)
    (seq? form) (apply list (map #(replace-symbols renames %) form))
    (vector? form) (mapv #(replace-symbols renames %) form)
    :else form))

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

;; --- Steps: the values along threading pipelines --------------------------------

(def ^:private threading
  '{-> :first, some-> :first, ->> :last, some->> :last, as-> :as})

(defonce ^:private pipelines (atom []))  ; per pipeline: {:labels [...] :values {i printed} :errors {i msg}}
(defonce ^:private current-call (atom nil))

(defn- clip [s] (if (< 400 (count s)) (str (subs s 0 400) " ...") s))

(defn- record! [id i v]
  (let [[printed error] (try [(clip (show v)) nil]
                             (catch Throwable t [nil (or (ex-message t) (str (class t)))]))]
    ;; only the first time through: a pipeline inside a map or a loop runs many times
    (swap! pipelines update id
           (fn [p]
             (if (or (get-in p [:values i]) (get-in p [:errors i]))
               p
               (cond-> (assoc p :call (get p :call @current-call))
                 printed (assoc-in [:values i] printed)
                 error (assoc-in [:errors i] error))))))
  v)

(defn tap-first [v id i] (record! id i v))
(defn tap-last [id i v] (record! id i v))

(defn- readable
  "A form as the learner wrote it: the reader turns #() and @ into longer forms."
  [form]
  (cond
    (and (seq? form) (= 'fn* (first form)) (vector? (second form)))
    (let [[_ params body] form
          names (if (= 1 (count params)) ["%"] (map #(str "%" (inc %)) (range (count params))))
          renames (zipmap params (map symbol names))]
      (symbol (str "#" (pr-str (readable (replace-symbols renames body))))))
    (and (seq? form) (= 'clojure.core/deref (first form))) (symbol (str "@" (pr-str (readable (second form)))))
    (seq? form) (apply list (map readable form))
    (vector? form) (mapv readable form)
    :else form))

(defn- operator [form]
  (let [h (first form)]
    (when (and (symbol? h) (contains? #{nil "clojure.core"} (namespace h)))
      (symbol (name h)))))

(declare instrument)

(defn- instrument-pipeline [[op x & more :as form] kind]
  (let [id (count @pipelines)
        [as-name steps] (if (= kind :as) [(first more) (rest more)] [nil more])
        _ (swap! pipelines conj {:kind (str (operator form))
                                 :labels (vec (map #(pr-str (readable %)) (cons x steps)))})
        tap (fn [i] (case kind
                      :first (list `tap-first id i)
                      :last (list `tap-last id i)
                      :as (list `tap-last id i as-name)))
        body (mapcat (fn [i s] [(instrument s) (tap (inc i))]) (range) steps)]
    (with-meta (apply list op (instrument x) (concat (when (= kind :as) [as-name]) [(tap 0)] body))
      (meta form))))

(defn- instrument
  "The form with a tap after every step of every threading pipeline in it."
  [form]
  (let [keep-meta #(with-meta % (meta form))]
    (cond
      (seq? form) (cond
                    (= 'quote (first form)) form
                    (and (threading (operator form)) (next form))
                    (instrument-pipeline form (threading (operator form)))
                    :else (keep-meta (apply list (map instrument form))))
      (vector? form) (keep-meta (mapv instrument form))
      (set? form) (keep-meta (set (map instrument form)))
      (and (map? form) (not (record? form)))
      (keep-meta (into (empty form) (for [[k v] form] [(instrument k) (instrument v)])))
      :else form)))

(defn- unvisited? [] (some #(empty? (:values %)) @pipelines))

(defn- report [error]
  {:error error
   :pipelines (vec (for [{:keys [kind labels values errors call]} @pipelines]
                     {:kind kind
                      :call call
                      :steps (vec (map-indexed (fn [i label]
                                                 {:label label :value (get values i) :error (get errors i)})
                                               labels))}))})

(defn- failed-step!
  "The step after the last one that gave a value is where the exception came from."
  [message]
  (swap! pipelines
         (fn [ps]
           (mapv (fn [{:keys [labels values errors] :as p}]
                   (let [i (count values)]
                     (if (and (pos? i) (< i (count labels)) (empty? errors))
                       (assoc-in p [:errors i] message)
                       p)))
                 ps))))

(defn run-steps
  "Evaluate the learner's code with every pipeline tapped. If some pipeline was not reached,
  try the calls of the exercise's checks until all are."
  [code calls]
  (reset! pipelines [])
  (reset! current-call nil)
  (let [r (java.io.StringReader. code)
        reader (clojure.lang.LineNumberingPushbackReader. r)
        message (fn [^Throwable t] (or (ex-message (ex-cause t)) (ex-message t) (str (class t))))]
    (try
      (loop []
        (let [form (binding [*read-eval* false] (read {:eof ::eof} reader))]
          (when-not (= ::eof form)
            (eval (instrument form))
            (recur))))
      (loop [[call & more] calls]
        (when (and call (unvisited?))
          (reset! current-call (pr-str (readable call)))
          (let [before (mapv :values @pipelines)]
            (try (eval call)
                 (catch Throwable t
                   ;; only report a failure that happened inside a pipeline this call entered
                   (when (not= before (mapv :values @pipelines))
                     (failed-step! (message t))))))
          (recur more)))
      (report nil)
      (catch Throwable t
        (failed-step! (message t))
        (report (message t))))))

;; --- the Scratchpad: every expression with its own result -------------------------

(defn- shorten [s] (if (< 2000 (count s)) (str (subs s 0 2000) " ...") s))

(defn- run-form [form]
  (let [out (java.io.StringWriter.)
        result (try (binding [*out* out *err* out]
                      ;; printing the value is what realizes a lazy sequence, so it belongs here
                      {:value (shorten (show (eval form)))})
                    (catch Throwable t
                      {:error (or (ex-message (ex-cause t)) (ex-message t) (str (class t)))}))]
    (assoc result :out (shorten (str out)))))

(defn run-each
  "Evaluate the forms one by one and stop at the first that throws.
  {:forms [{:source :value :out :error}], :skipped number-of-forms-not-run}"
  [code]
  (let [reader (clojure.lang.LineNumberingPushbackReader. (java.io.StringReader. code))
        next-form #(try (binding [*read-eval* false] (read+string {:eof ::eof} reader))
                        (catch Throwable t [::unreadable (or (ex-message (ex-cause t)) (ex-message t))]))]
    (loop [done []]
      (let [[form source] (next-form)]
        (cond
          (= ::eof form) {:forms done :skipped 0}
          (= ::unreadable form) {:forms (conj done {:source "" :out "" :error source}) :skipped 0}
          :else (let [;; comments above an expression are not part of what is shown with its result
                      source (.replaceFirst ^String source "\\A(?:\\s*;[^\\n]*\\n)+\\s*" "")
                      result (assoc (run-form form) :source source)
                      done (conj done result)]
                  (if (:error result)
                    {:forms done
                     :skipped (count (take-while #(not (#{::eof ::unreadable} (first %))) (repeatedly next-form)))}
                    (recur done))))))))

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
