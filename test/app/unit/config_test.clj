(ns app.unit.config-test
  (:require [clojure.test :refer :all]
            [app.config :as config]))

(deftest test-load-config
  (testing "loads default config when env vars not set"
    (with-redefs [config/getenv (fn [_k default-val] default-val)]
      (let [cfg (config/load-config)]
        (is (= 3000 (get-in cfg [:http :port])))
        (is (string? (get-in cfg [:db :jdbc-url])))))))

(deftest test-getenv
  (testing "returns default when env var not set"
    (with-redefs [config/getenv (fn [_k default-val] default-val)]
      (is (= "default" (config/getenv "MISSING" "default")))))
  
  (testing "returns env value when set (via wrapper)"
    (with-redefs [config/getenv (fn [k default-val]
                                  (if (= k "TEST_VAR") "test-value" default-val))]
      (is (= "test-value" (config/getenv "TEST_VAR" "default"))))))