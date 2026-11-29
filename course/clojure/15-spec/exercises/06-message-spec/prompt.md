Register specs for a small message map. `:mail/to` and `:mail/subject` are strings, and `:mail/priority` is an integer from
1 to 5 (use `s/int-in`, whose upper limit is **exclusive**, so it takes `1` and `6`). Then register `:mail/message`, a map
that **requires** `:to` and `:subject` (unqualified keys) and **may have** a `:priority`, using `:opt-un`.
