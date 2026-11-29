(defn register [user]
  (when-not (:email user)
    (throw (ex-info "An email is required" {:user user})))
  :registered)

(defn try-register [user]
  (try
    (register user)
    (catch clojure.lang.ExceptionInfo e
      (ex-message e))))
