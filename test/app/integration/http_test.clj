(ns app.integration.http-test
  (:require [clojure.test :refer :all]
            [ring.mock.request :as mock]
            [app.http.handlers :as handlers]
            [app.http.routes :as routes]
            [app.db :as db]
            [cheshire.core :as json]))

(defn mock-db-query [datasource sql-params]
  (cond
    (re-find #"SELECT" (str sql-params)) [{:id 1 :name "test" :created_at "2025-01-01T00:00:00Z"}]
    (re-find #"INSERT" (str sql-params)) {:id 1 :name "test" :created_at "2025-01-01T00:00:00Z"}
    :else []))

(defn parse-response-body [response]
  "Parse JSON response body from InputStream to map"
  (if (instance? java.io.InputStream (:body response))
    (try
      (-> response :body slurp (json/parse-string true))
      (catch Exception _
        (:body response)))
    (:body response)))

(deftest ^:integration test-ping-handler
  (with-redefs [db/query mock-db-query
                db/query-one mock-db-query]
    (let [mock-datasource {:test true}
          handler (routes/routes {:db {:datasource mock-datasource}})
          response (handler (mock/request :get "/ping"))
          body (parse-response-body response)]
      (is (= 200 (:status response)))
      (is (= "application/json" (get-in response [:headers "content-type"])))
      (is (contains? body :ok))
      (is (true? (:ok body))))))

(deftest ^:integration test-time-handler
  (with-redefs [db/query mock-db-query
                db/query-one mock-db-query]
    (let [mock-datasource {:test true}
          handler (routes/routes {:db {:datasource mock-datasource}})
          response (handler (mock/request :get "/time"))
          body (parse-response-body response)]
      (is (= 200 (:status response)))
      (is (contains? body :time))
      (is (string? (:time body))))))

(deftest ^:integration test-examples-handlers
  (with-redefs [db/query mock-db-query
                db/query-one mock-db-query]
    (let [mock-datasource {:test true}
          handler (routes/routes {:db {:datasource mock-datasource}})]

      (testing "GET /examples"
        (let [response (handler (mock/request :get "/examples"))
              body (parse-response-body response)]
          (is (= 200 (:status response)))
          (is (contains? body :rows))
          (is (vector? (:rows body)))))

      (testing "POST /examples"
        (let [request (-> (mock/request :post "/examples")
                          (mock/body (json/generate-string {:name "test-example"}))
                          (mock/content-type "application/json"))
              response (handler request)
              body (parse-response-body response)]
          (is (= 200 (:status response)))
          (is (contains? body :row)))))))
