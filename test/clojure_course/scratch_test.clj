(ns clojure-course.scratch-test
  "The Scratchpad: every expression with its own result. Runs real code in the worker JVM."
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is testing use-fixtures]]
            [clojure-course.eval :as ev]))

(use-fixtures :once (fn [f] (try (f) (finally (ev/stop!)))))

(defn pad [code] (ev/scratch! code 3000))

(deftest every-form-has-its-result
  (let [r (pad "(def xs [1 2 3])\n; a comment\n(map inc xs)\n  (reduce +\n          xs)")]
    (is (= :ok (:status r)))
    (is (= ["(def xs [1 2 3])" "(map inc xs)" "(reduce +\n          xs)"] (map :source (:forms r))))
    (is (= ["(2 3 4)" "6"] (rest (map :value (:forms r)))))))

(deftest printing-belongs-to-its-form
  (let [[a b] (:forms (pad "(println \"hello\")\n(+ 1 1)"))]
    (is (= ["hello\n" "nil"] [(:out a) (:value a)]))
    (is (= ["" "2"] [(:out b) (:value b)]))))

(deftest an-error-stops-at-its-form
  (let [r (pad "(+ 1 1)\n(/ 1 0)\n(+ 2 2)")
        [a b & more] (:forms r)]
    (is (= "2" (:value a)))
    (is (re-find #"Divide by zero" (:error b)))
    (is (empty? more))
    (is (= 1 (:skipped r)))))

(deftest the-usual-helpers-are-there
  (let [[a b] (:forms (pad "(str/join \", \" (set/union #{1} #{2}))\n(doc update)"))]
    (is (str/includes? (:value a) "1"))
    (is (str/includes? (:out b) "[m k f]") "doc shows the argument order")))

(deftest each-run-is-fresh
  (pad "(def left-over 1)")
  (is (:error (first (:forms (pad "left-over"))))))

(deftest endless-and-broken
  (is (= "(0 1 2)" (:value (first (:forms (pad "(take 3 (range))"))))))
  (is (= :error (:status (pad "(map inc [1 2]"))))
  (is (= :timeout (:status (pad "(loop [] (recur))")))))

(deftest a-library-can-be-required-run-after-run
  ;; precompiled libraries cannot be loaded a second time once removed
  (doseq [lib ["clojure.zip" "clojure.data" "clojure.core.reducers"]]
    (let [code (str "(require '[" lib " :as l]) 1")]
      (is (= "1" (:value (last (:forms (pad code))))) lib)
      (is (= "1" (:value (last (:forms (pad code))))) (str lib ", second run")))))

(deftest the-learners-own-namespaces-still-go
  (pad "(ns my.thing) (def x 1)")
  (is (:error (first (:forms (pad "my.thing/x"))))))

(deftest the-data-libraries-are-ready-when-used
  (let [r (ev/scratch! "(-> (tc/dataset {:x [1 2]}) (tc/head 1))\n(transduce identity k/mean [1 3])" 5000)]
    (is (= :ok (:status r)))
    (is (str/includes? (:value (first (:forms r))) "| :x |"))
    (is (= "2.0" (:value (second (:forms r)))))))

(deftest sql-is-ready-when-used
  (let [r (ev/scratch! "(def db (jdbc/get-connection \"jdbc:sqlite::memory:\"))\n(jdbc/execute! db (sql/format {:select [[[:+ 1 1] :two]]}) {:builder-fn rs/as-unqualified-lower-maps})\n(h/select :a)" 5000)]
    (is (= :ok (:status r)))
    (is (= "[{:two 2}]" (:value (second (:forms r)))))
    (is (= "{:select [:a]}" (:value (nth (:forms r) 2))))))
