(ns clojure-course.content-test
  "Self-test of the course content: every exercise's solution must pass all its
  checks, and its starter must not. Runs real code in the worker JVM."
  (:require [clojure-course.examples :as examples]
            [clojure.test :refer [deftest is testing use-fixtures]]
            [clojure-course.content :as content]
            [clojure-course.eval :as ev]))

(use-fixtures :once (fn [f] (try (f) (finally (ev/stop!)))))

(def course (content/load-course))

(deftest structure
  (is (empty? (content/problems course))))

(deftest links-between-lessons-resolve
  ;; links look like (/lesson/track/lesson) or (/lesson/track/lesson#task); (#task) stays on the page
  (let [texts (for [track course
                    l (:lessons track)
                    t (concat [(:theory l)] (map :explanation (:exercises l)) (map :prompt (:exercises l)))
                    :when t]
                [l t])
        links (for [[l t] texts
                    [_ track lesson anchor] (re-seq #"\(/lesson/([\w-]+)/([\w-]+)(?:#([\w-]+))?\)" t)]
                [(:key l) track lesson anchor])
        local (for [[l t] texts
                    [_ anchor] (re-seq #"\(#([\w-]+)\)" t)]
                [l anchor])]
    (is (seq links) "the lessons do link to each other")
    (doseq [[k track lesson anchor] links
            :let [target (content/find-lesson course track lesson)]]
      (is target (str k " links to a lesson that does not exist: " track "/" lesson))
      (when (and target anchor)
        (is (content/find-exercise target anchor)
            (str k " links to a task that does not exist: " track "/" lesson "#" anchor))))
    (doseq [[l anchor] local]
      (is (content/find-exercise l anchor)
          (str (:key l) " has an in-page link to a task that does not exist: #" anchor)))))

(deftest solutions-pass-and-starters-fail
  (doseq [track course
          l (:lessons track)
          e (:exercises l)]
    (testing (:key e)
      (let [run (fn [code] (ev/check-code! (:key e) (:setup e) code (:checks e) (:timeout-ms e)))
            sol (run (:solution e))
            start (run (:starter e))]
        (is (= :ok (:status sol)) (str "solution status: " (pr-str (select-keys sol [:status :error]))))
        (is (every? :ok? (:results sol)) (str "solution results: " (pr-str (remove :ok? (:results sol)))))
        (is (:pass? sol))
        (is (not (:pass? start)) "the starter must not already pass")))))

(deftest prompt-examples-are-true
  ;; a ```clojure example block in a prompt shows `expression` and then `; => value`: the solution must give it
  (doseq [track course
          l (:lessons track)
          e (:exercises l)
          :let [exs (examples/examples (:prompt e))]
          :when (seq exs)]
    (testing (:key e)
      (is (not-any? #(= "?" (:value %)) exs) "an example that is not filled in")
      (let [r (ev/check-code! (:key e) (:setup e) (:solution e) (examples/->checks exs) (:timeout-ms e))]
        (is (= :ok (:status r)) (pr-str (select-keys r [:status :error])))
        (is (every? :ok? (:results r)) (pr-str (remove :ok? (:results r))))))))
