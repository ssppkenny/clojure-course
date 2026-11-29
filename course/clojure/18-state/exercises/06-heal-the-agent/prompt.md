`score-agent` has failed: its update function threw an exception on another thread, and now it rejects every `send`. Write
`heal!`, which takes an agent and a new value. If the agent has failed (`agent-error`), restart it with the new value and
**clear** its pending actions; if it is fine, leave it alone.
