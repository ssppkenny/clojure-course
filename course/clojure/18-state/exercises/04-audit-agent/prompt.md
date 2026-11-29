The shop must record an audit entry for every change to its ledger. `record!` is given: it appends an event to the `audit`
atom (a stand-in for a real, side-effecting service). Make `ledger` an **agent** holding a map from entry names to amounts,
and `add-entry` a function that `send`s an update that records `[:add name]` **and** adds the entry, so that each addition is
audited **exactly once**.
