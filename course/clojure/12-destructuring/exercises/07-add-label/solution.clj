(defn add-label [{:keys [name qty]
                  :or {name "item"}
                  :as item}]
  (assoc item :label (str qty " x " name)))
