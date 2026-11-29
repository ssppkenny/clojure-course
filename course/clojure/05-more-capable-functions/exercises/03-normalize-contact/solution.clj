(defn contact-format [contact]
  (cond
    (vector? contact) :pair
    (contains? contact :name) :standard
    (contains? contact :full-name) :alternative))

(defmulti normalize-contact contact-format)

(defmethod normalize-contact :pair [contact]
  {:name (first contact) :email (second contact)})

(defmethod normalize-contact :standard [contact]
  contact)

(defmethod normalize-contact :alternative [contact]
  {:name (:full-name contact) :email (:mail contact)})
