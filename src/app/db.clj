(ns app.db
  (:require [integrant.core :as ig]
            [next.jdbc :as jdbc])
  (:import [com.zaxxer.hikari HikariConfig HikariDataSource]))

(defmethod ig/init-key :db/datasource [_ {:keys [jdbc-url username password]}]
  (let [^HikariConfig cfg (doto (HikariConfig.)
                           (.setJdbcUrl jdbc-url)
                           (.setUsername (or username ""))
                           (.setPassword (or password ""))
                           (.setMaximumPoolSize 10)
                           (.setPoolName "app-pool"))
        ds (HikariDataSource. cfg)]
    {:datasource ds}))

(defmethod ig/halt-key! :db/datasource [_ {:keys [datasource]}]
  (when (instance? HikariDataSource datasource)
    (.close ^HikariDataSource datasource)))

(defn query-one [datasource sql-params]
  (jdbc/execute-one! datasource sql-params))

(defn query [datasource sql-params]
  (jdbc/execute! datasource sql-params))
