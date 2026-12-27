`filters` and `map-pixels` are defined. A **step** is a map `{:filter :threshold :params {:level 100}}`: the name of a filter, and its params map (`:params` may be missing). Write `apply-pipeline`. It takes a **vector of steps** and a **frame**, and returns the frame after **all** the steps, in order: the output of one step is the input of the next. For each step:

- find the filter function: `((get filters (:filter step)) (:params step))` gives a function of one pixel;
- apply it to every pixel of the frame with `map-pixels`.

A step whose filter is not in `filters` throws `(ex-info "unknown filter :sepia" {...})`: the message is `"unknown filter "` followed by the keyword. With no steps, the frame is returned as it is.

```clojure example
(apply-pipeline [{:filter :invert}] [[[0 0 0] [255 100 50]]])
; => [[[255 255 255] [0 155 205]]]

(apply-pipeline [{:filter :grayscale} {:filter :threshold :params {:level 100}}]
                [[[255 0 0] [255 255 0]]])
; => [[[0 0 0] [255 255 255]]]

(apply-pipeline [] [[[1 2 3]]])
; => [[[1 2 3]]]

(try (apply-pipeline [{:filter :sepia}] [[[1 2 3]]]) (catch Exception e (ex-message e)))
; => "unknown filter :sepia"
```
