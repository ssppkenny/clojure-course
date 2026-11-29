This item spec is supposed to require a positive integer price, but an item with a **string** price is accepted. Run
`(s/valid? :shop/item {:name "Tea" :price "cheap"})`, find the mistake in the code, and fix it.
