Write `mount!`. It takes three things: an **atom** `state`, a **root component** `root` (a function of one argument: the **value** inside the atom, not the atom), and a **render function** `render!` of one argument, which draws.

- It draws once at once, and again after every change of the atom.
- "Drawing" means calling `(render! (html (expand [root value])))`, where `value` is the current value of the atom. (`html` turns hiccup into a string and `expand` turns components into plain hiccup; both are defined.)
- It returns `nil`.

To see what it does, let the root be a function that makes a paragraph, and let `render!` collect the strings in a vector:

```clojure example
(let [state (atom 1)
      out (atom [])]
  (mount! state (fn [n] [:p "n=" n]) #(swap! out conj %))
  (swap! state inc)
  (swap! state inc)
  @out)
; => ["<p>n=1</p>" "<p>n=2</p>" "<p>n=3</p>"]

(mount! (atom 0) (fn [n] [:p n]) (fn [_] nil))
; => nil
```
