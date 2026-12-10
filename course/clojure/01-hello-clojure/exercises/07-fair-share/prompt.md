`share` splits an amount between a number of people. It converts to a `double` first, and doubles are not exact: ten
shares of 1 add up to `0.9999999999999999`, not `1`. Make it exact, so that `(share 10 3)` is the ratio `10/3` and the
shares always add back up to the amount.
