`expand`, `html` (hiccup to a string), and the components `player-cards` and `app` are defined. Write `mount!`, which takes an atom `state`, a root component `root` (a function of the **value** of the atom) and a function `render!` of one argument. It draws once at once, and again after every
change of the atom: drawing means calling `(render! (html (expand [root value])))`. It returns `nil`.
