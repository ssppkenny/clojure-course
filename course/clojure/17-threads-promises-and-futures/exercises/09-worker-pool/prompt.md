Write `process-all`, which takes a function `f`, a collection of jobs and a number of workers. It puts the jobs in a
`LinkedBlockingQueue` and starts that many workers on a fixed thread pool. Each worker repeatedly takes a job (waiting at
most 50 ms with `.poll`), and stops when there is none left. The results go into a map from job to `(f job)`, which
`process-all` returns once all the workers are done.
