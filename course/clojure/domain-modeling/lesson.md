---
id: clojure/domain-modeling
title: Modeling a Domain
source: original
requires: [clojure/records-and-protocols, clojure/multimethods, clojure/spec]
---
You now know maps, records, protocols, multimethods and spec. This lesson is about using them together to describe the
**domain** of a program: the things it deals with and how they relate. The running example is a bike-sharing service, with
bikes, stations, riders and rentals. The questions are the ones every program meets. How do I build the things? How does one
thing refer to another? How do I keep them valid? Where do the operations go?

## Entities: maps or records

An **entity** is a thing your program keeps track of, with an identity of its own: this bike, that rider. Clojure describes
entities with plain data. A map is the default. A record is worth it for the central entities of the program, the ones that
always have the same fields, because the record's name documents what the thing is and its fields are fast to read:

```clojure
(defrecord Bike [id model battery status])
(defrecord Rider [id name plan])
```

A record is still a map, so everything you know about maps keeps working, and code that only reads the fields doesn't care
which one it gets.

## Constructor functions

`defrecord` creates `->Bike`, which takes the fields in order, and `map->Bike`, which takes a map. Real code usually wants a
little more: defaults for the fields you don't care about, values worked out from others, or a check. Write a **constructor
function** for that. A common convention is to name it `make-...`:

```clojure
(defn make-bike [id model & {:keys [battery status] :or {battery 100 status :docked}}]
  (->Bike id model battery status))

(into {} (make-bike "b1" :city))                 ; => {:id "b1", :model :city, :battery 100, :status :docked}
(:battery (make-bike "b2" :cargo :battery 40))   ; => 40
```

(`into {}` turns the record into a plain map, which prints more briefly.) Keyword options with `:or` defaults let
callers name only what they need. Put derived values and validation in the constructor too, so that every bike in the
program is built the same way.

## Relationships

Entities refer to each other: a rental involves a rider and a bike. There are three ways to express that.

**Nesting** puts one entity inside another. It fits when the inner one belongs to the outer one and lives and dies with it,
like the stops of a single trip:

```clojure
(def trip {:id "t1" :stops [{:station "s1" :at "08:00"} {:station "s4" :at "08:20"}]})
```

**Identifiers** refer to another entity by its id, and the entities themselves live in **index maps** from id to entity. This
is the usual choice when an entity is shared, changes on its own, or takes part in many relationships. A rider's name then
changes in one place, and every rental sees the change:

```clojure
(def riders {"r1" {:id "r1" :name "Ana" :plan :member}})
(def bikes {"b1" {:id "b1" :model :city}})
(def rentals [{:rider "r1" :bike "b1" :minutes 25}])

(let [{:keys [rider bike]} (first rentals)]
  [(:name (riders rider)) (:model (bikes bike))])   ; => ["Ana" :city]
```

Building an index from a list of entities is one line:

```clojure
(defn index-by [k coll] (into {} (map (juxt k identity)) coll))
(index-by :id [{:id 1 :x :a} {:id 2 :x :b}])   ; => {1 {:id 1, :x :a}, 2 {:id 2, :x :b}}
```

**Stateful references** (an atom inside an entity, pointing at another) are what object-oriented programs use everywhere.
In Clojure they are rare inside the data model. Keep the data as plain values, and put state around **large** pieces of it,
such as one atom holding all the index maps.

Generate ids in the program (or let the database do it) rather than letting users choose them, so you are free to change
everything else later. `(str (random-uuid))` is an easy source.

## Values that know how to compare

Some domain values have a natural order that is not the order of their fields as Clojure sees them. A record doesn't
implement `Comparable` at all, so `sort` fails on it. Implement it, and `sort`, `compare`, `sorted-set` and friends all work:

```clojure
(defrecord Size [label rank]
  Comparable
  (compareTo [this other] (compare rank (:rank other))))

(map :label (sort [(->Size "L" 3) (->Size "S" 1) (->Size "M" 2)]))   ; => ("S" "M" "L")
```

## Validating entities

A constructor that checks its arguments, combined with spec, keeps bad entities out of the program. Describe the entity
with spec, and throw an `ex-info` carrying the explanation when the data doesn't fit:

```clojure
(require '[clojure.spec.alpha :as s])
(s/def :rider/name (s/and string? seq))
(s/def :rider/plan #{:casual :member})
(s/def :rider/rider (s/keys :req-un [:rider/name :rider/plan]))

(defn make-rider [id name plan]
  (let [rider {:id id :name name :plan plan}]
    (when-not (s/valid? :rider/rider rider)
      (throw (ex-info "invalid rider" {:problems (s/explain-data :rider/rider rider)})))
    rider))

(:plan (make-rider "r1" "Ana" :member))   ; => :member
(make-rider "r2" "" :gold)                ; throws ExceptionInfo: invalid rider
```

Check at the **edges** of the program, where data comes in from users, files and other systems. Inside, trust the data
that has already been checked, rather than checking it again in every function.

## Domain operations

Operations that apply to several kinds of entity, like "what does this cost?", are where protocols and multimethods come
in. Choose by what decides the behaviour. If it is the **type** of an entity, a protocol is simplest. If it is a **value**, or
a combination of things, use a multimethod. Here the price of a ride depends on the rider's plan **and** the kind of bike:

```clojure
(defmulti ride-cost (fn [rider bike minutes] [(:plan rider) (:model bike)]))
(defmethod ride-cost [:casual :city] [_ _ minutes] (+ 100 (* 15 minutes)))
(defmethod ride-cost [:member :city] [_ _ minutes] (* 10 minutes))
(defmethod ride-cost :default [_ _ minutes] (+ 200 (* 25 minutes)))

(ride-cost {:plan :member} {:model :city} 30)    ; => 300
(ride-cost {:plan :casual} {:model :cargo} 30)   ; => 950
```

Amounts are in cents, which keeps the arithmetic exact.

Domain operations should be **pure functions**: take entities, return new entities or values. A rental that ends returns
a new rental and a new bike, and something at the edge of the program decides where to store them.

## Summary

Describe entities as maps, or as records when they are central and have fixed fields. Wrap the factories in constructor
functions with defaults, derived values and checks. Relate entities by nesting when one owns the other, and by id with index
maps when they are shared. Implement `Comparable` for values with a natural order. Validate with spec at the edges, and
write domain operations as pure functions, with a protocol for choosing by type and a multimethod for choosing by value.
