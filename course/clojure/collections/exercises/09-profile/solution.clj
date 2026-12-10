(defn public-profile [user]
  (assoc (select-keys user [:name])
         :email (get-in user [:contact :email] "none")))
