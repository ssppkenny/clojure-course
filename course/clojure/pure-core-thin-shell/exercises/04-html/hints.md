**Tools:** `h/html`, `str`, `view`.

```clojure
(str (h/html [:p {:class "x"} "hi"]))      ; => "<p class=\"x\">hi</p>"
```

## Steps

1. `(view state)` is the hiccup.
2. `(h/html hiccup)` makes a special HTML object, and `str` turns it into a string.
