Make `Counter` a component with a lifecycle. Its configuration is a `name`. `start` gives it a `:hits` atom starting at 0, and
`stop` sets `:hits` to `nil`. Also write the API: `hit!`, which counts one more hit and returns the new count, and
`running?`, which tells whether the counter has been started (and not stopped).
