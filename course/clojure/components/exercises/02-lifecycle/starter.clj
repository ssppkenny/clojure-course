(defprotocol Lifecycle
  (start [component])
  (stop [component]))

(defrecord Counter [name hits])

;; your code: the lifecycle (in the record), hit! and running?
