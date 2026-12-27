(ns clojure-course.gym-test
  "The Gym: scheduling and judging rules, and a self-test of every card.
  Judging runs real code in the worker JVM."
  (:require [clojure.data.json :as json]
            [clojure.java.shell :as sh]
            [clojure.string :as str]
            [clojure.test :refer [deftest is testing use-fixtures]]
            [clojure-course.eval :as ev]
            [clojure-course.gym :as gym]))

(use-fixtures :once (fn [f] (try (f) (finally (ev/stop!)))))

(def now 1000000000000)
(def day (* 24 60 60 1000))

(deftest scheduling
  (testing "a hit on a due card moves it up a box and further out"
    (is (= {:box 1 :due (+ now day)} (gym/reschedule {} now :hit)))
    (is (= {:box 2 :due (+ now (* 3 day))} (gym/reschedule {:box 1 :due now} now :hit))))
  (testing "a miss sends it back to the start, due at once"
    (is (= {:box 0 :due now} (gym/reschedule {:box 4 :due (+ now day)} now :miss))))
  (testing "extra practice before the due date changes nothing"
    (is (= {:box 2 :due (+ now day)} (gym/reschedule {:box 2 :due (+ now day)} now :hit))))
  (testing "the last box is the ceiling"
    (is (= 5 (:box (gym/reschedule {:box 5 :due now} now :hit))))))

(deftest session-order
  (let [cards [{:key "new"} {:key "later"} {:key "due-high"} {:key "due-low"}]
        progress {"later" {:box 2 :due (+ now day)}
                  "due-high" {:box 3 :due (- now day)}
                  "due-low" {:box 0 :due now}}]
    (is (= ["due-low" "due-high" "new" "later"] (map :key (gym/session cards progress now 10))))
    (is (= ["due-low" "due-high"] (map :key (gym/session cards progress now 2))))))

(def card {:key "gym/t/assoc" :fn 'assoc :setup "" :given "(def m {:a 1})" :answer "(assoc m :b 2)"})

(defn verdict [c code] (:verdict (gym/judge c code)))

(deftest judging
  (is (= :pass (verdict card "(assoc m :b 2)")))
  (is (= :fail (verdict card "(assoc :b m 2)")) "wrong order")
  (is (= :fail (verdict card "(assoc m :b 3)")) "wrong value")
  (is (= :fail (verdict card "(assoc m :b 2")) "unbalanced")
  (is (= :other (verdict card "(merge m {:b 2})")) "right result, but not the drilled function")
  (is (= :other (verdict card "")) "nothing typed")
  (is (= :other (verdict card "m (assoc m :b 2)")) "more than one form")
  (is (= :pass (verdict card "(assoc m :b 2) ; a comment"))))

(deftest judging-aliases-and-wraps
  (let [c {:key "gym/t/split" :fn 'str/split :setup "(require '[clojure.string :as str])" :given ""
           :answer "(str/split \"a b\" #\" \")"}]
    (is (= :pass (verdict c "(clojure.string/split \"a b\" #\" \")"))))
  (let [c {:key "gym/t/swap" :fn 'swap! :setup "" :given "(def a (atom 1))"
           :answer "(swap! a + 5)" :wrap "(do %s @a)"}]
    (is (= :pass (verdict c "(swap! a + 5)")) "state is fresh for the learner's run")
    (is (= :fail (verdict c "(swap! a + 4)")))))

(def all-decks (gym/load-decks))
(def decks (remove gym/keys-deck? all-decks))   ; decks of code cards
(def key-decks (filter gym/keys-deck? all-decks))

(deftest deck-structure
  (is (<= 8 (count decks)))
  (is (apply distinct? (map :id all-decks)))
  (doseq [d decks]
    (is (apply distinct? (map :id (:cards d))) (:id d))
    (doseq [c (:cards d)]
      (is (every? #(not (str/blank? (str (% c)))) [:id :fn :task :answer :sig]) (:key c)))))

(defn swap-first-two
  "The answer with its first two arguments exchanged, or nil when it has fewer than two."
  [answer]
  (let [[f a b & more] (read-string answer)]
    (when (some? b) (pr-str (list* f b a more)))))

(deftest every-card-works-and-drills-the-order
  (doseq [d decks, c (:cards d)]
    (testing (:key c)
      (is (= :pass (verdict c (:answer c))) (pr-str (gym/judge c (:answer c))))
      (when-let [wrong (and (not (:symmetric c)) (swap-first-two (:answer c)))]
        (is (not= :pass (verdict c wrong)) (str "swapped arguments must not pass: " wrong))))))

(deftest values-that-do-not-print-as-data
  ;; a dataset prints as a table, whose first word alone would make any two "equal"
  (let [c {:key "gym/t/ds" :fn 'tc/head :setup "(require '[tablecloth.api :as tc])"
           :given "(def ds (tc/dataset {:x [1 2 3]}))" :answer "(tc/head ds 2)"}]
    (is (= :pass (verdict c "(tc/head ds 2)")))
    (is (= :pass (verdict c "(tablecloth.api/head ds 2)")))
    (is (= :fail (verdict c "(tc/head ds 1)")))))

(deftest key-drill-cards
  ;; the cards of the structural editing deck are judged in the browser, by resources/public/paredit.js;
  ;; this runs the same engine under Node against every card (the script also tests the engine itself)
  (is (= 1 (count key-decks)))
  (doseq [d key-decks, c (:cards d)]
    (is (every? #(not (str/blank? (str (% c)))) [:id :task :before :after]) (:key c))
    (is (seq (:commands c)) (:key c)))
  (let [f (java.io.File/createTempFile "key-deck" ".json")]
    (try
      (spit f (json/write-str (first key-decks)))
      (let [{:keys [exit out err]} (sh/sh "node" "test/js/paredit-test.mjs" (str f))]
        (is (= 0 exit) (str out err)))
      (finally (.delete f)))))

(deftest structure-help-test
  ;; resources/public/structure.js (bracket colours by depth, the form at the cursor, the parts panel):
  ;; the reading of forms is tested under Node; test/browser/editor-test.mjs tests it in the page
  (let [{:keys [exit out err]} (sh/sh "node" "test/js/structure-test.mjs")]
    (is (= 0 exit) (str out err))))
