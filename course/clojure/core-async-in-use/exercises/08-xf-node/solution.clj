(defn xf->node [xf]
  {:init (fn [] nil)
   :step (fn [state msg] [state (into [] xf [msg])])})
