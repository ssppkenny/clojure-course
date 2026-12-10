The two tests below share the `basket` atom, and each one expects to start with an empty basket. Run alone, each passes,
but together the second one sees what the first one left behind. Write a fixture `with-empty-basket` that empties the basket
before the test and again afterwards (even if the test throws), and register it to run around **each** test.
