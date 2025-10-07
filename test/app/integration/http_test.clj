(ns app.test.http
  (:require [clojure.test :refer :all]
            [ring.mock.request :as mock]
            [app.http.handlers :as handlers]
            [app.http.routes :as routes]
            [app.db :as db]
            [integrant.core :as ig]))

(def test-system
  {:db/datasource {:datasource (atom {:test true})}})

(defn mock-db-query [datasource sql-params]
  (cond
    (re-find #"SELECT" (str sql-params)) [{:id 1 :name "test" :created_at "2025-01-01T00:00:00Z"}]
    (re-find #"INSERT" (str sql-params)) {:id 1 :name "test" :created_at "2025-01-01T00:00:00Z"}
    :else []))

(defn setup-test-handlers! []
  (with-redefs [db/query mock-db-query
                db/query-one mock-db-query]
    (let [system (ig/init test-system)
          handler (routes/routes {:db (:db/datasource system)})]
      {:handler handler :system system})))

(defn teardown-test-handlers! [{:keys [system]}]
  (ig/halt! system))

(deftest test-ping-handler
  (let [{:keys [handler]} (setup-test-handlers!)]
    (try
      (let [response (handler (mock/request :get "/ping"))]
        (is (= 200 (:status response)))
        (is (= "application/json" (get-in response [:headers "content-type"])))
        (is (contains? (:body response) :ok)))
      (finally
        (teardown-test-handlers! {:handler handler})))))

(deftest test-time-handler
  (let [{:keys [handler]} (setup-test-handlers!)]
    (try
      (let [response (handler (mock/request :get "/time"))]
        (is (= 200 (:status response)))
        (is (contains? (:body response) :time)))
      (finally
        (teardown-test-handlers! {:handler handler})))))

(deftest test-examples-handlers
  (let [{:keys [handler]} (setup-test-handlers!)]
    (try
      (testing "GET /examples"
        (let [response (handler (mock/request :get "/examples"))]
          (is (= 200 (:status response)))
          (is (contains? (:body response) :rows))))
      
      (testing "POST /examples"
        (let [response (handler (mock/request :post "/examples" {:name "test-example"}))]
          (is (= 200 (:status response)))
          (is (contains? (:body response) :row))))
      (finally
        (teardown-test-handlers! {:handler handler})))))
