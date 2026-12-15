Write `stream-limit`, which takes a sequence of numbers and a tolerance. It looks for two neighbouring items that differ by
less than the tolerance, and returns the **second** of them. If there are none, it returns `nil`.
