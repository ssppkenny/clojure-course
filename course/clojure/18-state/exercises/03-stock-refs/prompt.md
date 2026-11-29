Track a shop's stock with **two refs**: `stock` (a map from item names to quantities, starting empty) and `total-qty` (a
number, starting at `0`). `receive` takes an item name and a quantity and adds the quantity to that item **and** to the total
in a **single transaction**, so that no other thread can ever see one without the other.
