(ns clojure-course.core
  (:require [clojure-course.server :as server])
  (:gen-class))

(defn -main
  "Usage: lein run [port]. Set COURSE_RELOAD=1 to re-read lessons on every request."
  [& [port]]
  (let [port (if port (parse-long port) 8080)]
    (server/start! {:port port :reload? (some? (System/getenv "COURSE_RELOAD"))})
    (println (str "Clojure course on http://127.0.0.1:" port "/ (localhost only)"))))
