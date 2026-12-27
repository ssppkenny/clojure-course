(defn ui-update [state [kind arg]]
  (case kind
    :load (assoc state :status :loading :error nil)
    :loaded (if-let [track (:ok arg)]
              (assoc state :status :ready :track track :error nil)
              (assoc state :status :error :track nil :error (:error arg)))
    state))
