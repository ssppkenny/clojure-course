`total-length` adds up the lengths of a collection of strings, but the `.length` call inside it uses reflection. Add a
type hint so that the compiler knows the items are `String`s. To check, Check passes a `StringBuilder`: with the hint, that
fails with a `ClassCastException`, because a hint is a promise about the class.
