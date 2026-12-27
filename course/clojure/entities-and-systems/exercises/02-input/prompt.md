A **world** is a map with all the state of the game. These keys matter here: `:pressed` (a **set** of the keys held down, such as `#{:left :fire}`), `:width` (the width of the field) and `:player` (an entity `{:x :y :w :h}`). The number `player-speed` is `2`. `world0` is a whole world:

```clojure
{:width 20 :height 10 :pressed #{} :score 0 :game-over? false
 :player {:x 10 :y 9 :w 1 :h 1}
 :bullets []
 :enemies [{:x 5 :y 1 :w 1 :h 1} {:x 10 :y 1 :w 1 :h 1} {:x 15 :y 1 :w 1 :h 1}]}
```

A **system** is a function `(fn [world dt] new-world)`: `dt` is the time that has passed (a number). Write the system `input-system`. It moves the player and changes nothing else.

- `dx` is `-1` if `:left` is pressed, plus `1` if `:right` is pressed. (Both pressed cancel out: `dx` is 0.)
- The new `:x` of the player is `x + dx × player-speed × dt`, but never less than `0` and never more than `width − w` (the player must stay in the field).

```clojure example
(:player (input-system (assoc world0 :pressed #{:left}) 1))
; => {:x 8, :y 9, :w 1, :h 1}

(:player (input-system (assoc world0 :pressed #{:left :right}) 1))
; => {:x 10, :y 9, :w 1, :h 1}

(:player (input-system (assoc world0 :pressed #{:right}) 0.5))
; => {:x 11.0, :y 9, :w 1, :h 1}

(:player (input-system (assoc-in (assoc world0 :pressed #{:left}) [:player :x] 0) 1))
; => {:x 0, :y 9, :w 1, :h 1}
```
