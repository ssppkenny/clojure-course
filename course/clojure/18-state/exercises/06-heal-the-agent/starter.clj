(def score-agent (agent "ok"))

(send score-agent + 99)    ; BOOM! You can't add 99 to a string

(defn heal! [a new-value]
  nil) ; your code
