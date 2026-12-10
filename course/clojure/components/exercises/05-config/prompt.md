Write `deep-merge`, which merges any number of maps like `merge`, except that when two values for the same key are both
maps, they are merged too, all the way down. Then write `load-config`, which takes the defaults map, the text of an EDN
config file and a map of environment variables, and returns the defaults, overridden by the file, overridden by the
environment. The only environment variable it knows is `"PORT"`, which becomes `:port` as a number.
