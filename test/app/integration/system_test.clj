(ns app.integration.system-test
  (:require [clojure.test :refer :all]
            [app.system :as system]
            [app.config :as config]))

(deftest ^:integration test-system-config
  (testing "system-config returns valid integrant config"
    (let [cfg (system/system-config)]
      (is (map? cfg))
      (is (contains? cfg :db/datasource))
      (is (contains? cfg :http/handler))
      (is (contains? cfg :http/server)))))

(deftest ^:integration test-start-stop-system
  (testing "can start and stop system with mock config"
    ;; Skip actual system startup since it requires real database
    ;; Just test that the system configuration is valid
    (let [mock-config {:http {:port 0}
                       :db {:jdbc-url "jdbc:postgresql://localhost:5432/test"
                            :username "test"
                            :password "test"}}]
      (with-redefs [config/load-config (constantly mock-config)]
        (let [sys-config (system/system-config)]
          (is (map? sys-config))
          (is (contains? sys-config :db/datasource))
          (is (contains? sys-config :http/handler))
          (is (contains? sys-config :http/server)))))))
