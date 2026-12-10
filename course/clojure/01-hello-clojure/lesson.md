---
id: clojure/hello-clojure
title: Hello, Clojure
source: original
requires: []
---
This first lesson is about the few ideas that every Clojure program is built from: calling functions, writing
numbers and text, giving things names, and defining your own functions. Nothing here is hard, but it is worth
reading slowly, because the *shape* of Clojure code (the parentheses and the order of things) is the part that
looks strange at first and then, after a day or two, stops looking strange at all.

You can try every example in this lesson. **Run** in an exercise below evaluates what is in its editor and shows
what the code printed and the value of its last expression. That "read, evaluate, print" cycle is exactly what
a REPL (the interactive prompt Clojure programmers live in) does.

## Everything is a call

Here is the traditional first program:

```clojure
(println "Hello, Clojure!")
```

Read it as *"call the function `println` with the string `"Hello, Clojure!"`"*. It prints the text, and then the
result panel shows `=> nil`. That `nil` is simply the value `println` returns: Clojure's way of saying "no
value". Printing is a side effect, not a result.

Notice where the parentheses are. In many languages you would write `println("...")`, with the function name
outside the brackets. In Clojure the name is **inside**, first, followed by its arguments:

```clojure
(function-name argument argument ...)
```

That one shape is the whole syntax for doing anything. Arithmetic, printing, defining a function, making a
decision: they all look like this, and learning to read it is most of what there is to learn about the syntax.

## The things you can write down

You can type these directly, and each evaluates to itself:

```clojure
42                 ; an integer
3.14               ; a floating-point number
"a string"         ; text goes in double quotes
true               ; and false: the two booleans
nil                ; "nothing"
```

A semicolon starts a comment that runs to the end of the line. (By habit, a comment sharing a line with code gets
one semicolon, and a comment on its own line gets two.) Commas count as spaces, so you will rarely see them.

Clojure comes with many ready-made functions. Two you will use constantly:

```clojure
(str "tea" "pot")        ; => "teapot"   joins anything into one string
(str "Room " 7)          ; => "Room 7"   non-strings are converted
(count "kettle")         ; => 6          how many characters
```

## Arithmetic is just more calls

There is no special operator syntax. `+` is an ordinary function, so it goes first like any other:

```clojure
(+ 2 3)                  ; => 5
(* 4 (+ 1 2))            ; => 12     calls nest, innermost first
(+ 1 2 3 4)              ; => 10     these functions accept any number of arguments
(- 100 1 2 3)            ; => 94     subtract the rest from the first
```

The upside of this uniformity is that nothing has precedence rules to memorise: the brackets say exactly what
happens first.

Division deserves a warning, because it does not behave like most languages:

```clojure
(/ 6 3)        ; => 2
(/ 7 2)        ; => 7/2     an exact fraction (a "ratio"), not 3 or 3.5
(quot 7 2)     ; => 3       the whole-number part of a division
(/ 7 2.0)      ; => 3.5     one decimal number makes the result a decimal
```

Integer division gives an exact ratio rather than throwing digits away. If you want a whole number, ask for it
with `quot`. If you want a decimal, make at least one of the numbers a decimal. This is the source of many a
surprise in the first exercises.

## Giving things names

`def` attaches a name to a value:

```clojure
(def boiling-point 100)
(def greeting (str "Hello, " "world"))

(+ boiling-point 5)      ; => 105
```

The value is evaluated first, so it can be any expression. The name, in Clojure terms a **symbol**, can contain
dashes, question marks and many other characters; the convention is lowercase words joined by dashes
(`boiling-point`, not `boilingPoint`). `def` is for names you want to keep around. For temporary names inside a
function there is a better tool, which a later lesson covers.

## Defining functions

`defn` defines a function: a name, a vector of parameter names in square brackets, and a body.

```clojure
(defn celsius->fahrenheit [c]
  (+ 32 (* c 1.8)))

(celsius->fahrenheit 100)    ; => 212.0
```

Three things are worth noticing, because they differ from what many people expect:

- **There is no `return`.** A function returns the value of its **last expression**. A body can have several
  expressions, and they run in order, but only the last one counts:

  ```clojure
  (defn announce [city]
    (println "Welcome to" city)     ; runs, but its value is thrown away
    (count city))                   ; this is the result
  ```

- **No commas, no types.** Parameters are separated by spaces, and you don't declare what type a parameter or a
  result has. Clojure checks types when the code runs, not before.
- **Printing is not returning.** `println` shows something to a person and returns `nil`. If another part of your
  program needs the answer, build it with `str` and *return* it. Exercises 3 and 4 below are about exactly this
  difference.

Whitespace is flexible, but the community has strong habits: two spaces of indentation, spaces rather than tabs,
and a short function may fit on one line.

## When it goes wrong

Everyone's code fails sometimes, and reading Clojure's complaints is a skill. Try these:

- `(/ 10 0)` fails with `ArithmeticException: Divide by zero`. Real errors are often followed by a very long
  stack trace; read the **first line** and ignore the rest until you need it. You will see Java names in
  messages, because Clojure runs on the Java platform. You don't need to know Java.
- A misspelled name: `Unable to resolve symbol: celsius->farenheit in this context`. Check the spelling.
- Too many closing brackets: `Unmatched delimiter: )`. Too few: here Run reports that your code ends inside an
  unfinished form. (A real REPL would simply wait for you to finish typing.)
- If you see something like `#object[user$greet 0x1f2a ...]` where you expected a value, you have named a
  function without calling it. Functions are values too, and a bare name just gives you the function. You
  probably left off the opening bracket.

## Order matters

A name must exist before the code that uses it is compiled, so definitions go **above** their uses and files read
from the bottom up: small helpers first, the main entry last. (When two functions really do call each other,
`declare` announces a name ahead of time.) Also remember that `def` and `defn` write into the same table of
names: define `price` twice and the second definition simply replaces the first.

## Numbers that don't fit

Whole numbers are `long`s: 64 bits, which goes up to about nine quintillion. If a result goes past that, Clojure throws an
error instead of quietly giving you a wrong answer:

```clojure
(* 9000000000 9000000000)     ; throws ArithmeticException: integer overflow
(*' 9000000000 9000000000)    ; => 81000000000000000000N
```

The versions with a quote, `+'`, `-'`, `*'`, `inc'` and `dec'`, switch to a big integer (shown with an `N` on the end) when
they need to. You can also write a big integer directly, as `9000000000N`.

Dividing whole numbers gives an exact **ratio**. Numbers with a decimal point are floating-point numbers, which are fast but
not exact, because most decimal fractions can't be stored exactly in binary:

```clojure
(/ 10 4)              ; => 5/2
(+ 1/3 1/3 1/3)       ; => 1N
(+ 0.1 0.2)           ; => 0.30000000000000004
(= 0.3 (+ 0.1 0.2))   ; => false
(double 1/3)          ; => 0.3333333333333333
(+ 0.1M 0.2M)         ; => 0.3M
```

The `M` makes a `BigDecimal`, an exact decimal. For money, count whole cents or use `M` numbers, never doubles.

## What you can do now

You can call functions, write numbers, strings and booleans, do arithmetic, name values with `def`, and write
your own functions with `defn`, returning their last expression. In the next lesson you will meet Clojure's
first collections.
