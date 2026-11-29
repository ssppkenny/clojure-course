(s/def :mail/to string?)
(s/def :mail/subject string?)
(s/def :mail/priority (s/int-in 1 6))

(s/def :mail/message
  (s/keys :req-un [:mail/to :mail/subject]
          :opt-un [:mail/priority]))
