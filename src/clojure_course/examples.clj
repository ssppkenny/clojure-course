(ns clojure-course.examples
  "The worked examples in an exercise prompt: a fenced block that starts with ```clojure example holds
  entries separated by blank lines, each an expression followed by its value:

      (view {:temp 18})
      ; => [:div ...]

  A value may go on over several lines that start with `;`. The examples are tested against the solution,
  so a prompt can never show a result that the real code does not give."
  (:require [clojure.string :as str]))

(defn- strip-comment [line] (str/replace line #"^;\s?" ""))

(defn- entry->example [lines]
  (let [arrow-at (first (keep-indexed (fn [i l] (when (re-find #"^;\s*=>" l) i)) lines))]
    (if arrow-at
      (let [[before after] (split-at arrow-at lines)
            first-line (str/replace (first after) #"^;\s*=>\s?" "")]
        {:expr (str/join "\n" (remove #(str/starts-with? % ";") before))
         :value (str/trim (str/join "\n" (cons first-line (map strip-comment (rest after)))))})
      (when-let [[_ code value] (re-find #"^(.*\S)\s+;\s*=>\s*(.*)$" (last lines))]
        {:expr (str/join "\n" (concat (butlast lines) [code]))
         :value (str/trim value)}))))

(defn examples
  "The examples in a prompt: [{:expr \"..\" :value \"..\"}]. A value of ? is one that is not filled in yet."
  [prompt]
  (for [[_ body] (re-seq #"(?s)```clojure example\n(.*?)```" prompt)
        entry (->> (str/split-lines body)
                   (partition-by str/blank?)
                   (remove #(str/blank? (first %))))
        :let [ex (entry->example entry)]
        :when ex]
    ex))

(defn ->checks
  "Checks (as in exercise.edn) that say: the expression gives the value shown."
  [exs]
  (map-indexed
   (fn [i {:keys [expr value]}]
     {:name (str "example " (inc i) ": " (-> expr str/split-lines first (subs 0 (min 60 (count (first (str/split-lines expr)))))))
      :expect (list 'quote (read-string value))
      :actual (read-string (str "(do " expr ")"))})
   exs))
