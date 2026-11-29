(defn find-item [name items]
  (some #(when (= (:name %) name) %) items))

(s/fdef find-item
  :args (s/cat :name string?
               :items (s/coll-of map?)))

(st/instrument `find-item)
