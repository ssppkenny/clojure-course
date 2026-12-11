(ns clojure-course.render
  (:require [clojure-course.progress :as progress]
            [hiccup2.core :as h]
            [hiccup.util :refer [raw-string]])
  (:import (org.commonmark.ext.gfm.tables TablesExtension)
           (org.commonmark.parser Parser)
           (org.commonmark.renderer.html HtmlRenderer)))

;; GitHub-style tables (| a | b |) are part of the lesson format
(def ^:private extensions [(TablesExtension/create)])

(def ^:private parser (.build (doto (Parser/builder) (.extensions extensions))))
;; no raw HTML from content: escape it, so a lesson can never inject markup
(def ^:private renderer (.build (doto (HtmlRenderer/builder) (.escapeHtml true) (.extensions extensions))))

(defn md [text]
  (raw-string (.render renderer (.parse parser text))))

(defn layout [title & body]
  (str (h/html {:mode :html}
               (h/raw "<!doctype html>")
               [:html {:lang "en"}
                [:head
                 [:meta {:charset "utf-8"}]
                 [:meta {:name "viewport" :content "width=device-width, initial-scale=1"}]
                 [:title title]
                 [:link {:rel "icon" :href "data:,"}] ; no icon: stops browsers asking for /favicon.ico
                 [:link {:rel "stylesheet" :href "/vendor/codemirror/codemirror.css"}]
                 [:link {:rel "stylesheet" :href "/style.css"}]]
                (into [:body] body)])))

(defn- lesson-progress [lesson]
  (let [exs (:exercises lesson)]
    [(count (filter #(progress/solved? (:key %)) exs)) (count exs)]))

(defn index-page [course]
  (layout "Clojure course"
          [:h1 "Clojure course"]
          (for [t course
                :let [starts (reductions + 1 (map (comp count :lessons) (:parts t)))]]
            [:section
             [:h2 (:title t)]
             [:p (:summary t)]
             (for [[part start] (map vector (:parts t) starts)]
               [:div.part
                (when (:title part) [:h3 (:title part)])
                ;; the numbering runs straight through all the parts of a track
                [:ol.lessons {:start start}
                 (for [l (:lessons part)
                       :let [[done total] (lesson-progress l)]]
                   [:li {:class (when (and (pos? total) (= done total)) "solved")}
                    [:a {:href (str "/lesson/" (:track l) "/" (:slug l))} (:title l)]
                    ;; a reading-only lesson has no tasks to count
                    (when (pos? total) [:span.count (str " " done "/" total)])])]])])))

(defn- exercise-section [lesson idx {:keys [key slug title explanation prompt tools starter hints hints-note]}]
  (let [pr (progress/get-progress key)
        base (str (:track lesson) "/" (:slug lesson) "/" slug)]
    ;; the id makes a task linkable: /lesson/<track>/<lesson>#<exercise-slug>
    [:section.exercise {:id slug :data-base base :data-hints (count hints)}
     [:h2 (or title (str "Exercise " (inc idx)))
      [:span.badge {:hidden (not (:solved? pr))} "solved"]]
     (when explanation
       [:div.explanation (md explanation)])
     (when explanation [:h3 "Your task"])
     [:div.prompt (md prompt)]
     [:details [:summary "Tools"] [:div (md tools)]]
     [:textarea.code {:spellcheck "false" :data-starter starter
                      :rows (+ 3 (count (re-seq #"\n" starter)))} starter]
     [:p.buttons
      [:button.run "Run (Shift+Enter)"] " " [:button.check "Check (Ctrl+Enter)"] " "
      [:button.reset "Reset"]]
     [:div.output]
     [:div.hints
      [:button.hint "Next hint"] " "
      [:span.hint-count (str (count hints) " hints")]
      [:ol.hint-list]
      (when (seq hints-note) [:div.hint-note {:hidden true} (md hints-note)])]
     [:p [:button.solution "Show solution"]]
     [:div.solution-box]]))

(defn lesson-page [course lesson]
  (let [{:keys [track slug title theory exercises]} lesson
        lessons (:lessons (first (filter #(= track (:slug %)) course)))
        idx (.indexOf ^java.util.List (mapv :slug lessons) slug)
        prev (when (pos? idx) (nth lessons (dec idx)))
        next (get lessons (inc idx))]
    (layout (str title " | Clojure course")
            [:p.nav [:a {:href "/"} "All lessons"]
             (when prev [:span " | " [:a {:href (str "/lesson/" track "/" (:slug prev))} "Previous"]])
             (when next [:span " | " [:a {:href (str "/lesson/" track "/" (:slug next))} "Next"]])]
            [:h1 title]
            [:div.theory (md theory)]
            (map-indexed (fn [i e] (exercise-section lesson i e)) exercises)
            ;; the editor (CodeMirror, bundled so that the course works offline), then our script
            (for [f ["codemirror.js" "clojure.js" "matchbrackets.js" "closebrackets.js" "runmode.js"]]
              [:script {:src (str "/vendor/codemirror/" f)}])
            [:script {:src "/app.js"}])))

(defn check-fragment [{:keys [status error out results pass?]}]
  (raw-string
   (str
    (h/html
     [:div {:class (if pass? "result pass" "result fail")}
      [:p [:b (cond pass? "PASS" (#{:timeout :crashed} status) "Stopped" :else "Not yet")]]
      (when (seq out) [:pre.out out])
      (when (and error (not= :ok status)) [:p.error error])
      [:ul
       (for [{:keys [name ok? expect got error]} results]
         [:li {:class (if ok? "ok" "bad")}
          (if ok? "✓ " "✗ ") name
          (when-not ok?
            (if error
              [:div.detail "error: " error]
              [:div.detail "expected " [:code expect] ", got " [:code got]]))])]]))))

(defn run-fragment [{:keys [status error out err value]}]
  (raw-string
   (h/html
    [:div.result
     (when (seq out) [:pre.out out])
     (when (seq err) [:pre.out err])
     (if (= status :ok)
       (when value [:pre.value "=> " value])
       [:p.error error])])))
