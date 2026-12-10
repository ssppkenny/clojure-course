`nanos-in-years` works out how many nanoseconds there are in a number of years (of 365 days). It works for one year, but
`(nanos-in-years 1000)` throws an `ArithmeticException`. Fix it so that it gives the exact answer for any number of years.
