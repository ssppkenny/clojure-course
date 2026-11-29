(def MIN-PASSWORD 8)
(def MAX-PASSWORD 64)

(defn valid-password-length? [password]
  (<= MIN-PASSWORD (count password) MAX-PASSWORD))
