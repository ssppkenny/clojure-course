(defprotocol Switch
  (turn-on [s])
  (turn-off [s]))

(def lamp
  (reify Switch
    (turn-on [this] :on)
    (turn-off [this] :off)))

(def jammed
  (reify Switch
    (turn-on [this] :on)))
