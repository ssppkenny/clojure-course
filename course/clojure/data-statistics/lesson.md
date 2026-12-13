---
id: clojure/data-statistics
title: Statistics
source: original
requires: [clojure/data-grouping]
---
Once the data is clean, you describe it with a few numbers. [kixi.stats](https://github.com/MastodonC/kixi.stats) provides
them in a shape that may look unusual at first: each statistic is a **reducing function** for `transduce`.

## The shape of every call

```clojure
(require '[kixi.stats.core :as k])

(transduce identity k/mean [1 2 3 4])      ; => 2.5
(transduce identity k/median [5 1 9 2])    ; => 3.5
(transduce identity k/max [5 1 9])         ; => 9.0
```

Read it as "transduce, with no transformation, into a mean". The order is always **transformation, statistic, data**. The
transformation earns its place when the data are maps:

```clojure
(def trips [{:km 10 :min 20} {:km 20 :min 35} {:km 30 :min 65}])

(transduce (map :km) k/mean trips)         ; => 20.0
```

Missing values (`nil`) are skipped, and the mean of nothing is `nil`. A Tablecloth column is data like any other:
`(transduce identity k/mean (ds :age))`. In the exercises, `k`, `p` and `fuse` are already required.

## The middle and the spread

The **mean** is pulled by extreme values; the **median**, the middle value, is not.

```clojure
(transduce identity k/mean [1 2 3 4 90])      ; => 20.0
(transduce identity k/median [1 2 3 4 90])    ; => 3.0
```

The **standard deviation** says how far values typically are from the mean. There are two versions: `standard-deviation-p`
when your data are the whole group, and `standard-deviation` when they are a sample of a larger one.

```clojure
(transduce identity k/standard-deviation-p [2 4 4 4 5 5 7 9])    ; => 2.0
```

## Several at once

`fuse`, from the `redux` library that comes with kixi.stats, runs several statistics in one pass and returns a map:

```clojure
(require '[redux.core :refer [fuse]])

(transduce identity (fuse {:mean k/mean :max k/max}) [1 2 3])    ; => {:mean 2.0, :max 3.0}
```

## Two variables

**Correlation** runs from -1 to 1 and says how closely two values follow a straight line. You give it two functions that
pull the values out of each record:

```clojure
(def points [{:x 1 :y 3} {:x 2 :y 5} {:x 3 :y 7}])

(transduce identity (k/correlation :x :y) points)    ; => 1.0
```

A **linear regression** finds that line, `y = a + b·x`. Its result is unpacked with `kixi.stats.protocols`:

```clojure
(require '[kixi.stats.protocols :as p])

(def line (transduce identity (k/simple-linear-regression :x :y) points))

(p/parameters line)     ; => [1.0 2.0]
(p/measure line 10)     ; => 21.0
```

`parameters` gives the start `a` and the slope `b`; `measure` predicts `y` for a new `x`. Correlation shows that two things
move together, not that one causes the other.

## Summary

`(transduce xform statistic data)`, with `k/mean`, `k/median`, `k/min`, `k/max` and the standard deviations. `fuse`
combines several. `k/correlation` measures a straight-line relation and `k/simple-linear-regression` finds the line.
