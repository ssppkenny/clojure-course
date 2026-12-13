(defproject clojure-course "0.1.0-SNAPSHOT"
  :description "Local Clojure course server: lessons and exercises, checked on a real JVM"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.2"]
                 [org.clojure/core.async "1.8.741"]
                 [org.clojure/test.check "1.1.1"]
                 [org.clojure/data.json "2.5.2"]
                 [http-kit "2.8.0"]
                 [metosin/reitit-ring "0.7.2"]
                 [hiccup "2.0.0-RC4"]
                 [org.commonmark/commonmark "0.24.0"]
                 [org.commonmark/commonmark-ext-gfm-tables "0.24.0"]
                 ;; the "Working with data" lessons
                 [org.clojure/data.csv "1.1.0"]
                 [scicloj/tablecloth "8.024"]
                 [kixi/stats "0.5.9"]
                 ;; SQL: queries as data, run against SQLite held in memory
                 [com.github.seancorfield/honeysql "2.8.85"]
                 [com.github.seancorfield/next.jdbc "1.4.72"]
                 [org.xerial/sqlite-jdbc "3.55.0.0"]]
  :main ^:skip-aot clojure-course.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
