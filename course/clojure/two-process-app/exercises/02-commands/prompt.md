`disk` is a map from a **file name** (a string) to a vector of **samples** (numbers). It stands for the files that only the backend may read:

```clojure
{"kick.wav" [0.1 0.9 0.8 0.2]
 "silence.wav" [0 0 0 0]}
```

Write `commands`: a **map** from a keyword to a function. Each function takes one argument, a map. There are three entries:

- **`:list-tracks`** returns a **vector** of the file names, in alphabetical order (the argument is not used).
- **`:load-track`** takes `{:name n}` and returns the map `{:name n :samples samples}`. If there is no such file, it throws `(ex-info "no such file: nope.wav" {...})`: the message is `"no such file: "` followed by the name.
- **`:info`** takes `{:name n}` and returns `{:name n :length count :peak p}`: the number of samples, and `p`, the biggest **absolute value** of the samples, as a **double**. It throws the same error for a missing file.

```clojure example
((:list-tracks commands) {})
; => ["kick.wav" "silence.wav"]

((:load-track commands) {:name "kick.wav"})
; => {:name "kick.wav", :samples [0.1 0.9 0.8 0.2]}

((:info commands) {:name "kick.wav"})
; => {:name "kick.wav", :length 4, :peak 0.9}

((:info commands) {:name "silence.wav"})
; => {:name "silence.wav", :length 4, :peak 0.0}

(try ((:info commands) {:name "nope.wav"}) (catch Exception e (ex-message e)))
; => "no such file: nope.wav"
```
