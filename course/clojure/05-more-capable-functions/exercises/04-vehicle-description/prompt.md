Define a multimethod `vehicle-description` that dispatches on the `:kind` of a vehicle map (a keyword works as the
dispatch function). Return strings built with `str`:

- `:bike`: `"A bike with "`, the `:gears`, `" gears"`;
- `:car`: `"A car with "`, the `:doors`, `" doors"`;
- `:electric-car`: `"A quiet electric car with "`, the `:doors`, `" doors"`;
- any other kind: `"Some vehicle"`. Use the `:default` dispatch value.
