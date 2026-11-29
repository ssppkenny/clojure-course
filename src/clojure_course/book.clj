(ns clojure-course.book
  "Authoring tool, not part of the server: extracts a book PDF into one cleaned text
  file per chapter under book/ (git-ignored). Needs `pdftotext` (poppler).

    lein run -m clojure-course.book /path/to/book.pdf [out-dir]

  The splitter relies on the chapter opening pages of *Getting Clojure*, which have a
  line `CHAPTER n` followed by the title."
  (:require [clojure.java.io :as io]
            [clojure.java.shell :as sh]
            [clojure.pprint :as pp]
            [clojure.string :as str]))

(defn- pdf->pages [pdf]
  (let [{:keys [exit out err]} (sh/sh "pdftotext" "-layout" pdf "-")]
    (when-not (zero? exit) (throw (ex-info "pdftotext failed" {:err err})))
    (str/split out #"\f")))

(defn- furniture?
  "Running headers (`Chapter 3. Title • 28`, `Section • 29`), footers and footnote urls."
  [line]
  (or (re-find #"report erratum" line)
      (re-matches #"\s*.*\S\s•\s\d+\s*" line)
      (re-matches #"\s*\d+\.\s+https?://\S+\s*" line)))

(defn- clean-page [page]
  (->> (str/split-lines page)
       (remove furniture?)
       (map str/trimr)
       (str/join "\n")))

(defn- chapter-start
  "[n title] if this page opens a chapter."
  [page]
  (let [lines (remove str/blank? (map str/trim (str/split-lines page)))]
    (when-let [[_ n] (some->> (first lines) (re-matches #"CHAPTER (\d+)"))]
      [(parse-long n) (second lines)])))

(defn- part-page? [page]
  (let [lines (remove str/blank? (map str/trim (str/split-lines page)))]
    (and (<= (count lines) 3) (some? (re-matches #"Part [IV]+" (or (first lines) ""))))))

(defn split-chapters
  "Returns [{:n :title :text :pdf-pages [from to]}] in book order."
  [pages]
  (let [starts (keep-indexed (fn [i p] (when-let [[n t] (chapter-start p)] [i n t])) pages)]
    (for [[[i n title] nxt] (map vector starts (concat (rest starts) [nil]))
          :let [end (if nxt (first nxt) (count pages))
                body (remove part-page? (subvec (vec pages) i end))]]
      {:n n
       :title title
       :pdf-pages [(inc i) end]
       :text (-> (str/join "\n" (map clean-page body))
                 (str/replace #"\n{3,}" "\n\n")
                 str/trim
                 (str "\n"))})))

(defn -main [& [pdf out-dir]]
  (when-not pdf
    (println "usage: lein run -m clojure-course.book /path/to/book.pdf [out-dir]")
    (System/exit 1))
  (let [dir (io/file (or out-dir "book"))
        chapters (split-chapters (pdf->pages pdf))]
    (.mkdirs dir)
    (doseq [{:keys [n text]} chapters]
      (spit (io/file dir (format "ch%02d.txt" n)) text))
    (spit (io/file dir "INDEX.edn")
          (with-out-str
            (pp/pprint (mapv (fn [c] (-> c (dissoc :text) (assoc :file (format "ch%02d.txt" (:n c))))) chapters))))
    (println "wrote" (count chapters) "chapters to" (str dir))
    (shutdown-agents)))
