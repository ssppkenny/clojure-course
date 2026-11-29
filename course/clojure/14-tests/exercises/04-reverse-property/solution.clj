(defn check-reverse-twice []
  (tc/quick-check 100
    (prop/for-all [v (gen/vector gen/int)]
      (= v (reverse (reverse v))))))
