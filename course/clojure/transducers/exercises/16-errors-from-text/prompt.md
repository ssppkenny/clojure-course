`clojure.string` is available as `str/`. Write `errors-from-text`. It takes `text`, a **string with one log line per line** (separated by `\n`), and `n` (a number). Every line is a **level word**, a space, and a **message**, such as `"ERROR disk full"`. Return a **vector** with the **messages** of the first `n` lines whose level is `"ERROR"`, in order.

Read the text line by line with `line-seq`, on a reader made like this (this part is given, and `with-open` closes it for you): `(java.io.BufferedReader. (java.io.StringReader. text))`. Do **all the work inside `with-open`**, so the result must be collected (with `into`) before it closes.

The steps, in this order:

1. split each line into two parts at the first space: `(str/split line #" " 2)` gives `["ERROR" "disk full"]`,
2. keep the splits whose first part is `"ERROR"`,
3. take the message, the second part. A line with no message should give nothing: use `keep`, which drops `nil` results,
4. `(take n)`.

```clojure example
(errors-from-text "INFO started\nERROR disk full\nINFO ok\nERROR no network\nERROR late" 2)
; => ["disk full" "no network"]

(errors-from-text "INFO a\nINFO b" 3)
; => []

(str/split "ERROR disk full" #" " 2)
; => ["ERROR" "disk full"]
```
