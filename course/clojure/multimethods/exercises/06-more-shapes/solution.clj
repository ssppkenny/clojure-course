(defmulti area :shape)
(defmethod area :circle [{:keys [r]}] (* Math/PI r r))
(defmethod area :rect [{:keys [w h]}] (* w h))

(defmethod area :triangle [{:keys [base height]}]
  (/ (* base height) 2))

(defmethod area :square [{:keys [side]}]
  (* side side))
