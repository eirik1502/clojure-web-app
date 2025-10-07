(ns app.main
  (:gen-class)
  (:require [app.system :as system]
            [clojure.tools.logging :as log]))

(defonce ^:private running (atom nil))

(defn -main [& _]
  (let [sys (system/start)]
    (reset! running sys)
    (log/info "Server started")
    (.addShutdownHook (Runtime/getRuntime)
                      (Thread. (fn []
                                 (when-let [s @running]
                                   (log/info "Shutting down...")
                                   (system/stop s)
                                   (reset! running nil)
                                   (log/info "Shutdown complete")))))
    @(promise)))
