(defprotocol Describable
  (label [this])
  (summary [this]))

(defrecord Cat [name lives]
  Describable
  (label [this] (str "Cat: " name))
  (summary [this] (str name " has " lives " lives")))

(defrecord Dog [name tricks]
  Describable
  (label [this] (str "Dog: " name))
  (summary [this] (str name " knows " (count tricks) " tricks")))
