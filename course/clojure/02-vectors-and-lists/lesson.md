---
id: clojure/vectors-and-lists
title: Vectors and Lists
source: original
requires: [clojure/hello-clojure]
---
A single number or string only gets you so far. Real programs work with *groups* of things: a playlist, the
steps of a recipe, the readings from a sensor. Clojure has several collections for this. This lesson covers the
two that keep their items in order, the **vector** and the **list**, and introduces the most important property
of every Clojure collection: once made, it never changes.

## Vectors

A vector is an ordered collection written with square brackets:

```clojure
[10 20 30]
["intro" "verse" "chorus"]
[1 "two" :three [4 5]]        ; any mix of values, even other vectors
```

You can also build one from arguments with `(vector 1 2 3)`. Here are the everyday operations, on a small
playlist:

```clojure
(def playlist ["Blue" "Sunrise" "Echoes" "Harbor"])

(count playlist)     ; => 4
(first playlist)     ; => "Blue"
(nth playlist 2)     ; => "Echoes"      counting starts at zero
(playlist 3)         ; => "Harbor"      a vector can be called like a function, with an index
(rest playlist)      ; => ("Sunrise" "Echoes" "Harbor")
```

Look closely at the last line: `rest` gives back everything but the first item, and the result is printed with
**round** brackets. It is not a vector but a *sequence*, a more general kind of collection that you will meet
properly in a later lesson. For now, remember that `rest` does not hand you back a vector.

## Nothing ever changes

Here is the idea that shapes everything else. Clojure's collections are **immutable**: there is no operation that
alters one in place. Every function that seems to modify a collection actually returns a **new** one and leaves
the original untouched:

```clojure
(def short-list [1 2 3])

(conj short-list 4)    ; => [1 2 3 4]
short-list             ; => [1 2 3]       still the same
```

`conj` ("conjoin") adds an item and returns the bigger collection. The most common beginner mistake in Clojure
is to call such a function and forget to keep the result:

```clojure
(conj short-list 4)                  ; builds [1 2 3 4], and it is thrown away
(def longer-list (conj short-list 4)) ; now you hold on to it
```

Is copying everything every time slow? No. The new collection shares most of its internal structure with the old
one, so "making a modified copy" costs very little, even for large collections. (These are called *persistent*
data structures, which has nothing to do with saving to disk.) The reward is large: when you hold a collection,
no other part of the program, and no other thread, can change it behind your back.

## Lists

A list is also an ordered collection, written with round brackets. There is a catch: `(1 2 3)` looks exactly like
a function call, so to write a list as *data* you put a single quote in front, which means "don't evaluate this,
just give me the thing":

```clojure
'(1 2 3)
(list 1 2 3)           ; the same list, built by a function
'()                    ; the empty list needs no quote, but is usually written with one
```

Most of what worked on vectors works on lists too: `count`, `first`, `rest`, `nth`.

So why have both? They are built differently inside. A vector is like an array: jumping to the 500th element is
quick, and adding to the **end** is cheap. A list is a chain of links: reaching the 500th element means walking
past the first 499, but adding to the **front** is cheap. `conj` knows this and puts the new item where it is
cheapest for the collection you gave it:

```clojure
(conj [1 2 3] 0)       ; => [1 2 3 0]      vectors grow at the end
(conj '(1 2 3) 0)      ; => (0 1 2 3)      lists grow at the front
```

`cons` is the other adder: `(cons 0 [1 2 3])` puts `0` at the front of *any* collection, but what it returns is
always a sequence, never a vector.

## Which one should I use?

Reach for a **vector** by default. It prints with square brackets, supports fast indexing, grows at the end the way
you usually expect, and is by far the more common choice in real Clojure code. Use a **list** when you really
want a stack-like structure that grows at the front, and for writing code itself as data (you will see why in the
last part of the course).

## A quick checklist

- Vectors `[...]` and lists `'(...)` keep their order and can hold anything.
- `count`, `first`, `rest`, `nth` read a collection; none of them change it.
- `conj` adds an item where the collection prefers; `cons` always adds at the front and returns a sequence.
- Nothing is ever modified. If you want the new collection, **keep the return value**.
