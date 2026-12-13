(defn describe [xs]
  (transduce identity
             (fuse {:min k/min
                    :max k/max
                    :mean k/mean
                    :sd k/standard-deviation-p})
             xs))
