Write `evaluate`, which takes an expression and an environment (a map from symbols to values). A symbol evaluates to what the
environment holds for it. If the symbol is not in the environment, throw an exception whose message is `Unbound symbol: ` followed
by the symbol. Everything else (numbers, strings, keywords, booleans, `nil`) evaluates to itself.
