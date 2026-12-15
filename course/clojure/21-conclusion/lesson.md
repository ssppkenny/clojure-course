---
id: clojure/conclusion
title: Conclusion
source: original
kind: reading
requires: [clojure/performance]
---
You have come a long way, from printing a greeting to writing code that writes code. This last page is a look back at
what you covered, and a few suggestions for what to do with it.

## What you covered

**The basics.** You learned to read and write Clojure's uniform syntax: calls written as `(f args)`, numbers, strings,
keywords, vectors, lists, maps and sets, and how to define functions with `defn`. You met decisions (`if`, `cond`,
`case`, exceptions), the many ways a function can accept arguments, functions as values and closures, local names
with `let`, vars and symbols, and namespaces.

**Intermediate Clojure.** You learned the sequence abstraction and its library, the collections in depth (stacks,
queues, sets, sorted maps), laziness, recursion, and destructuring, to take data apart by its shape. You used records,
protocols and multimethods for polymorphism, wrote example-based and generative tests, described data with spec, and put
all of these together to model a domain.

**The wider world.** You called Java, ran code on several threads, and managed change with atoms, refs and agents.
You then built programs from independent processes that communicate over channels with core.async, and assembled larger
programs from components with a lifecycle, connected by function calls and channels and configured with data.

**The language itself.** Finally you saw that Clojure code is Clojure data, which is what makes `read`, `eval` and macros
possible, and how to make code fast when it needs to be: type hints, transients and transducers.

## The ideas that matter most

If you remember only a few things, make them these:

- **Prefer values to variables.** Immutable data removes whole classes of bugs, especially when several threads are
  involved. Reach for a container (an atom is the usual choice) only for what really changes.
- **Build from small functions.** Functions are values; pass them, return them, and combine them with `map`, `filter`,
  `reduce` and friends instead of writing loops.
- **Keep it pure where you can.** Push side effects to the edges, and the middle of your program stays easy to test.
- **Data first.** Describe things with plain maps and vectors until they stop being clear enough, then add records,
  protocols or specs.
- **Use the simplest tool.** A function before a macro, an atom before a ref, a plain map before a record.

## Where to go from here

The best next step is to **write something you actually want**, however small: a script that tidies your files, a
little web page, a puzzle solver. Real problems teach what exercises cannot.

- Revisit the exercises that were hardest. A second attempt a few weeks later is worth a lot.
- Read the source of the core functions you use every day. Many are only a few lines, and you now know enough to follow
  them. In a REPL, `doc` and `source` are good companions.
- Use the official site, **clojure.org**, for the guides and the language reference, and **ClojureDocs**, which has
  community examples for nearly every core function.
- Find the community. Clojure programmers are generally generous with newcomers' questions.

If your interest is data, there is one more part: [Data as Plain Clojure](/lesson/clojure/data-plain) begins it. If you like to see how ideas work underneath, Part VI, which begins with [Improving a Guess](/lesson/clojure/iterative-improvement), takes problems from a classic textbook and solves them in Clojure.

A language is a tool, and also a starting point. What you build with it is the interesting part. Good luck.
