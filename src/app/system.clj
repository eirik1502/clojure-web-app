(ns app.system
  (:require [integrant.core :as ig]
            [org.httpkit.server :as http]
            [app.config :as config]
            [app.http.routes]
            [app.db]))

(defmethod ig/init-key :http/server [_ {:keys [handler port]}]
  (let [stop-fn (http/run-server handler {:port port})]
    {:stop stop-fn}))

(defmethod ig/halt-key! :http/server [_ {:keys [stop]}]
  (when stop (stop)))

(defn system-config []
  (let [{:keys [http db] :as cfg} (config/load-config)]
    {:db/datasource db
     :http/handler {:context {:db (ig/ref :db/datasource)}}
     :http/server  {:handler (ig/ref :http/handler)
                    :port (:port http)}}))

(defn start []
  (let [sys (ig/init (system-config))]
    sys))

(defn stop [sys]
  (ig/halt! sys))
