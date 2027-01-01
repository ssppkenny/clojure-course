(defn run-graph [nodes connections messages]
  (loop [queue (into clojure.lang.PersistentQueue/EMPTY
                     (for [m messages, s (connections :in)] [s m]))
         states (update-vals nodes (fn [node] ((:init node))))
         out []]
    (if-let [[target msg] (peek queue)]
      (if-let [node (nodes target)]
        (let [[state' outs] ((:step node) (states target) msg)]
          (recur (into (pop queue)
                       (for [o outs, s (connections target)] [s o]))
                 (assoc states target state')
                 out))
        (recur (pop queue) states (conj out msg)))
      out)))
