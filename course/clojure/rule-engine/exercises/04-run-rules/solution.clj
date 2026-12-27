(defn run-rules [rules facts]
  (loop [fs (set facts)]
    (let [new (into #{} (mapcat #(fire-rule % fs)) rules)]
      (if (empty? new) fs (recur (into fs new))))))
