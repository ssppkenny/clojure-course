`index-by-id` builds a map from each item's `:id` to the item, using a transient for speed. It works for five items, but
for twenty it loses most of them. Find the mistake and fix it, still using a transient.
