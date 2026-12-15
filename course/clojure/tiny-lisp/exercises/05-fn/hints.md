**Tools:** the `fn` clause in the `case`, and `zipmap` and `merge` in `apply-fn`.

```clojure
(zipmap '[x y] [1 2])             ; => {x 1, y 2}
(merge {:a 1 :b 2} {:b 3})        ; => {:a 1, :b 3}
```

## Steps

1. The `fn` clause: destructure `[params body] more` and return `{:params params :body body :env env}`.
2. In `apply-fn`, if `(map? f)`, evaluate `(:body f)` in `(merge (:env f) (zipmap (:params f) args))`.
3. Otherwise `(apply f args)` as before.
