(defn collect-all [fetch-page xf rf init done]
  (let [rf' ((comp cat xf) rf)
        finish (fn [acc]
                 (done (try (rf' acc)
                            (catch Throwable t {:error (ex-message t)}))))]
    (letfn [(next-page [index acc]
              (fetch-page index
                          (fn [page]
                            (cond
                              (instance? Throwable page)
                              (done {:error (ex-message page)})
                              (empty? page)
                              (finish acc)
                              :else
                              (let [[tag v] (try [:ok (rf' acc page)]
                                                 (catch Throwable t
                                                   [:error (ex-message t)]))]
                                (cond
                                  (= tag :error) (done {:error v})
                                  (reduced? v) (finish @v)
                                  :else (next-page (inc index) v)))))))]
      (next-page 0 init))))
