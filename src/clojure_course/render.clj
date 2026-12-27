(ns clojure-course.render
  (:require [clojure-course.gym :as gym]
            [clojure-course.progress :as progress]
            [clojure.string :as str]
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
          [:p [:a {:href "/scratch"} "Scratchpad"] ": try expressions and function calls, one result each."]
          [:p [:a {:href "/gym"} "Gym"] ": short drills on single functions, so their argument order stays with you."]
          [:p [:a {:href "/gym/structural-editing"} "Structural editing"] ": drill the keys that move brackets in Cursive (slurp, barf, splice, raise)."]
          (for [t course
                :let [starts (reductions + 1 (map (comp count :lessons) (:parts t)))]]
            [:section
             [:h2 (:title t)]
             [:p (:summary t)]
             (for [[part start] (map vector (:parts t) starts)]
               [:div.part
                (when (:title part) [:h3 (:title part)])
                ;; the numbering runs straight through all the parts of a track
                [:ol.lessons
                 (map-indexed
                  (fn [i l]
                    (let [[done total] (lesson-progress l)]
                      [:li {:class (when (and (pos? total) (= done total)) "solved")}
                       [:a.tile {:href (str "/lesson/" (:track l) "/" (:slug l))}
                        [:span.num (+ start i)]
                        [:span.name (:title l)]
                        ;; a reading-only lesson has no tasks to count
                        (when (pos? total) [:span.count (str done "/" total " solved")])]]))
                  (:lessons part))]])])))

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
      [:button.steps {:title "Show the value after each step of a -> or ->> pipeline"} "Steps"] " "
      [:button.reset "Reset"]]
     [:div.output]
     [:div.hints
      [:button.hint "Next hint"] " "
      [:span.hint-count (str (count hints) " hints")]
      [:ol.hint-list]
      (when (seq hints-note) [:div.hint-note {:hidden true} (md hints-note)])]
     [:p [:button.solution "Show solution"]]
     [:div.solution-box]]))

(def ^:private editor-scripts
  (concat (for [f ["codemirror.js" "clojure.js" "matchbrackets.js" "closebrackets.js" "runmode.js"]]
            (str "/vendor/codemirror/" f))
          ["/vendor/parinfer/parinfer.js" "/vendor/parinfer/parinfer-codemirror.js" "/parinfer-setup.js"]))

(def ^:private structure-scripts ["/paredit.js" "/structure.js"])

(def ^:private structure-switch
  [:label.parinfer {:title "Colour the brackets by depth, shade the form around the cursor, and list its parts under the editor."}
   [:input {:type "checkbox" :id "structure"}] " Structure"])

(def ^:private parinfer-switch
  [:label.parinfer {:title "Indent, and the closing brackets follow. Tab and Shift+Tab move code in and out."}
   [:input {:type "checkbox" :id "parinfer"}] " Parinfer"])

(defn lesson-page [course lesson]
  (let [{:keys [track slug title theory exercises]} lesson
        lessons (:lessons (first (filter #(= track (:slug %)) course)))
        idx (.indexOf ^java.util.List (mapv :slug lessons) slug)
        prev (when (pos? idx) (nth lessons (dec idx)))
        next (get lessons (inc idx))]
    (layout (str title " | Clojure course")
            [:p.nav [:a {:href "/"} "All lessons"]
             (when prev [:span " | " [:a {:href (str "/lesson/" track "/" (:slug prev))} "Previous"]])
             (when next [:span " | " [:a {:href (str "/lesson/" track "/" (:slug next))} "Next"]])
             [:span " | " [:a {:href "/scratch" :target "_blank"} "Scratchpad"]]
             [:span " | " (when (seq exercises) [:span parinfer-switch " "]) structure-switch]]
            [:h1 title]
            [:div.theory (md theory)]
            (map-indexed (fn [i e] (exercise-section lesson i e)) exercises)
            ;; the editor (CodeMirror, bundled so that the course works offline), then our script
            (for [f (concat editor-scripts structure-scripts)]
              [:script {:src f}])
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

(defn- pipeline-table [{:keys [kind call steps]}]
  [:div
   [:p.count kind " pipeline" (when call (list ", values from the call " [:code call]))]
   (when (every? #(not (or (:value %) (:error %))) steps)
     [:p "Nothing called it. Add a call under your code, then press Steps again."])
   [:table.steps
    [:tbody
     (for [{:keys [label value error]} steps]
       [:tr
        [:td [:code label]]
        [:td (cond
               error [:span.error error]
               value [:code value]
               :else [:span.count "not reached"])]])]]])

(defn steps-fragment [{:keys [status error out pipelines]}]
  (raw-string
   (h/html
    [:div.result
     (when (seq out) [:pre.out out])
     (map pipeline-table pipelines)
     (when (and error (not= :ok status)) [:p.error error])
     (when (and (= :ok status) (empty? pipelines))
       [:p "Steps follows " [:code "->"] " and " [:code "->>"] " pipelines, and this code has none."])])))

(defn run-fragment [{:keys [status error out err value]}]
  (raw-string
   (h/html
    [:div.result
     (when (seq out) [:pre.out out])
     (when (seq err) [:pre.out err])
     (if (= status :ok)
       (when value [:pre.value "=> " value])
       [:p.error error])])))

;; --- the Gym ----------------------------------------------------------------

(defn- deck-counts [deck now]
  (frequencies (map #(gym/status (progress/get-progress (:key %)) now) (:cards deck))))

(defn gym-page [decks now]
  (let [rows (for [d decks] [d (deck-counts d now)])
        ;; the mixed round has the code cards only
        total (fn [k] (reduce + (for [[d n] rows :when (not (gym/keys-deck? d))] (get n k 0))))]
    (layout "Gym | Clojure course"
            [:p.nav [:a {:href "/"} "All lessons"]]
            [:h1 "Gym"]
            [:p "One card, one function, one call, typed from memory. A right answer comes back after "
             "1, 3, 7, 21 and then 60 days; a miss starts over. The structural editing deck is different: "
             "you press the keys of the Cursive editor."]
            [:p [:a {:href "/gym/mixed"} "Mixed round"]
             [:span.count (str " " (total :due) " due, " (total :new) " new")]]
            [:table.decks
             [:thead [:tr [:th "Deck"] [:th "Cards"] [:th "New"] [:th "Due"] [:th "Resting"]]]
             [:tbody
              (for [[d n] rows]
                [:tr [:td [:a {:href (str "/gym/" (:id d))} (:title d)]]
                 [:td (count (:cards d))]
                 [:td (:new n 0)]
                 [:td (:due n 0)]
                 [:td (:later n 0)]])]])))

(defn- card-section [card]
  [:section.card {:hidden true :data-card (str (:deck card) "/" (:id card))}
   [:p.count (:deck-title card)]
   [:div.task (md (:task card))]
   [:p "Use " [:code (str (:fn card))] "."]
   (when (seq (:given card))
     [:pre [:code.language-clojure (:given card)]])
   [:textarea.code {:spellcheck "false" :rows 2}]
   [:p.buttons
    [:button.check "Check (Enter)"] " "
    [:button.peek {:data-what "sig"} "Show signature"] " "
    [:button.peek {:data-what "answer"} "Show answer"] " "
    [:button.next {:hidden true} "Next"]]
   [:div.peeked]
   [:div.output]])

(defn drill-page
  "One round: all cards are in the page, gym.js shows them one at a time."
  [title rule cards practice?]
  (layout (str title " | Gym")
          [:p.nav [:a {:href "/gym"} "Gym"] " | " [:a {:href "/"} "All lessons"] " | " parinfer-switch]
          [:h1 title]
          (when rule [:div.rule (md rule)])
          (when practice?
            [:p.count "Nothing is due here. This is extra practice and doesn't move cards along."])
          [:p.count.position]
          (map card-section cards)
          [:section.done {:hidden true}
           [:h2 "Round finished"]
           [:p.score]
           [:p [:a {:href ""} "Another round"] " | " [:a {:href "/gym"} "Back to the Gym"]]]
          (for [f editor-scripts]
            [:script {:src f}])
          [:script {:src "/gym.js"}]))

(defn- keys-card-section [card]
  [:section.card.keys {:hidden true
                       :data-card (str (:deck card) "/" (:id card))
                       :data-before (:before card)
                       :data-after (:after card)
                       :data-commands (str/join "," (:commands card))}
   [:p.count (:deck-title card)]
   [:div.task (md (:task card))]
   [:p.count "Goal"]
   [:pre [:code.language-clojure (:after card)]]
   [:div.stage]
   [:p.buttons
    [:button.again "Start again"] " "
    [:button.peek "Show keys"] " "
    [:button.next {:hidden true} "Next (Enter)"]]
   [:div.peeked]
   [:div.output]])

(defn keys-page
  "One round of a key drill: all cards are in the page, keys.js plays them one at a time."
  [title rule cards practice?]
  (layout (str title " | Gym")
          [:p.nav [:a {:href "/gym"} "Gym"] " | " [:a {:href "/"} "All lessons"] " | "
           [:label {:title "Use the Vim keys where there are some, otherwise the Cursive shortcuts."}
            [:input {:type "checkbox" :id "vimkeys"}] " Vim keys"]]
          [:h1 title]
          (when rule [:div.rule (md rule)])
          (when practice?
            [:p.count "Nothing is due here. This is extra practice and doesn't move cards along."])
          [:p.count.position]
          (map keys-card-section cards)
          [:section.reading
           [:h3 "Vim keys in IntelliJ"]
           [:p "With " [:b "Vim keys"] " on, a card wants the keys of "
            [:a {:href "https://github.com/tpope/vim-sexp-mappings-for-regular-people"} "vim-sexp-mappings-for-regular-people"]
            " where it has some. Vim has none for split, join, kill and moving over forms, so those keep the Cursive shortcut. "
            "IdeaVim can't load Vim plugins, but it can map these keys to Cursive's actions. Add this to "
            [:code "~/.ideavimrc"] " (" [:code "<Leader>"] " is " [:code "\\"] " unless you set " [:code "mapleader"] "). "
            "Not yet tried in the IDE: if a line is rejected, " [:code ":actionlist paredit"] " shows the names."]
           [:pre.ideavimrc]
           [:h3 "Further reading"]
           [:ul
            [:li [:a {:href "https://clojure.org/guides/structural_editing"} "Structural editing"]
             " on clojure.org: start with kill, slurp forward, barf forward, splice and raise."]
            [:li [:a {:href "https://cursive-ide.com/userguide/paredit.html"} "Cursive's page on structural editing"]
             "."]
            [:li [:a {:href "https://calva-docs.netlify.app/paredit"} "Paredit, a visual guide"]
             ": an animation for each command (its keys are for VS Code, the commands are the same)."]
            [:li [:a {:href "https://github.com/guns/vim-sexp"} "vim-sexp"] " and "
             [:a {:href "https://thoughtbot.com/blog/writing-clojure-in-vim"} "Writing Clojure in Vim"]
             ": the same commands in Vim, as keys such as " [:code ">)"] " (slurp right). They don't run in IdeaVim."]
            [:li [:a {:href "https://susam.net/paredit-slurp-and-barf-mnemonics.html"} "Slurp and barf mnemonics"]
             " (for Emacs)."]]]
          [:section.done {:hidden true}
           [:h2 "Round finished"]
           [:p.score]
           [:h3 "All the keys"]
           [:div.cheatsheet]
           [:p [:a {:href ""} "Another round"] " | " [:a {:href "/gym"} "Back to the Gym"]]]
          (for [f (take 5 editor-scripts)]
            [:script {:src f}])
          [:script {:src "/paredit.js"}]
          [:script {:src "/keys.js"}]))

(defn gym-check-fragment [{:keys [verdict error got want]} sig]
  (raw-string
   (h/html
    [:div {:data-verdict (name verdict)
           :class (case verdict :pass "result pass" :fail "result fail" "result")}
     [:p [:b (case verdict :pass "Right" :fail "Not yet" "Not counted")]
      (when (= verdict :pass) [:span " " [:code got]])]
     (when error
       ;; Java's "... are in unnamed module of loader 'app'" tail only hides the message
       [:p.error (str/replace error #" \([^()]* unnamed module [^()]*(\([^()]*\)[^()]*)*\)" "")])
     (when (= verdict :fail)
       [:div
        (when (and got (not error)) [:p "expected " [:code want] ", got " [:code got]])
        [:p "Signature: " [:code sig]]])])))

(defn gym-peek-fragment [label code]
  (raw-string
   (h/html [:div label [:pre [:code.language-clojure code]]])))

;; --- the Scratchpad ---------------------------------------------------------

(def ^:private scratch-example
  ";; Press Shift+Enter: every expression shows its result.
;; (doc update) shows a function's arguments.

(def scores {\"ann\" 3 \"bo\" 5})

(update scores \"ann\" inc)

(->> (vals scores)
     (map inc)
     (reduce +))")

(defn scratch-page []
  (layout "Scratchpad | Clojure course"
          [:p.nav [:a {:href "/"} "All lessons"] " | " [:a {:href "/gym"} "Gym"] " | " parinfer-switch " " structure-switch]
          [:h1 "Scratchpad"]
          [:p "Try things out. Each run starts fresh, so keep a " [:code "def"] " in the pad for as long as you need it. "
           [:code "str/"] " and " [:code "set/"] " are ready to use."]
          [:section.scratch
           [:textarea.code {:spellcheck "false" :data-example scratch-example :rows 14}]
           [:p.buttons
            [:button.run "Run (Shift+Enter)"] " "
            [:button.steps {:title "Show the value after each step of a -> or ->> pipeline"} "Steps"] " "
            [:button.clear "Clear"]]
           [:div.output]]
          (for [f (concat editor-scripts structure-scripts)]
            [:script {:src f}])
          [:script {:src "/scratch.js"}]))

(defn scratch-fragment [{:keys [status error forms skipped]}]
  (raw-string
   (h/html
    [:div
     (for [{:keys [source out value] form-error :error} forms]
       [:div {:class (if form-error "result fail" "result")}
        (when (seq source) [:pre [:code.language-clojure source]])
        (when (seq out) [:pre.out out])
        (if form-error [:p.error form-error] [:pre.value "=> " value])])
     (when (pos? (or skipped 0))
       [:p.count (str skipped " more not run, because of the error above.")])
     (when (and error (not= :ok status)) [:p.error error])
     (when (and (= :ok status) (empty? forms)) [:p.count "Nothing to run yet."])])))
