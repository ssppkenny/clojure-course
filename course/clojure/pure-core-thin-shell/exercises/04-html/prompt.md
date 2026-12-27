Write `html`. It takes a **state** (a map) and returns a **string**: the HTML text of what `view` returns for that state.

`view` is defined (it returns hiccup, as in exercise 2), and `h` is the short name of the library `hiccup2.core`. The function `h/html` turns hiccup into a special HTML object, and `str` turns that object into an ordinary string.
The HTML object does not print as text, so always finish with `str`. For a small piece of hiccup:

```clojure example
(str (h/html [:p {:class "x"} "hi"]))
; => "<p class=\"x\">hi</p>"

(html {:temp 18 :target 21 :heating? false})
; => "<div class=\"thermostat\"><p>Now: 18</p><p>Target: 21</p><p class=\"off\">Idle</p></div>"
```
