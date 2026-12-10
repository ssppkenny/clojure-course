(declare unlocked)

(defn locked [events]
  (if-let [[e & more] (seq events)]
    (if (= e :coin) #(unlocked more) #(locked more))
    :locked))

(defn unlocked [events]
  (if-let [[e & more] (seq events)]
    (if (= e :push) #(locked more) #(unlocked more))
    :unlocked))

(defn final-state [events]
  (trampoline locked events))
