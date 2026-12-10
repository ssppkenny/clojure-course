A bag (or multiset) is like a set that remembers how many times each item was added. Define a type `Bag` with one field,
`counts`, a map from item to how many. Make it work with Clojure's functions: `count` gives the total number of items,
`get` gives how many of an item there are (`0` if none, or the default if one is given), and `seq` gives every item as many
times as it occurs.
