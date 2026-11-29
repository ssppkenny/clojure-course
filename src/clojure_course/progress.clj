(ns clojure-course.progress
  "Per-exercise progress in one EDN file (single local learner)."
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]))

(def ^:private file (io/file (or (System/getenv "COURSE_PROGRESS") "progress.edn")))

(defonce ^:private state
  (atom (if (.exists file) (edn/read-string (slurp file)) {})))

(defn get-progress [k] (get @state k {}))

(defn update! [k f & args]
  (let [new (apply swap! state update k (fnil f {}) args)]
    (spit file (pr-str new))
    (get new k)))

(defn solved? [k] (boolean (:solved? (get-progress k))))
