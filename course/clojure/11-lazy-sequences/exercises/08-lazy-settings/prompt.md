Loading the settings is slow, so the program should only do it if something actually asks for a setting, and then only
once. Right now `settings` is loaded as soon as the code runs. Change `settings` so that loading is delayed, and change
`theme` to match. `loads` counts how often `load-settings` runs.
