(ns clojure-course.steps-test
  "The Steps button: the values along -> and ->> pipelines. Runs real code in the worker JVM."
  (:require [clojure.test :refer [deftest is testing use-fixtures]]
            [clojure-course.eval :as ev]))

(use-fixtures :once (fn [f] (try (f) (finally (ev/stop!)))))

(defn steps
  ([code] (steps code []))
  ([code calls] (ev/steps! "steps/test" "" code calls 3000)))

(defn values [r] (mapv #(mapv :value (:steps %)) (:pipelines r)))
(defn labels [r] (mapv #(mapv :label (:steps %)) (:pipelines r)))

(deftest a-pipeline-at-top-level
  (let [r (steps "(->> [1 2 3 4]\n  (filter odd?)\n  (map #(* 10 %)))")]
    (is (= :ok (:status r)))
    (is (= [["[1 2 3 4]" "(1 3)" "(10 30)"]] (values r)))
    (is (= [["[1 2 3 4]" "(filter odd?)" "(map #(* 10 %))"]] (labels r)))))

(deftest thread-first-and-as
  (is (= [["{:n 1}" "{:n 2}" "2"]] (values (steps "(-> {:n 1} (update :n inc) :n)"))))
  (is (= [["1" "2" "[2]"]] (values (steps "(as-> 1 x (inc x) [x])")))))

(deftest a-function-uses-the-calls-of-the-checks
  (let [r (steps "(defn total [xs]\n  (->> xs (map inc) (reduce +)))" '[(total [1 2]) (total [5])])]
    (is (= [["[1 2]" "(2 3)" "5"]] (values r)))
    (is (= "(total [1 2])" (:call (first (:pipelines r))))))
  (testing "the learner's own call comes first"
    (let [r (steps "(defn f [x] (-> x inc))\n(f 7)" '[(f 1)])]
      (is (= [["7" "8"]] (values r)))
      (is (nil? (:call (first (:pipelines r))))))))

(deftest a-step-that-throws
  (let [r (steps "(->> [1 2] (map str) (reduce +) (str \"total \"))")
        [a b c d] (:steps (first (:pipelines r)))]
    (is (= ["[1 2]" "(\"1\" \"2\")"] [(:value a) (:value b)]))
    (is (:error c) "the failing step carries the message")
    (is (nil? (:value d)))
    (is (nil? (:error d)))))

(deftest a-lazy-step-that-throws
  (let [r (steps "(->> [1 0] (map #(/ 1 %)) (reduce +))")]
    (is (re-find #"Divide by zero" (str (:error (second (:steps (first (:pipelines r))))))))))

(deftest nested-and-endless
  (is (= 2 (count (:pipelines (steps "(->> [1 2] (map #(-> % inc)) (reduce +))")))))
  (let [r (steps "(->> (range) (map inc) (take 2))")]
    (is (= "(1 2)" (last (first (values r)))))))

(deftest nothing-to-show
  (is (= [] (:pipelines (steps "(map inc [1 2])"))))
  (is (= [] (:pipelines (steps "'(->> 1 inc)"))) "quoted code is data")
  (testing "a pipeline that nothing calls has labels and no values"
    (is (= [[nil nil]] (values (steps "(defn f [x] (->> x inc))"))))))

(deftest broken-code
  (is (= :error (:status (steps "(->> [1 2]"))))
  (is (= :timeout (:status (steps "(loop [] (recur))")))))
