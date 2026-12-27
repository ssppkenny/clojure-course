(defn form-view [form]
  (let [errs (errors form)]
    (into [:form {:class "add"}]
          (concat (map (fn [e] [:p {:class "error"} e]) errs)
                  [[:button {:disabled (boolean (seq errs))} "Add"]]))))
