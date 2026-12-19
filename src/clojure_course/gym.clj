(ns clojure-course.gym
  "Drills: one card asks for one call of one function, from memory. Cards come from
  course/gym/*.edn; answers run in the worker JVM; spacing is a Leitner system."
  (:require [clojure-course.content :as content]
            [clojure-course.eval :as ev]
            [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str])
  (:import (java.io PushbackReader StringReader)))

(def ^:private gym-dir (io/file content/course-dir "gym"))

(defn- prepare [deck card]
  (assoc card
         :key (str "gym/" (:id deck) "/" (:id card))
         :deck (:id deck)
         :deck-title (:title deck)
         :setup (:setup deck "")
         :given (:given card "")))

(defn keys-deck?
  "A deck of key drills (structural editing): its cards are played in the browser, not run as code."
  [deck]
  (= :keys (:kind deck)))

(defn load-decks []
  (->> (.listFiles gym-dir)
       (filter #(str/ends-with? (.getName %) ".edn"))
       (sort-by #(.getName %))
       (mapv (fn [f]
               (let [deck (content/read-clj-file f)]
                 (update deck :cards #(mapv (partial prepare deck) %)))))))

;; --- spacing ----------------------------------------------------------------

(def ^:private day-ms (* 24 60 60 1000))
(def ^:private box-days [0 1 3 7 21 60])

(defn reschedule
  "New progress of a card after a :hit or a :miss at time now (ms). A hit before the
  card is due is extra practice and changes nothing."
  [{:keys [box due] :or {box 0 due 0} :as p} now result]
  (cond
    (= result :miss) (assoc p :box 0 :due now)
    (> due now) p
    :else (let [box (min (inc box) (dec (count box-days)))]
            (assoc p :box box :due (+ now (* (box-days box) day-ms))))))

(defn status [p now]
  (cond
    (nil? (:box p)) :new
    (<= (:due p) now) :due
    :else :later))

(defn session
  "Up to n cards: due ones (weakest first), then new ones in the given order, then,
  as extra practice, the ones that will be due soonest."
  [cards progress now n]
  (let [by (group-by #(status (get progress (:key %)) now) cards)
        p #(get progress (:key %))]
    (take n (concat (sort-by (comp (juxt :box :due) p) (:due by))
                    (:new by)
                    (sort-by (comp :due p) (:later by))))))

;; --- judging ----------------------------------------------------------------

(defn- read-forms [code]
  (binding [*read-eval* false]
    (with-open [r (PushbackReader. (StringReader. code))]
      (loop [forms []]
        (let [form (read {:eof ::eof} r)]
          (if (= ::eof form) forms (recur (conj forms form))))))))

(def ^:private aliases {"str" "clojure.string" "set" "clojure.set" "tc" "tablecloth.api" "sql" "honey.sql" "clojure.core" nil})

(defn- full-name [sym]
  (let [ns (namespace sym)]
    (symbol (get aliases ns ns) (name sym))))

(defn- calls? [form f]
  (and (seq? form) (symbol? (first form)) (= (full-name (first form)) (full-name f))))

(defn- run [{:keys [key setup given wrap]} code]
  ;; the newline keeps a trailing comment from swallowing the rest of the wrapper
  (ev/run-code! key (str setup "\n" given) (str/replace (or wrap "%s") "%s" (str code "\n")) 10000))

(defn- value
  "The printed result as data, or the text itself when it isn't one piece of data (a dataset
  prints as a table)."
  [printed]
  (try
    (with-open [r (PushbackReader. (StringReader. printed))]
      (let [opts {:default vector :eof ::eof}
            v (edn/read opts r)]
        (if (= ::eof (edn/read opts r)) v printed)))
    (catch Exception _ printed)))

(defn judge
  "Verdict on the learner's code for a card: {:verdict :pass|:fail|:other, :got, :want, :error}.
  :other means the attempt doesn't count: not one form, or the right result by another function."
  [card code]
  (let [forms (try (read-forms code) (catch Exception _ nil))]
    (cond
      (nil? forms) {:verdict :fail :error "I can't read that. Check your parentheses and quotes."}
      (not= 1 (count forms)) {:verdict :other :error "Write exactly one call."}
      :else (let [want (run card (:answer card))
                  got (run card code)
                  right? (and (= :ok (:status got)) (= (value (:value got)) (value (:value want))))]
              {:verdict (cond
                          (not right?) :fail
                          (calls? (first forms) (:fn card)) :pass
                          :else :other)
               :want (:value want)
               :got (:value got)
               :error (cond
                        (not= :ok (:status got)) (:error got)
                        (and right? (not (calls? (first forms) (:fn card))))
                        (str "Right result, but this card drills " (:fn card) "."))}))))
