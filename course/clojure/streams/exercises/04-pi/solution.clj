(def pi-stream
  (reductions + (map / (cycle [4.0 -4.0]) (iterate #(+ % 2) 1))))
