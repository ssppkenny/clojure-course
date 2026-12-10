(defn neighbours [grid [r c]]
  (for [[dr dc] [[-1 0] [1 0] [0 -1] [0 1]]
        :let [pos [(+ r dr) (+ c dc)]]
        :when (= \. (get-in grid pos))]
    pos))

(defn shortest-path [grid]
  nil) ; your code
