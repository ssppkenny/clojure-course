A shop keeps its stock in a ref. Two side effects are involved when it sells something:

1. `charge-card!` records a payment in the `charges` atom (a stand-in for calling a payment service). It must never run
   inside a transaction, which might retry it. Wrap its body in `io!` so that doing so throws.
2. `sell!` takes `qty` items out of `stock` in a transaction and sends `qty` to the `receipts` agent with `conj`. Because the
   send happens inside `dosync`, the agent receives it only if the transaction commits.
