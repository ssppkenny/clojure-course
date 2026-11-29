(defn bump-count [stats]
  (update stats :count inc))

(defn bump-visits [place]
  (update-in place [:stats :visits] inc))
