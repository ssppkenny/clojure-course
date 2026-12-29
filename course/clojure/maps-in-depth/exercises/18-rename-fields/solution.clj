(defn rename-fields [row]
  (set/rename-keys row {:fname :first-name :lname :last-name}))
