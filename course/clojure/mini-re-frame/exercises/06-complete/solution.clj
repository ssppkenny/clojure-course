(defn complete-fx [{:keys [db]} _]
  (let [{:keys [mode pomodoros-completed]} db
        done (if (= mode :work) (inc pomodoros-completed) pomodoros-completed)
        next-mode (cond (not= mode :work) :work
                        (zero? (mod done 4)) :long-break
                        :else :short-break)]
    {:db (assoc db :mode next-mode :time-remaining (durations next-mode)
                :running? false :pomodoros-completed done)
     :timer :stop}))
