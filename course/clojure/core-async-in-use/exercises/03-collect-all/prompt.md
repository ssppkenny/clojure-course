This is the pattern from the lesson: **one callback, a transducer and a reducing function**. Here the function is already written for you, and it has two faults. Fix them.

`(collect-all fetch-page xf rf init done)` asks `(fetch-page index callback)` for page 0, 1, 2 ... A page is a vector of items, and an **empty page** means the end. The items go through the transducer `xf` into the reducing function `rf` (start value `init`). At the end, `done` is called with the result. A pretend service `fake-pages` (four pages of five numbers, 0 to 19) and a helper `run-collect` are already defined. `run-collect` returns a vector `[result number-of-times-done-was-called]`.

**Fault 1: it does not stop.** With `(take 7)` in the transducer, the lesson's version still fetches every page, because `reduce` throws away the `reduced` signal. Use `(comp cat xf)` as the transducer: `cat` keeps the signal, and then you can test the result with `reduced?`. When it is `reduced?`, finish at once with the value inside (`@acc`).

**Fault 2: errors.** If the steps throw, or if a page arrives as an **exception** (`(instance? Throwable page)`) instead of a vector, call `done` **once** with `{:error message}` (`ex-message`), and fetch nothing more. Keep `done` itself **outside** the `try`, so that an exception from the callback is not caught by you.

```clojure example
(run-collect fake-pages (comp (filter even?) (map inc)) conj [])
; => [[1 3 5 7 9 11 13 15 17 19] 1]

(run-collect fake-pages (take 3) conj [])
; => [[0 1 2] 1]
```
