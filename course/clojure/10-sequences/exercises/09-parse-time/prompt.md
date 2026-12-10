Write `parse-time`, which takes a string like `"12:30"` or `"7:05"` (one or two digits for the hour, two for the minutes)
and returns `[hours minutes]` as numbers. Anything that is not exactly a time, such as `"12:3"` or `"at 12:30"`, gives `nil`.
