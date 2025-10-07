(ns app.unit.migrations-test
  (:require [clojure.test :refer :all]
            [app.migrations :as migrations]))

(deftest test-migrate-function
  (testing "migrate function exists and is callable"
    (is (fn? migrations/migrate))))

(deftest test-rollback-function
  (testing "rollback function exists and is callable"
    (is (fn? migrations/rollback))))
