(defn start-once [f]
  (let [p (a/promise-chan)]
    (a/thread (a/>!! p (f)))
    p))
