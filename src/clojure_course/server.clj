(ns clojure-course.server
  (:require [clojure-course.content :as content]
            [clojure-course.eval :as ev]
            [clojure-course.gym :as gym]
            [clojure-course.progress :as progress]
            [clojure-course.render :as render]
            [clojure.java.io :as io]
            [clojure.string :as str]
            [org.httpkit.server :as http]
            [reitit.ring :as ring]))

(defn- html [body] {:status 200 :headers {"Content-Type" "text/html; charset=utf-8"} :body (str body)})
(defn- text [body] {:status 200 :headers {"Content-Type" "text/plain; charset=utf-8"} :body body})
(defn- not-found [] {:status 404 :headers {"Content-Type" "text/plain"} :body "Not found"})

(defn- static [path content-type]
  (fn [_]
    (if-let [r (io/resource (str "public/" path))]
      {:status 200 :headers {"Content-Type" content-type} :body (slurp r)}
      (not-found))))

(defn- content-type-of [path]
  (cond
    (str/ends-with? path ".css") "text/css"
    (str/ends-with? path ".js") "text/javascript"
    :else "text/plain"))

(defn- vendor
  "Serves the bundled third-party files (CodeMirror) from resources/public/vendor, and nothing else."
  [req]
  (let [path (get-in req [:path-params :path])]
    (if (and path (re-matches #"[\w./-]+" path) (not (str/includes? path "..")))
      ((static (str "vendor/" path) (content-type-of path)) req)
      (not-found))))

(def ^:private round-size 10)

(defn- round
  "The page for one round of a deck, or of all decks mixed."
  [decks deck-id]
  (let [now (System/currentTimeMillis)
        deck (first (filter #(= deck-id (:id %)) decks))
        mixed? (= deck-id "mixed")]
    (if-not (or deck mixed?)
      (not-found)
      (let [cards (if mixed? (shuffle (mapcat :cards (remove gym/keys-deck? decks))) (:cards deck))
            progress (into {} (for [c cards] [(:key c) (progress/get-progress (:key c))]))
            chosen (cond-> (gym/session cards progress now round-size) mixed? shuffle)
            practice? (every? #(= :later (gym/status (progress (:key %)) now)) chosen)]
        (html (if (and deck (gym/keys-deck? deck))
                (render/keys-page (:title deck) (:rule deck) chosen practice?)
                (render/drill-page (if mixed? "Mixed round" (:title deck)) (:rule deck) chosen practice?)))))))

(defn- record! [card result]
  (let [now (System/currentTimeMillis)]
    (progress/update! (:key card) gym/reschedule now result)))

(defn- gym-routes [gym-fn]
  (let [with-card (fn [f]
                    (fn [req]
                      (let [{:keys [deck card]} (:path-params req)
                            found (->> (gym-fn)
                                       (filter #(= deck (:id %)))
                                       (mapcat :cards)
                                       (filter #(= card (:id %)))
                                       first)]
                        (if found (f found req) (not-found)))))]
    [["/gym" {:get (fn [_] (html (render/gym-page (gym-fn) (System/currentTimeMillis))))}]
     ["/gym/:deck" {:get (fn [req] (round (gym-fn) (get-in req [:path-params :deck])))}]
     ["/gym.js" {:get (static "gym.js" "text/javascript")}]
     ["/keys.js" {:get (static "keys.js" "text/javascript")}]
     ["/paredit.js" {:get (static "paredit.js" "text/javascript")}]
     ;; the key drills are judged in the browser; this only keeps the schedule
     ["/api/gym/result/:deck/:card"
      {:post (with-card
               (fn [card req]
                 (case (str/trim (slurp (:body req)))
                   "hit" (do (record! card :hit) (text "ok"))
                   "miss" (do (record! card :miss) (text "ok"))
                   {:status 400 :headers {"Content-Type" "text/plain"} :body "hit or miss"})))}]
     ["/api/gym/check/:deck/:card"
      {:post (with-card
               (fn [card req]
                 (let [r (gym/judge card (slurp (:body req)))
                       retry? (= "retry=1" (:query-string req))]
                   (case (:verdict r)
                     :fail (record! card :miss)
                     :pass (when-not retry? (record! card :hit))
                     nil)
                   (html (render/gym-check-fragment r (:sig card))))))}]
     ["/api/gym/peek/:deck/:card/:what"
      {:post (with-card
               (fn [card req]
                 (record! card :miss)
                 (html (case (get-in req [:path-params :what])
                         "sig" (render/gym-peek-fragment "Signature" (:sig card))
                         (render/gym-peek-fragment "One answer" (:answer card))))))}]]))

(defn handler
  ([course-fn] (handler course-fn gym/load-decks))
  ([course-fn gym-fn]
   (let [lesson-of (fn [req]
                    (let [{:keys [track lesson]} (:path-params req)]
                      (content/find-lesson (course-fn) track lesson)))
        exercise-of (fn [req]
                      (some-> (lesson-of req)
                              (content/find-exercise (get-in req [:path-params :ex]))))
        with-lesson (fn [f] (fn [req] (if-let [l (lesson-of req)] (f l req) (not-found))))
        with-ex (fn [f] (fn [req] (if-let [e (exercise-of req)] (f e req) (not-found))))]
    (ring/ring-handler
     (ring/router
      (into
       [["/" {:get (fn [_] (html (render/index-page (course-fn))))}]
       ["/style.css" {:get (static "style.css" "text/css")}]
       ["/app.js" {:get (static "app.js" "text/javascript")}]
       ["/scratch" {:get (fn [_] (html (render/scratch-page)))}]
       ["/scratch.js" {:get (static "scratch.js" "text/javascript")}]
       ["/api/scratch/run" {:post (fn [req] (html (render/scratch-fragment (ev/scratch! (slurp (:body req)) 5000))))}]
       ["/api/scratch/steps" {:post (fn [req] (html (render/steps-fragment (ev/scratch-steps! (slurp (:body req)) 5000))))}]
       ["/parinfer-setup.js" {:get (static "parinfer-setup.js" "text/javascript")}]
       ["/structure.js" {:get (static "structure.js" "text/javascript")}]
       ["/vendor/*path" {:get vendor}]
       ["/lesson/:track/:lesson"
        {:get (with-lesson (fn [l _] (html (render/lesson-page (course-fn) l))))}]
       ["/api/run/:track/:lesson/:ex"
        {:post (with-ex
                 (fn [e req]
                   (html (render/run-fragment
                          (ev/run-code! (:key e) (:setup e) (slurp (:body req)) (:timeout-ms e))))))}]
       ["/api/steps/:track/:lesson/:ex"
        {:post (with-ex
                 (fn [e req]
                   (html (render/steps-fragment
                          (ev/steps! (:key e) (:setup e) (slurp (:body req))
                                     (map :actual (:checks e)) (:timeout-ms e))))))}]
       ["/api/check/:track/:lesson/:ex"
        {:post (with-ex
                 (fn [e req]
                   (let [r (ev/check-code! (:key e) (:setup e) (slurp (:body req)) (:checks e) (:timeout-ms e))]
                     (progress/update! (:key e) (fn [p] (cond-> (update p :attempts (fnil inc 0))
                                                          (:pass? r) (assoc :solved? true))))
                     (html (render/check-fragment r)))))}]
       ["/api/hint/:track/:lesson/:ex/:n"
        {:get (with-ex
                (fn [e req]
                  (let [n (parse-long (get-in req [:path-params :n]))
                        hints (:hints e)]
                    (if (< -1 n (count hints))
                      (do (progress/update! (:key e) update :hints-used (fnil max 0) (inc n))
                          (html (render/md (nth hints n))))
                      (not-found)))))}]
       ["/api/solution/:track/:lesson/:ex"
        {:get (with-ex
                (fn [e _]
                  (progress/update! (:key e) assoc :solution-viewed? true)
                  (text (:solution e))))}]]
       (gym-routes gym-fn))
      {:conflicts nil})
     (ring/create-default-handler)))))

(defn start!
  "Starts the server. Binds to 127.0.0.1 only: learner code runs unsandboxed (see DESIGN.md 5.3).
  With reload? the course is re-read from disk on every request."
  [{:keys [port reload?] :or {port 8080}}]
  (let [course (atom (content/load-course))
        decks (gym/load-decks)
        problems (content/problems @course)]
    (when (seq problems)
      (throw (ex-info "Course content has problems" {:problems problems})))
    ;; start the worker JVM now, so that the first answer is not slow
    (future (ev/run-code! "warm-up" "" "nil" 60000))
    (http/run-server (handler (if reload? content/load-course (fn [] @course))
                              (if reload? gym/load-decks (fn [] decks)))
                     {:ip "127.0.0.1" :port port})))
