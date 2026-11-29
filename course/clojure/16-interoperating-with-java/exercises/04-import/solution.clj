(import java.io.File)

(defn file-name [path]
  (.getName (File. path)))
