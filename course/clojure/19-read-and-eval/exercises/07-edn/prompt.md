`read-string` can execute code written in the text it reads (`#=(...)`), so it must not be used on data you
don't trust. Write `safe-read`, which takes a string and returns the data in it using the **EDN** reader
from `clojure.edn`. It must read ordinary data, and **refuse** (throw an exception for) text that tries to
run code.
