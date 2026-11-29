The function `item-label` has a function spec that says what it must return: a string that contains `"costs"` **and** the
item's price. The generative check (`st/check`) runs `item-label` with random items and finds that it does not. Fix
`item-label`, not the spec, so that `(item-label {:name "Tea" :price 4})` is `"Tea costs 4"` and the check passes.
