(ns user
  (:require [integrant.repl :as igr]
            [integrant.repl.state :as state]
            [app.system :as system]))

(igr/set-prep! (fn [] (system/system-config)))

(defn start [] (igr/go))
(defn stop [] (igr/halt))
(defn reset [] (igr/reset))
