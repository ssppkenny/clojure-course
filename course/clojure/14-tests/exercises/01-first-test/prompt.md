Write a test named `test-finding` with `deftest`. It must make **two** assertions with `is`: searching for `"Moss"` in
`items` finds it, and searching for `"Rose"` finds nothing (`nil`). Check runs your test against the real
`find-by-name` (it must pass) and against broken versions (it must fail).
