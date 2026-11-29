(def name-gen (gen/such-that seq gen/string-alphanumeric))
(def light-gen (gen/elements ["sun" "shade" "part-shade"]))

(def plant-gen
  (gen/hash-map :name name-gen :light light-gen :height gen/s-pos-int))
