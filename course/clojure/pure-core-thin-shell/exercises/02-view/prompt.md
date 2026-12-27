Write `view`, which takes a state and returns **hiccup**: `[:div {:class "thermostat"} A B C]` where A is `[:p "Now: " temp]`, B is `[:p "Target: " target]`, and
C is a `:p` with the attributes `{:class "on"}` and the text `"Heating"` when `:heating?` is true, or `{:class "off"}` and `"Idle"` when it is not.
