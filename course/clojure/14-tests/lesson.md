---
id: clojure/tests
title: Tests
source: original
requires: [clojure/records-and-protocols]
---
You have not seen code work until you have seen it work. Testing automates that: you write down what the code
should do, and a program checks it for you every time. This lesson covers two styles. **Example-based tests**
check chosen inputs and outputs, with `clojure.test`. **Property-based tests** state a rule that must hold for
*all* inputs, and let the machine invent hundreds of inputs, with `test.check`.

> **In this course** each exercise starts with `clojure.test` already required, so you can write `deftest`, `is`,
> `testing` and `are` right away. **Check** runs the tests you wrote, first against the real code and then against
> deliberately **broken** versions of it. A good test is one that fails when the code is wrong. The `test.check`
> exercises have `clojure.test.check` as `tc`, its generators as `gen` and its properties as `prop`.

## Example-based tests: `clojure.test`

Say we have this function:

```clojure
(require 'clojure.string)

(defn slugify [title]
  (-> title
      clojure.string/lower-case
      (clojure.string/replace #"\s+" "-")))
```

A test is defined with **`deftest`**, and each check inside it is an **`is`**:

```clojure
(deftest slugify-test
  (is (= "hello-world" (slugify "Hello World")))
  (is (= "a-b" (slugify "a   b"))))
```

`is` passes when its expression is truthy. When it fails you get a report that shows what was expected and what was
actually returned. You can group related checks with **`testing`**, which adds a description to any failure:

```clojure
(deftest slugify-test
  (testing "spacing"
    (is (= "a-b" (slugify "a   b"))))
  (testing "case"
    (is (= "hello" (slugify "HELLO")))))
```

When you have a table of cases, **`are`** writes the shared check once and lists the data:

```clojure
(deftest slugify-table
  (are [input expected] (= expected (slugify input))
    "Hello World" "hello-world"
    "ONE"         "one"
    "a  b"        "a-b"))
```

Under the hood `deftest` defines a function, so you can call a test directly. `(run-tests)` runs every test in the
current namespace (or `(run-tests 'some.namespace)` for another), and the build tool runs all of a project's tests
with a single command. By convention the tests for `app.core` live in `app.core-test`, in a parallel `test`
directory.

## What makes a good example test

Pick inputs that are **different from each other in a way that matters**: the usual case, the empty case, the
boundary, the case that has gone wrong before. Test what the function promises, not how it works inside. And a
test should be able to fail: when you are unsure, try breaking the code on purpose and check that the test notices.

## Property-based tests: `test.check`

Example tests have a limit: you only check the inputs you thought of. A property test states a **rule** and
lets the library try it on many generated values. For `reverse`, the rule might be "reversing twice gives the
original list". Three parts:

**Generators** describe the data. The library has them for numbers, strings, booleans, keywords, and for combining
those into vectors and maps. `sample` shows what one produces:

```clojure
(require '[clojure.test.check.generators :as gen])

(gen/sample gen/small-integer 5)      ; five small integers
(gen/sample (gen/vector gen/int) 3)   ; three vectors of integers
```

You tailor them with combinators. `such-that` keeps only values that pass a test, `hash-map` makes maps with the
keys you name, and `elements` picks from a collection:

```clojure
(def name-gen (gen/such-that not-empty gen/string-alphanumeric))
(def person-gen (gen/hash-map :name name-gen :age gen/nat))
```

**A property** is written with `prop/for-all`: bindings from generators, then an expression that must be true:

```clojure
(require '[clojure.test.check.properties :as prop])

(def reverse-twice
  (prop/for-all [v (gen/vector gen/int)]
    (= v (reverse (reverse v)))))
```

**Running it** is `quick-check`, with the number of cases to try:

```clojure
(require '[clojure.test.check :as tc])

(tc/quick-check 100 reverse-twice)
;; => {:result true, :pass? true, :num-tests 100, ...}
```

If a property fails, `test.check` also **shrinks** the failing input, hunting for a smaller one that still fails, so
you get a small example of the bug rather than a huge random one. For example, a property that divides by a
generated number soon fails with `0` as the smallest culprit. `defspec` (in `clojure.test.check.clojure-test`) turns
a property into an ordinary `clojure.test` test.

## Use both

Neither style replaces the other. Example tests are easy to read, and good at pinning down specific tricky cases.
Property tests reach far more inputs and find cases you would never think of. A good combination is a few example
tests for the important edge cases, plus a property test for the general rule.

A word of caution: millions of random cases still cover a vanishing fraction of possible inputs, so a passing
property does not prove correctness. It makes certain classes of bug unlikely.

And finally, a single test is far better than none. Even a trivial test that calls your function proves that the
namespace loads, the function exists, accepts those arguments, and does not always return `nil`. Start there, and
add as you learn what can break.

## Fixtures

Tests that share a resource, such as a database or a temporary directory, need it set up before they run and cleaned up
afterwards. A **fixture** is a function that receives the test (as a function of no arguments) and runs it in between:

```clojure
(def db (atom {}))

(defn with-empty-db [run-test]
  (reset! db {})          ; set up
  (run-test)
  (reset! db {}))         ; clean up
```

`(use-fixtures :each with-empty-db)` runs the fixture around **every** test in the namespace. `(use-fixtures :once ...)`
runs it once around all of them together, which suits expensive setup such as starting a server. A fixture that has to
clean up even when a test throws should put the cleanup in a `finally`.

## Organizing tests

By convention the tests for `myapp.orders` live in `myapp.orders-test`, in the file `test/myapp/orders_test.clj`, next to
`src/myapp/orders.clj`. `lein test` runs every test namespace, `lein test myapp.orders-test` runs one, and in a REPL
`(clojure.test/run-tests 'myapp.orders-test)` does the same without restarting anything. Keep each test independent of the
others, because their order is not guaranteed, and fixtures are the usual way to make sure every test starts from a known state.

## Summary

- `deftest` and `is` (plus `testing` and `are`) write example tests; `run-tests` runs them.
- A property test pairs generators with a rule (`prop/for-all`) and runs it with `quick-check`; failures shrink.
- Use examples for edge cases and properties for general rules, and make sure a test can actually fail.
