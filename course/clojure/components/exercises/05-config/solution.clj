(defn deep-merge [& maps]
  (apply merge-with
         (fn [a b] (if (and (map? a) (map? b)) (deep-merge a b) b))
         maps))

(defn load-config [defaults text env]
  (let [env-config (cond-> {}
                     (env "PORT") (assoc :port (parse-long (env "PORT"))))]
    (deep-merge defaults (clojure.edn/read-string text) env-config)))
