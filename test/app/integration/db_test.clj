(ns app.integration.db-test
  (:require [clojure.test :refer :all]
            [app.db :as db]
            [app.config :as config]
            [integrant.core :as ig]
            [next.jdbc :as jdbc]))

(def test-config
  {:db/datasource {:jdbc-url "jdbc:postgresql://localhost:5432/app_test"
                   :username "postgres"
                   :password "postgres"}})

(defn db-available? []
  "Check if the test database is available"
  (try
    (let [system (ig/init test-config)]
      (ig/halt! system)
      true)
    (catch Exception _
      false)))

(defn setup-test-db! []
  (let [system (ig/init test-config)]
    (db/query (:datasource (:db/datasource system))
              ["CREATE TABLE IF NOT EXISTS example (id BIGSERIAL PRIMARY KEY, name TEXT NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now())"])
    system))

(defn teardown-test-db! [system]
  (db/query (:datasource (:db/datasource system))
            ["TRUNCATE TABLE example RESTART IDENTITY"])
  (ig/halt! system))

(deftest ^:integration test-db-operations
  (if (db-available?)
    (let [system (setup-test-db!)
          datasource (:datasource (:db/datasource system))]
      (try
        (testing "can insert and query data"
          (db/query-one datasource ["INSERT INTO example (name) VALUES (?) RETURNING *" "test-name"])
          (let [rows (db/query datasource ["SELECT * FROM example WHERE name = ?" "test-name"])]
            (is (= 1 (count rows)))
            (is (= "test-name" (:name (first rows))))))
        (finally
          (teardown-test-db! system))))
    (testing "PostgreSQL not available - skipping database tests"
      (is true "Database tests skipped - PostgreSQL not available"))))
