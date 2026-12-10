An online shop sends orders as JSON, like `{"id": 7, "status": "shipped", "items": ["tea", "cake"]}`. Write `read-order`,
which reads such a string (with `json` already required) and returns a Clojure map with **keyword keys**, the `:status` as a
**keyword** and the `:items` as a **set**.
