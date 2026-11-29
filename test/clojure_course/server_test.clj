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
