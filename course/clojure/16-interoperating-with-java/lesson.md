---
id: clojure/interoperating-with-java
title: Interoperating with Java
source: original
requires: [clojure/spec]
---
Clojure runs on the Java Virtual Machine, and that is a large practical advantage: every library ever written for
the JVM is available to you, and so is the huge standard library that comes with Java. Calling it needs only a
little new syntax, which this lesson covers, along with the few cautions that come from mixing a language of
immutable data with a platform full of mutable objects.

> **In this course** you cannot compile new Java classes, but you can use every class that ships with the JVM,
> and that is plenty.

## Just enough Java

You only need three ideas. Java code is organised into **classes**. A class describes a kind of **object**: what
values it holds (its **fields**) and what it can do (its **methods**). You make an object by calling the class's
**constructor**. Classes live in **packages** with long names such as `java.util.ArrayList`, which together make a
fully qualified class name. Some methods and fields belong to the class itself rather than to any one object, and
these are called **static**.

## Making objects

To call a constructor, write the class name with a **dot on the end**, followed by the arguments:

```clojure
(def items (java.util.ArrayList.))                 ; an empty list object
(def file (java.io.File. "notes/todo.txt"))        ; a File for that path
(def point (java.awt.Point. 3 4))                  ; a Point at (3, 4)
```

## Calling methods

A method call puts a dot **in front of the method name**, then the object, then any arguments:

```clojure
(.getName file)               ; => "todo.txt"
(.exists file)                ; => false, unless the file is really there
(.add items "milk")           ; => true     adds in place (see the warning below)
(.size items)                 ; => 1
(.toUpperCase "kettle")       ; => "KETTLE" every string is a Java String
(.startsWith "kettle" "ke")   ; => true
```

Read `(.method object arg ...)` as "ask the object to do `method`". Reading a public **field** has its own syntax,
with a dot and a dash: `(.-x point)` gives `3`.

## Static members

Methods and fields that belong to a class itself are written `Class/member`:

```clojure
(Math/max 3 7)                ; => 7
(Math/sqrt 16.0)              ; => 4.0
Math/PI                       ; => 3.141592653589793
Integer/MAX_VALUE             ; => 2147483647
java.io.File/separator        ; => "/" here, "\\" on Windows
(java.time.LocalDate/of 2024 5 17)    ; a static factory: builds a date
```

You can chain such calls, using the result of one as the object of the next:

```clojure
(-> (java.time.LocalDate/of 2024 5 17)
    (.plusDays 30)
    str)                      ; => "2024-06-16"
```

## Importing class names

Fully qualified names are a mouthful. `import` lets you use the short name, in the same way `require ... :as` shortens
namespaces:

```clojure
(import java.io.File)
(File. "notes/todo.txt")

(import '(java.util ArrayList HashMap))      ; several classes from one package
```

In a source file the `ns` form does it, as `(:import (java.util ArrayList))`, with no quote. The package `java.lang`
(with `String`, `Math`, `Integer`, `Thread` and others) is imported automatically.

## Methods are not functions

`.toUpperCase` and `Math/max` look like names you can pass around, but they are special syntax, not functions. This
fails:

```clojure
(map .toUpperCase ["a" "b"])      ; error: you cannot take a method as a value
```

Wrap the call in a function. A function literal works, as does `memfn`, which turns a method name into a function:

```clojure
(map #(.toUpperCase %) ["a" "b"])        ; => ("A" "B")
(map (memfn toUpperCase) ["a" "b"])      ; => ("A" "B")
```

And do not wrap every Java call in a Clojure function of its own just to avoid the dot. Wrap only where the wrapper
adds something, such as a clearer name or a cleaner argument list. Otherwise use interop directly.

## The big warning: mutable objects

Most Java collections and many other Java objects are **mutable**: `.add` really does change the list in place.

```clojure
(def shopping (java.util.ArrayList.))
(.add shopping "milk")
(.add shopping "bread")
```

This is exactly what Clojure's data structures avoid, with all the benefits that follow. So keep mutable objects
**small and local**: create one inside a function, fill it, and convert the result into a Clojure value before you
let it out. `vec` (and `set`, `into`) accept Java collections:

```clojure
(vec shopping)       ; => ["milk" "bread"]    an immutable vector; the list can be forgotten
```

If an API hands you mutable objects, convert them to Clojure data as soon as you can.

## Clojure values are Java objects too

Clojure is itself written in Java, so every Clojure value is a Java object, and you can poke at it:

```clojure
(class [1 2 3])             ; => clojure.lang.PersistentVector
(.count [1 2 3])            ; => 3
(class (cons 0 [1 2]))      ; => clojure.lang.Cons
```

You would not write production code this way, but it is a good way to see how the language is put together, and it
explains the odd-looking names in error messages: they are Java class names.

## Third-party libraries

Libraries written in Java are used the same way as the standard one. You add the library as a dependency in the project
file (the syntax is the same for Java and Clojure libraries), then import its classes and call them with the syntax
above.

## More interop tools

`doto` calls several methods on the same object and returns the object, which suits Java's setter-heavy style. `..` chains
method calls, each on the result of the one before:

```clojure
(doto (java.util.ArrayList.) (.add "b") (.add "a"))   ; => ["b" "a"]
(.. "  hello " trim toUpperCase)                     ; => "HELLO"
```

**Arrays.** Java arrays are mutable and have a fixed size. `int-array`, `double-array` and `object-array` make them,
`into-array` turns a collection into one, and `aget`, `aset` and `alength` work on them:

```clojure
(def a (int-array [1 2 3]))
(aset a 0 10)
(vec a)          ; => [10 2 3]
(alength a)      ; => 3
```

**Functions are Java objects too.** Every Clojure function implements `java.util.Comparator`, `Runnable` and `Callable`, so
you can pass one straight to a Java method that expects any of them:

```clojure
(let [names (java.util.ArrayList. ["ccc" "a" "bb"])]
  (java.util.Collections/sort names (fn [x y] (compare (count x) (count y))))
  names)                                  ; => ["a" "bb" "ccc"]
```

**proxy** creates an object that extends a Java class, which `reify` can't do. Here is a read-only list of squares made by
filling in the two methods that `AbstractList` leaves open:

```clojure
(def squares (proxy [java.util.AbstractList] []
               (get [i] (* i i))
               (size [] 4)))
(vec squares)    ; => [0 1 4 9]
```

**Exceptions.** `try` can have several `catch` clauses, picked by class, and a `finally` that runs no matter what. For your
own errors, `ex-info` creates an exception that carries a map of data, and `ex-data` gets it back:

```clojure
(try
  (throw (ex-info "out of stock" {:item "tea"}))
  (catch clojure.lang.ExceptionInfo e (ex-data e))
  (finally (println "checked the stock")))     ; => {:item "tea"}
```

## Calling Clojure from Java

Interop works the other way too. Java code calls Clojure through the class `clojure.java.api.Clojure`. `Clojure.var`
looks up a function by namespace and name and returns it as an `IFn`, which Java calls with `invoke`. Functions in any
namespace other than `clojure.core` need that namespace loaded first, and you do that by calling `require` the same way:

```java
import clojure.java.api.Clojure;
import clojure.lang.IFn;

IFn require = Clojure.var("clojure.core", "require");
require.invoke(Clojure.read("clojure.string"));

IFn upper = Clojure.var("clojure.string", "upper-case");
upper.invoke("hello");                    // "HELLO"
```

The same calls work from Clojure, which is handy for trying them out:

```clojure
((clojure.java.api.Clojure/var "clojure.core" "+") 1 2)   ; => 3
```

If Java needs a real class with its own name and methods, Clojure can generate one ahead of time with `gen-class`. That
is a build-time matter that this course leaves out. For most needs, `Clojure.var` is enough.

## Summary

`(Class. args)` makes an object, `(.method obj args)` calls a method, `(.-field obj)` reads a field, `Class/name`
reaches static members, and `import` shortens class names. Methods are not functions: wrap them with `#(...)` or
`memfn`. Convert mutable Java objects to Clojure data (`vec`) as soon as you can.

## New since the first edition

**Method values (Clojure 1.12).** A Java method can now be used as a function without wrapping it in `fn` or `memfn`.
Write `Class/method` for a static method, or `Class/.method` for an instance method:

```clojure
(map String/valueOf [1 2])               ; => ("1" "2")
(mapv String/.length ["ab" "cde"])       ; => [2 3]
```

**Running other programs (Clojure 1.12).** The `clojure.java.process` namespace starts operating-system processes:

```clojure
(require '[clojure.java.process :as proc])
(proc/exec "echo" "hello")               ; => "hello\n"
```

**Reading errors (Clojure 1.10).** `ex-message` returns the message of an exception, and `ex-data` returns the data map of
an `ex-info`, so you rarely need to call `.getMessage` yourself:

```clojure
(try (Integer/parseInt "x") (catch Exception e (ex-message e)))   ; => "For input string: \"x\""
```
