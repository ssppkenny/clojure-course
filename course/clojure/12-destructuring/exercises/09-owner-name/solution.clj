(def owner {:name "Ana" :city "Oslo"})

(def owner-name
  (let [{n :name} owner] n))
