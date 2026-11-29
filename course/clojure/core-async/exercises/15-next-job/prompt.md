Write `next-job`: return a channel that delivers `[:high job]` if `high` has a
job ready, otherwise `[:low job]` if `low` has one, otherwise `:none`. It must
never wait.
