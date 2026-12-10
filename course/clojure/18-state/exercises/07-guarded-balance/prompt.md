`account` is an atom holding a balance. Give it a **validator** so that the balance can never go below zero, and change
`withdraw!` to return `:refused` (and leave the balance alone) when a withdrawal would be too large. Otherwise it returns the
new balance.
