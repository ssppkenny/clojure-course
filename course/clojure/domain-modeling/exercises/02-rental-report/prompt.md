Rentals refer to riders and bikes by id, and `riders` and `bikes` are index maps from id to entity. Write `rental-report`,
which takes the two index maps and a collection of rentals and returns a vector of maps with the rider's `:name`, the
bike's `:model` and the rental's `:minutes`, in the order of the rentals.
