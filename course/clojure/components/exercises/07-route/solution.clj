(defn route [bus routes]
  (let [p (a/pub bus :type)]
    (doseq [[topic out] routes]
      (a/sub p topic out))
    p))
