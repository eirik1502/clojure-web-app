(ns app.test.system
  (:require [clojure.test :refer :all]
            [app.system :as system]
            [app.config :as config]))

(deftest test-system-config
  (testing "system-config returns valid integrant config"
    (let [cfg (system/system-config)]
      (is (map? cfg))
      (is (contains? cfg :db/datasource))
      (is (contains? cfg :http/handler))
      (is (contains? cfg :http/server)))))

(deftest test-start-stop-system
  (testing "can start and stop system"
    (with-redefs [config/load-config (constantly {:http {:port 0} :db {:jdbc-url "jdbc:h2:mem:test" :username "" :password ""}})]
      (let [sys (system/start)]
        (try
          (is (map? sys))
          (is (contains? sys :http/server))
          (finally
            (system/stop sys)))))))
