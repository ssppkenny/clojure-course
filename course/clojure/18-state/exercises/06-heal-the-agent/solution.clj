(def score-agent (agent "ok"))

(send score-agent + 99)    ; BOOM! You can't add 99 to a string

(defn heal! [a new-value]
  (when (agent-error a)
    (restart-agent a new-value :clear-actions true)))
