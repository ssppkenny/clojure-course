`world0` and the numbers `player-speed`, `bullet-speed` and `enemy-speed` are defined (see the last exercise). A **bullet** is an entity `{:x :y :w :h}` in the vector `:bullets` of the world. Write the system `fire-system`: it takes a world and `dt` and returns a world.

- If `:pressed` contains `:fire` and there is **no bullet** yet (`:bullets` is empty), add a bullet at the **end** of `:bullets`: `{:x px :y (py - 1) :w 1 :h 1}`, where `px` and `py` are the `:x` and `:y` of the player: it starts just above the player.
- In every other case (not firing, or a bullet is already flying) return the world as it is.

```clojure example
(:bullets (fire-system (assoc world0 :pressed #{:fire}) 1))
; => [{:x 10, :y 8, :w 1, :h 1}]

(:bullets (fire-system world0 1))
; => []

(:bullets (fire-system (assoc world0 :pressed #{:fire} :bullets [{:x 3 :y 4 :w 1 :h 1}]) 1))
; => [{:x 3, :y 4, :w 1, :h 1}]
```
