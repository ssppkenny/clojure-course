**Tools:** `get-in`.

```clojure
(get-in {:a {:b {:c 1}}} [:a :b :c])         ; => 1
(get-in {:a {}} [:a :b :c])                  ; => nil          the path breaks: nil
(get-in {:a {}} [:a :b :c] "none")           ; => "none"       ...or your default
```

## Steps

1. The map is `user`. The path is `[:profile :address :city]`.
2. The third argument is the default: `"unknown"`.
