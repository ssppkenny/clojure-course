(defn fire-rule [{:keys [given where then]} facts]
  (->> (match-patterns given facts {})
       (filter (or where (constantly true)))
       (mapcat then)
       distinct
       (remove (set facts))
       vec))
