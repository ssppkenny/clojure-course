(defmethod chart-svg :bar [{:keys [width height] :as spec} data]
  (into [:svg {:width width :height height}] (bars spec data)))

(defmethod chart-svg :default [spec _]
  (throw (ex-info (str "unknown chart type " (:type spec)) {})))
