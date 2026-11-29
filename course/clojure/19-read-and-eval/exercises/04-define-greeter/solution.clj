(defn define-greeter! [fn-name message]
  (let [params (vector 'who)
        body (list 'str message " " 'who)]
    (eval (list 'defn fn-name params body))))
