(defn item-desc [{:keys [name qty unit]}]
  (str name ": " qty " " unit))
