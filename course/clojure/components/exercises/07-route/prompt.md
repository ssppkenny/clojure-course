Write `route`, which takes a bus channel and a map from event type (the `:type` of each message) to a channel, and makes
each channel receive only the messages of its type. Messages of a type nobody asked for are dropped. Use `pub` and `sub`.
