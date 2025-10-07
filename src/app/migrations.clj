(ns app.migrations
  (:require [migratus.core :as migratus]
            [app.config :as config]
            [clojure.tools.logging :as log]))

(defn- migratus-config []
  (let [{:keys [db]} (config/load-config)]
    {:store :database
     :migration-dir "migrations"
     :db db}))

(defn migrate [& _]
  (let [cfg (migratus-config)]
    (log/info "Running migrations...")
    (migratus/migrate cfg)
    (log/info "Migrations complete")))

(defn rollback [& _]
  (let [cfg (migratus-config)]
    (log/info "Rolling back last migration...")
    (migratus/rollback cfg)
    (log/info "Rollback complete")))
