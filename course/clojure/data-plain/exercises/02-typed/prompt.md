Rows read from CSV hold strings. Write `typed`, which takes one row such as `{:item "tea" :qty "2" :price "3.5"}` and
returns it with `:qty` as a whole number and `:price` as a decimal number. An empty field must become `nil`.
