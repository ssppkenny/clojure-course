(def between-10-and-100
  (s/and number? #(> % 10) #(< % 100)))
