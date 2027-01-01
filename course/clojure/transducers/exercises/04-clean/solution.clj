(def clean
  (comp (map str/trim)
        (remove str/blank?)
        (map str/lower-case)))
