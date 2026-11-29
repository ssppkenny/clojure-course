The `Switch` protocol is defined. Use `reify` to make `lamp`, an object implementing it, where `turn-on` returns `:on`
and `turn-off` returns `:off`. Then make `jammed`, a **partial** implementation: its `turn-on` returns `:on`, and it
leaves `turn-off` out.
