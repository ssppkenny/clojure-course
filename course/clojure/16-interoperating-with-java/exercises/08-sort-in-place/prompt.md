`sort-by-length!` is supposed to sort a mutable `java.util.ArrayList` of strings **in place**, shortest first. It uses
Clojure's `sort-by`, which returns a new sorted sequence and leaves the list untouched, so the list the caller holds is still
unsorted. Fix it with `java.util.Collections/sort`, passing a Clojure function as the comparator. Return the list.
