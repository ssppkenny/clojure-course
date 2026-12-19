(ns clojure-course.server-test
  "Fast tests of the HTTP layer (no worker JVM is started)."
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is testing]]
            [clojure-course.content :as content]
            [clojure-course.server :as server]))

(def app (server/handler (let [course (content/load-course)] (fn [] course))))

(defn get! [uri] (app {:request-method :get :uri uri}))

(deftest bundled-editor-files
  (testing "the editor files are served, with the right type"
    (let [r (get! "/vendor/codemirror/codemirror.js")]
      (is (= 200 (:status r)))
      (is (= "text/javascript" (get-in r [:headers "Content-Type"])))
      (is (str/includes? (:body r) "CodeMirror")))
    (is (= "text/css" (get-in (get! "/vendor/codemirror/codemirror.css") [:headers "Content-Type"]))))
  (testing "nothing outside vendor/ can be reached, and unknown files are 404"
    (is (= 404 (:status (get! "/vendor/../app.js"))))
    (is (= 404 (:status (get! "/vendor/codemirror/../../app.js"))))
    (is (= 404 (:status (get! "/vendor/codemirror/nothing.js"))))))

(deftest lesson-pages-load-the-editor
  (let [body (:body (get! "/lesson/clojure/01-hello-clojure"))]
    (is (str/includes? body "/vendor/codemirror/codemirror.js"))
    (is (str/includes? body "/vendor/codemirror/clojure.js"))
    (is (str/includes? body "/app.js"))
    (is (str/includes? body "id=\"01-average\"") "tasks have anchors")))

(deftest gym-pages
  (let [body (:body (get! "/gym"))]
    (is (str/includes? body "/gym/thing-first"))
    (is (str/includes? body "/gym/mixed")))
  (doseq [deck ["thing-first" "mixed"]]
    (let [body (:body (get! (str "/gym/" deck)))]
      (is (str/includes? body "/gym.js") deck)
      (is (= 10 (count (re-seq #"data-card=" body))) deck)))
  (is (= 404 (:status (get! "/gym/no-such-deck"))))
  (is (str/includes? (:body (get! "/")) "href=\"/gym\"")))

(deftest key-drill-pages
  (is (str/includes? (:body (get! "/gym")) "/gym/structural-editing"))
  (let [body (:body (get! "/gym/structural-editing"))]
    (is (str/includes? body "/paredit.js"))
    (is (str/includes? body "/keys.js"))
    (is (str/includes? body "data-before=") "cards carry their start and goal")
    (is (str/includes? body "Further reading"))
    (is (str/includes? body "id=\"vimkeys\"") "the Vim keys switch")
    (is (str/includes? body "class=\"ideavimrc\"") "the ~/.ideavimrc lines")
    (is (= 10 (count (re-seq #"data-card=" body)))))
  (testing "the scripts are served"
    (doseq [f ["/paredit.js" "/keys.js"]]
      (is (= 200 (:status (get! f))) f)
      (is (= "text/javascript" (get-in (get! f) [:headers "Content-Type"])))))
  (testing "a result is a hit or a miss and nothing else, and only for a card that exists"
    (let [post (fn [uri body] (app {:request-method :post :uri uri :body (java.io.ByteArrayInputStream. (.getBytes body))}))]
      (is (= 400 (:status (post "/api/gym/result/structural-editing/splice" "maybe"))))
      (is (= 404 (:status (post "/api/gym/result/structural-editing/no-such-card" "hit")))))))

(deftest scratchpad-page
  (let [body (:body (get! "/scratch"))]
    (is (str/includes? body "/scratch.js"))
    (is (str/includes? body "/parinfer-setup.js")))
  (is (str/includes? (:body (get! "/")) "href=\"/scratch\"")))
