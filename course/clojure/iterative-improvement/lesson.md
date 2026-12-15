---
id: clojure/iterative-improvement
title: Improving a Guess, and Functions That Build Functions
source: original
requires: [clojure/functional-things, clojure/lazy-sequences]
---
Some problems have no formula, but you can **improve a guess** again and again until it is good enough. This lesson
shows that idea with `iterate`, and then shows how short functions can be combined into functions that make other
functions. The ideas in this lesson come from [Structure and Interpretation of Computer Programs](https://mitpress.mit.edu/9780262510875/structure-and-interpretation-of-computer-programs/) by Abelson and Sussman, a book written in Scheme. The examples and exercises here are original, written for Clojure.

## Guess, check, improve

How do you find the square root of 2 with only `+`, `/` and `*`? Start with any guess. If the guess is `g`, then `2/g`
is on the other side of the true answer, so the **average** of the two is a better guess. This is Newton's method.

```clojure
(defn improve [x guess]
  (/ (+ guess (/ x guess)) 2))

(improve 2.0 1.0)    ; => 1.5
(improve 2.0 1.5)    ; => 1.4166666666666665
```

`iterate` gives the whole story at once: the guess, the improved guess, that one improved again, and so on, as an endless
lazy sequence.

```clojure
(take 4 (iterate #(improve 2.0 %) 1.0))
; => (1.0 1.5 1.4166666666666665 1.4142156862745097)
```

After three improvements the guess is 1.41421568, already close to the true 1.41421356. To stop, write a test and take the first guess that passes it:

```clojure
(defn good-enough? [x guess]
  (< (abs (- (* guess guess) x)) 0.001))

(defn my-sqrt [x]
  (->> (iterate #(improve x %) 1.0)
       (filter #(good-enough? x %))
       first))

(my-sqrt 2.0)    ; => 1.4142156862745097
```

Read the pipeline as a sentence: "the endless guesses, keep the good ones, take the first". Because `iterate` and
`filter` are lazy, only as many guesses are made as it takes.

## Fixed points

A number `x` is a **fixed point** of a function `f` when `(f x)` equals `x`. For some functions you find one by applying
`f` again and again until the result stops changing. Pairs of neighbours are made with `(partition 2 1 ...)`:

```clojure
(partition 2 1 [1 2 3 4])    ; => ((1 2) (2 3) (3 4))
```

```clojure
(defn fixed-point [f start tolerance]
  (->> (iterate f start)
       (partition 2 1)
       (some (fn [[a b]] (when (< (abs (- a b)) tolerance) b)))))

(format "%.5f" (fixed-point #(Math/cos %) 1.0 1e-9))    ; => "0.73909"
```

The cosine of 0.73909 is 0.73909: press `cos` on a calculator again and again and you land there. `some` returns the first
value its function gives that is not `nil` or `false`, and the `when` supplies `nil` until the neighbours agree.

## Functions that build functions

`comp` joins functions: `((comp f g) x)` is `(f (g x))`. With `repeat` and `apply` you can join `n` copies of one function:

```clojure
(defn repeated [f n]
  (apply comp (repeat n f)))

((repeated inc 5) 0)             ; => 5
((repeated #(* % %) 2) 3)        ; => 81
```

Squaring 3 twice gives 81. `(comp)` with no arguments is `identity`, so `((repeated inc 0) 7)` is `7`.

A function can also take a function and return a **changed** one. **Average damping** makes a function calmer by
averaging its result with its input:

```clojure
(defn average-damp [f]
  (fn [x] (/ (+ x (f x)) 2)))

((average-damp #(* % %)) 10)    ; => 55
```

Here `(f 10)` is 100 and the average of 10 and 100 is 55. Damping matters in practice. The square root of `x` is a fixed
point of `y -> x/y`, but applied to 1.0 with `x` = 9 that function gives 9, then 1, then 9 again, and never settles.
Damped, it is the same improvement as above, and it converges:

```clojure
(format "%.5f" (fixed-point (average-damp #(/ 9 %)) 1.0 1e-9))    ; => "3.00000"
```

## A function that returns the slope

The **derivative** of a function says how steeply it climbs. Close to a point `x`, the slope is about
`(f(x + dx) - f(x)) / dx` for a tiny `dx`. The result is a new function:

```clojure
(defn derivative [f]
  (let [dx 1e-5]
    (fn [x] (/ (- (f (+ x dx)) (f x)) dx))))

(format "%.2f" ((derivative #(* % % %)) 5))    ; => "75.00"
```

The cube `x³` has the slope `3x²`, which is 75 at `x` = 5. Newton's method for finding where a function is zero is a fixed
point of `x - f(x)/f'(x)`, so with `derivative` and `fixed-point` it is a few lines too.

## Summary

`iterate` plus a test is "improve until good enough". `partition 2 1` compares neighbours, which is how you notice that a
sequence has stopped changing. Functions that take or return functions, such as `repeated`, `average-damp` and
`derivative`, are small and combine well.
