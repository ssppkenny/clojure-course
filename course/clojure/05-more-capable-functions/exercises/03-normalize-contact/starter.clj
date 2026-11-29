(defn contact-format [contact]
  (cond
    (vector? contact) :pair
    (contains? contact :name) :standard
    (contains? contact :full-name) :alternative))

;; your code: defmulti normalize-contact, then one defmethod for each format
