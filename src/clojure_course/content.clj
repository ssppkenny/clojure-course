(ns clojure-course.content
  "Loads and validates the course/ directory."
  (:require [clojure.edn :as edn]
            [clojure.java.io :as io]
            [clojure.string :as str]))

(def course-dir "course")

(defn- read-clj-file
  "Exercise files hold code, so use the Clojure reader (EDN has no #() literal)."
  [f]
  (try
    (binding [*read-eval* false]
      (read-string (slurp f)))
    (catch Exception e
      (throw (ex-info (str "Cannot read " f ": " (ex-message e)) {:file (str f)} e)))))

(defn- parse-front-matter
  "Returns [meta-map body]. Front matter is lines of `key: value` between --- lines."
  [text]
  (if-let [[_ fm body] (re-matches #"(?s)---\n(.*?)\n---\n(.*)" text)]
    [(into {}
           (for [line (str/split-lines fm)
                 :let [[_ k v] (re-matches #"([\w-]+):\s*(.*?)\s*(?:#.*)?" line)]
                 :when k]
             [(keyword k) (if (re-find #"^[\[{]" v) (edn/read-string v) v)]))
     body]
    [{} text]))

(defn- parse-hints
  "hints.md: tools markdown, then `## Steps` with a numbered list, then an optional note."
  [text]
  (let [[tools steps] (str/split text #"(?m)^## Steps\s*$" 2)
        lines (str/split-lines (str/trim (or steps "")))
        items (loop [ls lines cur nil out [] note []]
                (if-let [l (first ls)]
                  (cond
                    (re-find #"^\d+\.\s" l) (recur (rest ls) (str/replace l #"^\d+\.\s+" "") (cond-> out cur (conj cur)) note)
                    (and cur (str/blank? l)) (recur (rest ls) nil (conj out cur) note)
                    cur (recur (rest ls) (str cur " " (str/trim l)) out note)
                    :else (recur (rest ls) nil out (conj note l)))
                  {:steps (cond-> out cur (conj cur))
                   :note (str/trim (str/join "\n" note))}))]
    {:tools (str/trim tools) :steps (:steps items) :note (:note items)}))

(defn- load-exercise [lesson-key dir setup]
  (let [slug (.getName dir)
        ex (read-clj-file (io/file dir "exercise.edn"))
        hints (parse-hints (slurp (io/file dir "hints.md")))]
    {:key (str lesson-key "/" slug)
     :slug slug
     :title (:title ex)
     :exercise-id (:id ex)
     ;; optional: teaching text shown before the task (when a lesson has many tasks, each can
     ;; carry its own explanation)
     :explanation (let [f (io/file dir "explanation.md")]
                    (when (.exists f) (str/trim (slurp f))))
     :prompt (str/trim (slurp (io/file dir "prompt.md")))
     :tools (:tools hints)
     :hints (:steps hints)
     :hints-note (:note hints)
     :starter (slurp (io/file dir "starter.clj"))
     :solution (slurp (io/file dir "solution.clj"))
     :checks (:checks ex)
     :timeout-ms (or (:timeout-ms ex) 3000)
     :setup (or (:setup ex) setup)}))

(defn- load-lesson [track-id track-dir setup slug]
  (let [dir (io/file track-dir slug)
        [meta body] (parse-front-matter (slurp (io/file dir "lesson.md")))
        key (str track-id "/" slug)
        ;; a reading-only lesson (kind: reading) has no exercises directory
        ex-root (io/file dir "exercises")
        ex-dirs (when (.isDirectory ex-root)
                  (sort-by #(.getName %) (filter #(.isDirectory %) (.listFiles ex-root))))]
    {:key key
     :track track-id
     :slug slug
     :title (:title meta)
     :source (:source meta)
     :kind (:kind meta)
     :requires (:requires meta)
     :book (:book meta)
     :theory (str/trim body)
     :exercises (mapv #(load-exercise key % setup) ex-dirs)}))

(defn- load-track [t]
  (let [dir (io/file course-dir t)
        track (read-clj-file (io/file dir "track.edn"))
        ;; a track is a list of parts (each with a title); a plain :lessons list is one untitled part
        parts-spec (or (:parts track) [{:lessons (:lessons track)}])
        parts (mapv (fn [part]
                      {:title (:title part)
                       :lessons (mapv #(load-lesson t dir (:setup track) %) (:lessons part))})
                    parts-spec)]
    (assoc (select-keys track [:id :title :summary])
           :slug t
           :parts parts
           :lessons (vec (mapcat :lessons parts)))))

(defn load-course []
  (let [{:keys [tracks]} (read-clj-file (io/file course-dir "course.edn"))]
    (mapv load-track tracks)))

(defn problems
  "Structural problems in a loaded course, as a list of strings (empty when fine)."
  [course]
  (for [track course
        l (:lessons track)
        :let [k (:key l)]
        p (concat
           [(when (str/blank? (:title l)) (str k ": no title"))
            (when-not (#{"book" "original"} (:source l)) (str k ": source must be book or original"))
            (when (and (empty? (:exercises l)) (not= "reading" (:kind l)))
              (str k ": no exercises (a lesson without any must say `kind: reading`)"))]
           (for [e (:exercises l)
                 :let [ek (:key e)]
                 p [(when (str/blank? (:prompt e)) (str ek ": no prompt"))
                    (when (empty? (:checks e)) (str ek ": no checks"))
                    (when (empty? (:hints e)) (str ek ": no hint steps"))
                    (when-not (every? #(and (:name %) (contains? % :expect) (contains? % :actual)) (:checks e))
                      (str ek ": every check needs :name, :expect and :actual"))]]
             p))
        :when p]
    p))

(defn find-lesson [course track-slug lesson-slug]
  (->> course
       (filter #(= track-slug (:slug %)))
       (mapcat :lessons)
       (filter #(= lesson-slug (:slug %)))
       first))

(defn find-exercise [lesson ex-slug]
  (first (filter #(= ex-slug (:slug %)) (:exercises lesson))))
