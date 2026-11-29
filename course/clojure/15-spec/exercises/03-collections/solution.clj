(def coll-of-strings (s/coll-of string?))
(def name-score-pairs (s/cat :n1 string? :s1 number? :n2 string? :s2 number?))
