(def plants (atom {}))

(defn add-plant [{name :name :as plant}]
  (swap! plants assoc name plant))

(defn remove-plant [name]
  (swap! plants dissoc name))

(defn find-plant [name]
  (get @plants name))
