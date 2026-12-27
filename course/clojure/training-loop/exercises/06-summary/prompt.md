Write `summary`, which takes a trainer state and returns a map `{:epochs n :accuracy a :status s}`. `:epochs` is the epoch count; `:accuracy` is the last number in `:history` (`nil` if there is none); `:status` is `:training` if the trainer is running, else `:converged` if the last accuracy is `1.0`, else `:stopped`.
Nothing is stored: all of it is derived from the state.
