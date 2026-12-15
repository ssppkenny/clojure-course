---
id: clojure/symbolic-data
title: Symbolic Data: Differentiation and Huffman Trees
source: original
requires: [clojure/recursion, clojure/multimethods]
---
So far most data was numbers and strings. Programs can also compute with **symbols**: with expressions such as `(+ x 3)`,
and with trees that describe how to compress a message. This lesson builds two programs that do this: a calculator that
differentiates formulas, and an encoder that gives frequent letters short codes. The ideas in this lesson come from [Structure and Interpretation of Computer Programs](https://mitpress.mit.edu/9780262510875/structure-and-interpretation-of-computer-programs/) by Abelson and Sussman, a book written in Scheme. The examples and exercises here are original, written for Clojure.

## Expressions as data

A quote stops Clojure from evaluating something, so `'(+ x 3)` is just a list of three things: the symbol `+`, the symbol
`x` and the number 3. You can take it apart like any list:

```clojure
(def expr '(+ x 3))

(first expr)             ; => +
(symbol? (second expr))  ; => true
(number? (nth expr 2))   ; => true
```

A program that works on such expressions asks first what kind of thing it has: a number, a symbol, or a list that starts
with an operator.

## Differentiation

The **derivative** of a formula tells how fast it changes. Three rules are enough to start. The derivative of a number is 0. The
derivative of a variable with respect to itself is 1, and with respect to another variable is 0. And the derivative of a sum is
the sum of the derivatives. We can write them down nearly as they are:

```clojure
(defn deriv [expr var]
  (cond
    (number? expr) 0
    (symbol? expr) (if (= expr var) 1 0)
    :else (let [[op a b] expr]
            (case op
              + (list '+ (deriv a var) (deriv b var))))))

(deriv '(+ x 3) 'x)    ; => (+ 1 0)
```

It is right, but untidy: `(+ 1 0)` should simply be 1. The cure is to build sums with a function that simplifies as it goes.

```clojure
(defn make-sum [a b]
  (cond
    (and (number? a) (number? b)) (+ a b)
    (= a 0) b
    (= b 0) a
    :else (list '+ a b)))

(make-sum 1 0)        ; => 1
(make-sum 'x 0)       ; => x
(make-sum 'x 'y)      ; => (+ x y)
```

A product is the same, with 0 and 1 as the special numbers, and has one more rule: the derivative of `a * b` is
`a * (derivative of b) + (derivative of a) * b`.

```clojure
(defn make-product [a b]
  (cond
    (and (number? a) (number? b)) (* a b)
    (or (= a 0) (= b 0)) 0
    (= a 1) b
    (= b 1) a
    :else (list '* a b)))

(defn deriv [expr var]
  (cond
    (number? expr) 0
    (symbol? expr) (if (= expr var) 1 0)
    :else (let [[op a b] expr]
            (case op
              + (make-sum (deriv a var) (deriv b var))
              * (make-sum (make-product a (deriv b var))
                          (make-product (deriv a var) b))))))

(deriv '(+ x 3) 'x)                         ; => 1
(deriv '(* x y) 'x)                         ; => y
(deriv '(* (* x y) (+ x 3)) 'x)             ; => (+ (* x y) (* y (+ x 3)))
```

The result is again an expression, which you could evaluate or differentiate once more. To support a new operator you add
one more clause to `case`. When there are many operators, a map from operator to function, or a multimethod that
dispatches on the operator, keeps the code in one place for each.

## A table of operations

In place of a long `case` you can keep the knowledge in data:

```clojure
(def operations {'+ + '* * '- -})

(defn evaluate [expr env]
  (cond
    (number? expr) expr
    (symbol? expr) (env expr)
    :else (let [[op a b] expr]
            ((operations op) (evaluate a env) (evaluate b env)))))

(evaluate '(+ x (* 2 y)) {'x 1 'y 5})    ; => 11
```

A new operation is a new entry in the map. The code of `evaluate` does not change.

## Codes of different lengths

A computer stores each letter in the same number of bits. If some letters are much more common than others, you can save
space by giving the common letters **short** codes and the rare ones long codes. For the codes to be decodable they must be a
*prefix code*: no code may be the start of another.

A **Huffman tree** gives such codes. Its leaves are letters with their weights (how often they occur). Every other node has two
branches. The code of a letter is the path from the root: 0 for left, 1 for right.

```clojure
(defn make-leaf [sym weight] {:symbol sym :weight weight})
(defn leaf? [tree] (contains? tree :symbol))
(defn tree-symbols [tree] (if (leaf? tree) [(:symbol tree)] (:symbols tree)))
(defn tree-weight [tree] (:weight tree))

(defn make-node [left right]
  {:left left
   :right right
   :symbols (into (tree-symbols left) (tree-symbols right))
   :weight (+ (tree-weight left) (tree-weight right))})

(def sample-tree
  (make-node (make-leaf :a 4)
             (make-node (make-leaf :b 2)
                        (make-node (make-leaf :d 1) (make-leaf :c 1)))))
```

In this tree `:a` is `0`, `:b` is `10`, `:d` is `110` and `:c` is `111`. To **decode**, follow the bits from the root. Each time you
reach a leaf, write down its letter and start again from the root:

```clojure
(defn decode [bits tree]
  (loop [bits bits, node tree, out []]
    (cond
      (leaf? node) (recur bits tree (conj out (:symbol node)))
      (empty? bits) out
      :else (recur (rest bits)
                   (if (zero? (first bits)) (:left node) (:right node))
                   out))))

(decode [0 1 1 0 0 1 0 1 0 1 1 1 0] sample-tree)    ; => [:a :d :a :b :b :c :a]
```

The seven letters took 13 bits. A code of the same length for every letter would need 2 bits each for four letters, so 14 bits: a small gain here, and a large one when the letters are very unevenly common.

How is the best tree made? Take all the leaves. Repeatedly **merge the two lightest** trees into a node, until one tree is
left. The rarest letters end up deepest, with the longest codes.

## Summary

Quoted lists are data you can pattern-match with `cond`, `case` and destructuring. Functions that build expressions can
simplify as they go. Behaviour can live in a map instead of in code. And a tree can carry a code: following the path from
the root spells the letter.
