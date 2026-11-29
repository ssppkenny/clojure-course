(ns units)

(def inches-per-foot 12)

(defn feet->inches [feet]
  (* feet inches-per-foot))

(ns report)

(defn describe-length [feet]
  (str feet " ft = " (units/feet->inches feet) " in"))
