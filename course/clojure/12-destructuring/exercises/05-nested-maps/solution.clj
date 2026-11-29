(defn city-summary [{name :name
                     {code :code} :country
                     {people :population} :stats}]
  (str name " (" code "), population " people))
