(defn event->json [event]
  (json/write-str event))

(defn json->event [text]
  (-> (json/read-str text :key-fn keyword)
      (update :kind keyword)
      (update :tags set)
      (update :at #(java.time.Instant/parse %))))
