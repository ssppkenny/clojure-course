(defprotocol Describable
  (label [this])
  (summary [this]))

(defrecord Cat [name lives]
  Describable
  (label [this] (str "Cat: " name))
  (summary [this] (str name " has " lives " lives")))

;; your code: the Dog record
