In a two-process app, the **frontend** asks and the **backend** answers, and what travels between them is **data**. `commands` is the backend: a **map** from a command name (a keyword) to a function of one argument (a map). `disk` is a map from a file name to a vector of samples.
Write `invoke`. It takes a **command keyword** and an **argument map** and returns **data**, always a map:

- `{:ok value}` with the result of the command, when it works;
- `{:error message}` when the command throws an exception: the message is `(ex-message e)` (use `try` and `catch Exception e`);
- `{:error "unknown command: :delete-all"}` when there is no such command: the message is `"unknown command: "` followed by the keyword.

```clojure example
(invoke :list-tracks {})
; => {:ok ["kick.wav" "silence.wav"]}

(invoke :load-track {:name "silence.wav"})
; => {:ok {:name "silence.wav", :samples [0 0 0 0]}}

(invoke :load-track {:name "nope.wav"})
; => {:error "no such file: nope.wav"}

(invoke :delete-all {})
; => {:error "unknown command: :delete-all"}
```
