(ns clojure-course.eval
  "Runs learner code in a separate worker JVM (prepl over a localhost socket)."
  (:require [clojure.edn :as edn]
            [clojure.string :as str])
  (:import (java.lang ProcessBuilder$Redirect)
           (java.io BufferedReader InputStreamReader OutputStreamWriter PushbackReader StringReader)
           (java.net Socket)))

(defonce ^:private lock (Object.))
(defonce ^:private state (atom nil)) ; {:proc :socket :reader :writer}

(defn- kill! []
  (when-let [{:keys [^Process proc ^Socket socket]} @state]
    (reset! state nil)
    (try (.close socket) (catch Exception _))
    (.destroyForcibly proc)))

(defn stop! [] (locking lock (kill!)))

(defn- start! []
  (let [java (str (System/getProperty "java.home") "/bin/java")
        cp (System/getProperty "java.class.path")
        ;; async stack traces from learner code go to a log, not the console
        ;; SQLite loads native code; newer Java warns about that unless told it is intended
        options (if (>= (.feature (Runtime/version)) 17) ["--enable-native-access=ALL-UNNAMED"] [])
        pb (doto (ProcessBuilder. ^java.util.List (vec (concat [java] options ["-cp" cp "clojure.main" "-m" "clojure-course.worker"])))
             (.redirectError (ProcessBuilder$Redirect/appendTo (java.io.File. "worker.log"))))
        proc (.start pb)
        out (BufferedReader. (InputStreamReader. (.getInputStream proc)))
        line (deref (future (.readLine out)) 60000 nil)]
    (when-not line
      (.destroyForcibly proc)
      (throw (ex-info "worker JVM did not start" {})))
    (let [socket (Socket. "127.0.0.1" (Integer/parseInt (str/trim line)))
          w {:proc proc
             :socket socket
             :reader (BufferedReader. (InputStreamReader. (.getInputStream socket)))
             :writer (OutputStreamWriter. (.getOutputStream socket))}]
      (reset! state w)
      w)))

(defonce ^:private hook
  (.addShutdownHook (Runtime/getRuntime) (Thread. ^Runnable stop!)))

(defn- worker [] (or @state (start!)))

(defn- unbalanced?
  "True if code ends inside an unfinished form (the reader would wait forever)."
  [code]
  (try
    (with-open [r (PushbackReader. (StringReader. code))]
      (binding [*read-eval* false]
        (loop []
          (when-not (identical? ::eof (read {:eof ::eof :read-cond :allow} r))
            (recur)))))
    false
    (catch Exception e
      (boolean (re-find #"EOF" (str (ex-message e)))))))

(defn- cause [val]
  (try (or (:cause (edn/read-string {:default (fn [_ v] v)} val)) val)
       (catch Exception _ val)))

(defn- eval-code!
  "Send code, read replies up to a sentinel. Returns
  {:status :ok|:error|:timeout|:crashed, :value, :out, :err, :error}. Call under lock."
  [code timeout-ms]
  (let [{:keys [reader writer]} (worker)
        sentinel (keyword "course" (str "done-" (random-uuid)))
        sentinel-str (pr-str sentinel)]
    (.write writer (str code "\n" sentinel-str "\n"))
    (.flush writer)
    (let [f (future
              (loop [acc {:out "" :err "" :status :ok}]
                (if-let [line (.readLine reader)]
                  (let [m (edn/read-string line)]
                    (case (:tag m)
                      :ret (cond
                             (= (:val m) sentinel-str) acc
                             (:exception m) (recur (assoc acc :status :error :error (cause (:val m))))
                             :else (recur (assoc acc :value (:val m))))
                      :out (recur (update acc :out str (:val m)))
                      :err (recur (update acc :err str (:val m)))
                      (recur acc)))
                  (assoc acc :status :crashed))))
          r (deref f timeout-ms ::timeout)]
      (cond
        (= r ::timeout)
        (do (future-cancel f) (kill!)
            {:status :timeout :out "" :err ""
             :error (str "Timed out after " timeout-ms " ms. Check for an infinite loop or a take that never gets a value.")})
        (= (:status r) :crashed)
        (do (kill!) (assoc r :error "The worker process stopped unexpectedly."))
        :else r))))

(defn- ns-sym [ex-key] (symbol (str "ex." (str/replace ex-key #"[^A-Za-z0-9]+" "-"))))

(defn- prepare! [ex-key setup]
  (let [n (ns-sym ex-key)]
    (eval-code! (str "(clojure-course.worker/fresh-ns! '" n ")\n" setup) 30000)))

(defn- load-learner [ex-key setup code timeout-ms]
  (cond
    (unbalanced? code)
    {:status :error :out "" :err ""
     :error "The code ends inside an unfinished form. Check your parentheses."}
    :else
    (let [p (prepare! ex-key setup)]
      (if (= :ok (:status p))
        (eval-code! code timeout-ms)
        p))))

(defn run-code!
  "Fresh namespace, setup, learner code. Returns the eval result map."
  [ex-key setup code timeout-ms]
  (locking lock (load-learner ex-key setup code timeout-ms)))

(defn steps!
  "Run the learner's code and report the values along its threading pipelines. calls are
  forms that use the code, for pipelines the code itself doesn't reach.
  {:status :ok|:error|:timeout|:crashed, :error, :out, :pipelines [{:kind :call :steps [{:label :value :error}]}]}"
  [ex-key setup code calls timeout-ms]
  (if (unbalanced? code)
    {:status :error :out "" :pipelines []
     :error "The code ends inside an unfinished form. Check your parentheses."}
    (locking lock
      (let [r (load-learner ex-key setup
                            (str "(clojure-course.worker/run-steps " (pr-str code) " '" (pr-str (vec calls)) ")")
                            timeout-ms)]
        (if (= :ok (:status r))
          (let [{:keys [error pipelines]} (edn/read-string (:value r))]
            (assoc r :error error :pipelines pipelines :status (if error :error :ok)))
          (assoc r :pipelines []))))))

(def ^:private scratch-libraries
  ;; the data libraries take seconds to load, so only when the pad uses them
  [[#"\btc/|tablecloth" "(require '[tablecloth.api :as tc])"]
   [#"\bk/" "(require '[kixi.stats.core :as k])"]
   [#"\bcsv/" "(require '[clojure.data.csv :as csv])"]
   [#"\bsql/" "(require '[honey.sql :as sql])"]
   [#"\bh/" "(require '[honey.sql.helpers :as h])"]
   [#"\bjdbc/" "(require '[next.jdbc :as jdbc])"]
   [#"\brs/" "(require '[next.jdbc.result-set :as rs])"]])

(defn- scratch-setup
  "Required before the pad's code, with the generous time limit of a setup."
  [code]
  (str/join "\n"
            (cons "(require '[clojure.string :as str] '[clojure.set :as set] '[clojure.repl :refer [doc source apropos find-doc]])"
                  (for [[used setup] scratch-libraries :when (re-find used code)] setup))))

(defn scratch!
  "Run the Scratchpad's forms, each with its own result.
  {:status :ok|:error|:timeout|:crashed, :error, :forms [{:source :value :out :error}], :skipped n}"
  [code timeout-ms]
  (if (unbalanced? code)
    {:status :error :forms []
     :error "The code ends inside an unfinished form. Check your parentheses."}
    (locking lock
      (let [r (load-learner "scratch/pad" (scratch-setup code)
                            (str "(clojure-course.worker/run-each " (pr-str code) ")")
                            timeout-ms)]
        (if (= :ok (:status r))
          (merge (select-keys r [:status]) (edn/read-string (:value r)))
          (assoc r :forms []))))))

(defn scratch-steps!
  "The Steps button of the Scratchpad."
  [code timeout-ms]
  (steps! "scratch/pad" (scratch-setup code) code [] timeout-ms))

(defn- check-form [{:keys [name expect actual]}]
  (str "(clojure-course.worker/run-check " (pr-str name)
       " (fn [] " (pr-str expect) ") (fn [] " (pr-str actual) "))"))

(defn check-code!
  "Run the learner's code, then each check. Returns
  {:status :ok|:error|:timeout|:crashed, :error, :out, :results [{:name :ok? :expect :got :error}], :pass? bool}."
  [ex-key setup code checks timeout-ms]
  (locking lock
    (let [r (load-learner ex-key setup code timeout-ms)]
      (if-not (= :ok (:status r))
        (assoc r :pass? false :results [])
        ;; the learner's code may have switched namespace (ns): checks run in the exercise's own
        (loop [[c & more] (do (eval-code! (str "(in-ns '" (ns-sym ex-key) ")") 10000) checks)
               results []]
          (if-not c
            (assoc r :results results :pass? (every? :ok? results))
            (let [cr (eval-code! (check-form c) timeout-ms)]
              (case (:status cr)
                :ok (recur more (conj results
                                      (try (edn/read-string (:value cr))
                                           (catch Exception e {:name (:name c) :ok? false :error (str "bad check result: " (ex-message e))}))))
                :error (recur more (conj results {:name (:name c) :ok? false :error (:error cr)}))
                ;; timeout or crash: the worker is gone, stop here
                (assoc cr :pass? false :results results)))))))))
