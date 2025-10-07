(ns app.http.handlers
  (:require [app.db :as db]
            [honey.sql.helpers :as h]
            [honey.sql :as sql]))

(defn ok [body]
  {:status 200 :headers {"content-type" "application/json"}
   :body body})

(defn ping [_]
  (ok {:ok true :service "clojure-web-app"}))

(defn get-time [_]
  (ok {:time (str (java.time.Instant/now))}))

(defn list-examples [{:keys [db]}]
  (let [sql (-> (h/select :*)
                (h/from :example)
                (h/order-by [:id :asc])
                (sql/format))
        rows (db/query (:datasource db) sql)]
    (ok {:rows rows})))

(defn create-example [{:keys [db]} request]
  (let [name (some-> request :params :name str)
        sql (-> (h/insert-into :example)
                (h/columns :name)
                (h/values [[name]])
                (h/returning :*)
                (sql/format))
        row (db/query-one (:datasource db) sql)]
    (ok {:row row}))
)
