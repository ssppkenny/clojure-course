(defn hypotenuse [a b]
  (Math/sqrt (+ (* a a) (* b b))))

(def biggest-int Integer/MAX_VALUE)

(defn join-path [dir file]
  (str dir java.io.File/separator file))
