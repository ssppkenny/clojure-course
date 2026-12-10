---
id: clojure/components
title: Building an Application from Components
source: original
requires: [clojure/state, clojure/core-async, clojure/domain-modeling]
---
Small programs are a handful of functions. Larger ones have **parts**: something that stores orders, something that sends
email, something that talks to a payment service. Each part has its own state, needs some of the others, and has to be
started and stopped. This lesson is about building and connecting such parts, usually called **components**: how to give one
a clear API, where its state lives, how to start a whole system of them in the right order, how to connect them with
channels, and how to configure them.

## A component is a namespace with an API

Give each component its own namespace, such as `shop.orders`, `shop.mailer` and `shop.payments`. The namespace's public
functions are the component's API, and everything else in it is private (`defn-`). Other code should only need that API.

A component's API functions take the component as their first argument, so that a program can have more than one of them, a
test can make a fresh one, and nothing hides in a global var. They come in three kinds:

- **queries**, which return data: `(orders store)`, `(find-order store id)`
- **updates**, which change the component's state: `(add-order! store order)`
- **processing**, which does the component's real job: `(ship! store id)`

Queries hand out **immutable values**. A caller that receives the orders map can do anything it likes with it, and it can't
damage the component's own state. Function names ending in `!` signal that they change something.

## Where the state lives

A component holds its state in a reference type, usually an atom, inside a record or map:

```clojure
(defrecord OrderStore [orders])

(defn make-order-store [] (->OrderStore (atom {})))
(defn add-order! [store order] (swap! (:orders store) assoc (:id order) order))
(defn orders [store] @(:orders store))

(def store (make-order-store))
(add-order! store {:id 1 :total 30})
(orders store)       ; => {1 {:id 1, :total 30}}
```

How many atoms? When two pieces of state must change together, keep them in **one** atom holding a map, and change both with
a single `swap!`. That is simpler than two refs and a transaction, and just as safe. Use separate atoms only for state that
really is independent.

## Lifecycle: start and stop

Many components hold resources: a connection, a thread pool, a server socket. These must be created when the system starts
and released when it stops, and in development you want to do both many times without restarting the JVM. Describe that with
a protocol:

```clojure
(defprotocol Lifecycle
  (start [component])
  (stop [component]))
```

A component is a record holding its **configuration** (given when it is made) and its **runtime state** (created by
`start`). `start` returns the started component, and `stop` returns the stopped one, as values:

```clojure
(defrecord Cache [max-size store]
  Lifecycle
  (start [this] (assoc this :store (atom {})))
  (stop [this] (assoc this :store nil)))

(def cache (start (map->Cache {:max-size 100})))
(some? (:store cache))          ; => true
(:store (stop cache))           ; => nil
```

## A system

A **system** is a map of components, plus a description of which components need which:

```clojure
(def deps {:db [] :cache [] :orders [:db :cache] :web [:orders]})
```

To start the system, start the components in an order where every component comes after the ones it needs (a
**topological order**), and before starting each one, `assoc` the components it depends on into it, already started. To stop,
go through the same order backwards. The libraries **Component** and **Integrant** do exactly this, with more care for errors.
Knowing the idea makes either easy to pick up.

Two rules make systems pleasant to work with. Components get their dependencies **passed in**, never by reaching for a global
var, so a test can hand in a fake. And the running system is kept in one place, often a single var, so the REPL can stop and
restart all of it in one call.

## Connecting components with channels

Calling a function couples the caller to the callee: it has to wait, and it has to know who to call. When one component
only needs to **tell** others that something happened, put a channel between them instead. The sender doesn't wait for the
receivers, and doesn't even know who they are.

Two core.async tools make channels fit this job. A **mult** copies everything from one channel to every channel **tapped**
into it, so several components can each get every event:

```clojure
(require '[clojure.core.async :as a])
(def events (a/chan 10))
(def m (a/mult events))
(def to-mailer (a/chan 10))
(def to-audit (a/chan 10))
(a/tap m to-mailer)
(a/tap m to-audit)
(a/>!! events {:type :order-placed :id 1})
[(a/<!! to-mailer) (a/<!! to-audit)]    ; => [{:type :order-placed, :id 1} {:type :order-placed, :id 1}]
```

A **pub** sorts messages by **topic**, using a function you give it, and each subscriber gets only the topics it **sub**scribes
to:

```clojure
(def bus (a/chan 10))
(def p (a/pub bus :type))
(def shipping (a/chan 10))
(a/sub p :order-paid shipping)
(a/>!! bus {:type :order-placed :id 2})
(a/>!! bus {:type :order-paid :id 2})
(a/<!! shipping)                        ; => {:type :order-paid, :id 2}
```

A component that offers a channel API typically takes its input channel in its configuration, and starts a `go-loop` or a
thread in `start` that reads from it until the channel is closed.

## Configuration

Configuration is data: a map passed to the system when it is built, never read from inside a component. It usually comes from
three layers, each overriding the one before: **defaults** in the code, a **file** in EDN, and **environment variables** for
what changes between machines, such as ports and passwords.

```clojure
(def defaults {:port 8080 :db {:host "localhost" :pool 4}})
(def from-file (clojure.edn/read-string "{:db {:pool 10}}"))
(merge defaults from-file)          ; => {:port 8080, :db {:pool 10}}
```

Plain `merge` replaces the whole `:db` map, losing `:host`. Nested configuration needs a **deep merge**, which merges maps
inside maps. Environment variables are always strings, so convert them, with `parse-long` and friends, and check the result
at the edge, as with any input.

## Summary

A component is a namespace with an API: queries that hand out values, updates and processing functions, all taking the
component as an argument. Its state lives in an atom inside a record, and state that changes together shares one atom. A
`Lifecycle` protocol starts and stops components as values, and a system starts them in dependency order, passing each its
dependencies, and stops them in reverse. Channels with `mult`/`tap` and `pub`/`sub` connect components that only need to tell
each other things. Configuration is data, layered from defaults, a file and the environment with a deep merge.
