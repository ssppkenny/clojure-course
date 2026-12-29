(defn forget-phone [user]
  (if (contains? user :profile)
    (update user :profile dissoc :phone)
    user))
