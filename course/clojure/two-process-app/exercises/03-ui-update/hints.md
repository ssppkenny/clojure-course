**Tools:** `case`, destructuring `[kind arg]`, `if-let`, `assoc`, `:ok` and `:error` as functions.

```clojure
(if-let [v (:ok {:ok 5})] [:yes v] [:no])         ; => [:yes 5]
(if-let [v (:ok {:error "x"})] [:yes v] [:no])    ; => [:no]
```

## Steps

1. `(case kind :load ... :loaded ... state)`.
2. `:loaded`: `(if-let [track (:ok arg)] (assoc state :status :ready :track track :error nil) (assoc state :status :error :track nil :error (:error arg)))`.
