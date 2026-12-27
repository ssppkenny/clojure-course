(defn update-settings [settings [kind & args]]
  (case kind
    :preset (if-let [steps (presets (first args))] (assoc settings :steps steps) settings)
    :param (let [[idx k v] args] (assoc-in settings [:steps idx :params k] v))
    :renderer (assoc settings :renderer (first args))
    settings))
