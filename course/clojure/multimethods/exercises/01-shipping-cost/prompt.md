`shipping-cost` dispatches on an order's `:method`. Add the methods: `:standard` costs `5`, `:express` costs `10` plus `2`
for every kilogram in `:kg`, and `:pickup` costs `0`. Any other method should return `:unknown-method` instead of throwing.
