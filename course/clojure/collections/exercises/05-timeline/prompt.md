Write `timeline`, which takes a collection of event maps with `:year` and `:what` and returns a **sorted map** from year
to what happened, earliest first. Then write `since`, which takes a timeline and a year and returns a vector of the events
(the `:what` values) from that year on, using `subseq`.
