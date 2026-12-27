`update-state` is defined. Because events are data, a list of events is a **log**: you can replay it. Write `states`, which takes an initial state and a
collection of events and returns a **vector** with the initial state first and then the state after each event.
