Price lists arrive as EDN text in which money is written with the tag `#shop/money` and a number of cents, for example
`"{:tea #shop/money 400}"`. Write `parse-prices`, which reads such text and turns every tagged value into a map
`{:cents n}`. Plain EDN reading fails on an unknown tag.
