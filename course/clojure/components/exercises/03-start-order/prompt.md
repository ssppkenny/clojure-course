Write `start-order`, which takes a map from component name to the names it depends on, and returns a vector of all the
names in an order where every component comes **after** everything it depends on. Several orders may be correct, and any of
them is fine. You may assume there are no cycles.
