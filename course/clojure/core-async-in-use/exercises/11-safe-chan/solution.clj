(defn safe-chan [n xf]
  (chan n xf (fn [e] {:error (ex-message e)})))
