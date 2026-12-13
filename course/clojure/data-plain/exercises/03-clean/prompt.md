Each order is a map with `:item`, `:qty` and `:price`, and either number may be `nil`. Write `clean`, which **drops** orders
without a price, and in the rest **fills** a missing quantity with `1`. Return a vector.
