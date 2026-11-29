`*mood*` is a dynamic var. Write `mood-in-thread`, which takes a mood and returns the value of `*mood*` as seen from
**another thread** where it has been `binding`-ed to that mood. Start the thread yourself, and get the answer back
through a promise. The binding must not be visible in any other thread.
