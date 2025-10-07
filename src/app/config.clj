(ns app.config
  (:require [clojure.string :as str]))

(defn- read-int [s default-val]
  (try
    (Integer/parseInt (str s))
    (catch Exception _ default-val)))

(defn getenv [k default-val]
  (let [v (System/getenv (str k))]
    (if (and v (not (str/blank? v))) v default-val)))

(defn load-config []
  (let [port (read-int (getenv "PORT" 3000) 3000)
        dbname (getenv "DB_NAME" "app")
        dbhost (getenv "DB_HOST" "127.0.0.1")
        dbport (read-int (getenv "DB_PORT" 5432) 5432)
        dbuser (getenv "DB_USER" "postgres")
        dbpass (getenv "DB_PASSWORD" "postgres")]
    {:http {:port port}
     :db   {:jdbc-url (format "jdbc:postgresql://%s:%s/%s" dbhost dbport dbname)
            :username dbuser
            :password dbpass}}))
