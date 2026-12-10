`Coin` is a record, so it also behaves as a map: `(map? (->Coin 250))` is true and `(assoc coin :colour "gold")` works. Coins
in this program should be opaque values. Turn `Coin` into a `deftype` that still implements `Amount`, so that
`(amount-text (->Coin 250))` is `"2.50"`. Remember that inside a `deftype`'s methods the fields are available by name, but
from outside they are read with `.-`.
