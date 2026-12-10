(defn neighbours [grid [r c]]
  (for [[dr dc] [[-1 0] [1 0] [0 -1] [0 1]]
        :let [pos [(+ r dr) (+ c dc)]]
        :when (= \. (get-in grid pos))]
    pos))

(defn shortest-path [grid]
  (let [goal [(dec (count grid)) (dec (count (first grid)))]]
    (loop [queue (conj clojure.lang.PersistentQueue/EMPTY [[0 0] 0])
           seen #{[0 0]}]
      (when-let [[pos dist] (peek queue)]
        (if (= pos goal)
          dist
          (let [fresh (remove seen (neighbours grid pos))]
            (recur (into (pop queue) (map #(vector % (inc dist)) fresh))
                   (into seen fresh))))))))
