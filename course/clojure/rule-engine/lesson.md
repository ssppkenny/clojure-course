---
id: clojure/rule-engine
title: A Mini Rule Engine: Facts, Rules and Chaining
source: original
requires: [clojure/symbolic-data]
---
Look at these three sentences from a shop:

- A customer who bought more than 10 items is a VIP.
- A customer who has been a gold member since before 2018 is a VIP.
- Every VIP gets an invitation to the spring event.

You could write them as one function with a lot of `if`s. But the sentences are separate, they will change (next year the number 10 becomes 15, and a new sentence arrives about students), and one of them uses the **result** of the others. A function that calls the right
functions in the right order has to know every connection, and every change touches it. A **rule engine** takes the other way: you write each sentence as its own **rule**, you give the engine the **facts**, and the engine finds out what follows.
*Clara Rules* (clara-rules.org) is a rule engine for Clojure that is used for exactly this kind of business policy. In this lesson you write the core of such an engine yourself, in about thirty lines. The code and exercises here are original.

## Three words

- A **fact** is a piece of data that is true: `{:type :purchase :person "Ann" :items 12}`. A fact is a map with a `:type`.
- A **rule** says: *given* these facts (and maybe this test), *then* there are also these new facts.
- The **engine** applies the rules to the facts, adds the new facts, and does it again, until nothing new appears. This is called **forward chaining**.

```
 facts ──▶ rules ──▶ new facts ──▶ rules ──▶ new facts ──▶ ... ──▶ nothing new: stop
 purchase   vip-by-items   vip       invite       invitation
```

## The data model

A rule is a map, so a set of rules is a vector of maps and you can read it, test it and change it like any data:

```clojure
{:name  :vip-by-items
 ;; patterns: the facts that must exist
 :given [{:type :purchase :person :?p :items :?n}]
 ;; a test on the bindings (this key is optional)
 :where (fn [b] (> (:?n b) 10))
 ;; the new facts, as a vector
 :then  (fn [b] [{:type :vip :person (:?p b)}])}
```

A **pattern** is a map of what a fact must contain. A value in a pattern is either a constant (`:type :purchase` must be equal) or a **variable**: a keyword that starts with `?`, such as `:?p`. A variable matches anything and **remembers** it. If it appears again
(in the same pattern or in another one of the rule) it must match the **same** value. That is how a rule can say "a purchase and a membership of the *same* person": both patterns use `:?p`.

The remembered values are the **bindings**, a map such as `{:?p "Ann" :?n 12}`. The `:where` test and the `:then` function both get the bindings. The `:then` function is **pure**: it only returns new facts, as data. The engine adds them.

## What you build

Five small functions, each one built on the one before:

1. `match-pattern`: does one pattern match one fact, and what does it bind?
2. `match-patterns`: all the patterns of a rule together (a **join**).
3. `fire-rule`: one rule against the facts: which new facts does it give?
4. `run-rules`: all the rules, again and again, until nothing is new.
5. `:not`: a pattern that says that a fact must **not** exist.

Then, in the last exercise, you use the engine the way it is meant to be used: you write the rules.

## Compared with real Clara

In Clara a rule looks like this (a sketch, not complete code):

```clojure
(defrule vip-by-items
  [Purchase (= ?p person) (> items 10)]
  =>
  (insert! (->Vip ?p)))
```

The idea is the same: a condition above the `=>`, new facts below. Real Clara adds three big things that this lesson leaves out. It is **fast**: it does not check all the rules against all the facts again and again; it remembers partial matches in a network (the *Rete* algorithm) and
only works on what changed. It has **truth maintenance**: when a fact is taken back, everything that was derived from it only is taken back too. And it has **accumulators**: conditions such as "the sum of the amounts of all the orders of this client".

When should you use an engine like this? When there are **many** rules, they **change often**, and they **depend on each other**: prices, discounts, eligibility, approvals, fraud flags. For three fixed conditions an `if` or `cond` is clearer, and you should keep it.

## Exercises
