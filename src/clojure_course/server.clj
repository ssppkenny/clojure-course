(ns clojure-course.server
  (:require [clojure-course.content :as content]
            [clojure-course.eval :as ev]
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

(defn handler [course-fn]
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
      [["/" {:get (fn [_] (html (render/index-page (course-fn))))}]
       ["/style.css" {:get (static "style.css" "text/css")}]
       ["/app.js" {:get (static "app.js" "text/javascript")}]
       ["/vendor/*path" {:get vendor}]
       ["/lesson/:track/:lesson"
        {:get (with-lesson (fn [l _] (html (render/lesson-page (course-fn) l))))}]
       ["/api/run/:track/:lesson/:ex"
        {:post (with-ex
                 (fn [e req]
                   (html (render/run-fragment
                          (ev/run-code! (:key e) (:setup e) (slurp (:body req)) (:timeout-ms e))))))}]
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
      {:conflicts nil})
     (ring/create-default-handler))))

(defn start!
  "Starts the server. Binds to 127.0.0.1 only: learner code runs unsandboxed (see DESIGN.md 5.3).
  With reload? the course is re-read from disk on every request."
  [{:keys [port reload?] :or {port 8080}}]
  (let [course (atom (content/load-course))
        problems (content/problems @course)]
    (when (seq problems)
      (throw (ex-info "Course content has problems" {:problems problems})))
    (http/run-server (handler (if reload? content/load-course (fn [] @course)))
                     {:ip "127.0.0.1" :port port})))
