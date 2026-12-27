Write `errors`, which takes a form map `{:name .. :team .. :points ..}` and returns a **vector** of error messages (empty when the form is fine). `"Name is required"` when the name is blank (empty or only spaces), and `"Points must be 0 to 100"` when `:points` is not a number or is not between 0 and 100 (including both ends).
The name message comes first.
