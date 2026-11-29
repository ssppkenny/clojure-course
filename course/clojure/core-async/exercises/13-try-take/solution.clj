(defn try-take [ch f]
  (go (let [v (<! ch)]
        (try
          {:ok (f v)}
          (catch Throwable t
            {:error (ex-message t)})))))
