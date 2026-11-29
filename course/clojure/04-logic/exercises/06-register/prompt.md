Write two functions. `register` takes a user map. If the user has no `:email` it throws
`(ex-info "An email is required" {:user user})`; otherwise it returns `:registered`. `try-register` takes a user,
calls `register`, and returns its result, or, if an `ExceptionInfo` is thrown, the exception's message.
