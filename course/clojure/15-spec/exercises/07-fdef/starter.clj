(defn find-item [name items]
  (some #(when (= (:name %) name) %) items))

;; your code: fdef, then instrument
