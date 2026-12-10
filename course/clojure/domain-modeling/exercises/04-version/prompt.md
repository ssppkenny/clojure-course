App versions such as 1.10.0 and 1.9.3 must sort by major, then minor, then patch number. Make the `Version` record
implement `Comparable` that way, and write `latest`, which returns the highest version in a collection.
