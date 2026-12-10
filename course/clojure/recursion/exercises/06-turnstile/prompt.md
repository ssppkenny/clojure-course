A turnstile is either locked or unlocked. A `:coin` unlocks it, and a `:push` locks it again. `locked` and `unlocked` each
take the remaining events and hand over to each other; when the events run out, they return the state they are in. This
works for a few events, but a million events blow the stack. Fix it with `trampoline`, keeping `final-state` as the entry
point.
