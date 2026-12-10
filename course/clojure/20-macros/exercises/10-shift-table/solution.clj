(defmacro shift-table [n]
  (let [codes (range 97 123)]
    (zipmap (map char codes)
            (map #(char (+ 97 (mod (+ (- % 97) n) 26))) codes))))

(defn rot13 [s]
  (apply str (map #(get (shift-table 13) % %) s)))
