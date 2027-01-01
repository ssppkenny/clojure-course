(defn collect-all [fetch-page xf rf init done]
  (let [rf' (xf rf)]
    (letfn [(next-page [index acc]
              (fetch-page index
                          (fn [page]
                            (if (empty? page)
                              (done (rf' acc))
                              (next-page (inc index)
                                         (reduce rf' acc page))))))]
      (next-page 0 init))))
