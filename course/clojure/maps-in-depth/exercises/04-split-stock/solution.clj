(defn split-stock [inv wanted]
  [(select-keys inv wanted)
   (apply dissoc inv wanted)])
