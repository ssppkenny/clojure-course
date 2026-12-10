(defmulti shipping-cost :method)

(defmethod shipping-cost :standard [_] 5)
(defmethod shipping-cost :express [order] (+ 10 (* 2 (:kg order))))
(defmethod shipping-cost :pickup [_] 0)
(defmethod shipping-cost :default [_] :unknown-method)
