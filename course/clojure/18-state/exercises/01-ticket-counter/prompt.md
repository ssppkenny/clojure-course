Define `tickets`, an **atom** that starts at `0`, and `sell!`, a function of no arguments that counts one more ticket sold
and returns the new count. Use `swap!`. It must not lose a single sale even when many threads call it at the same time.
