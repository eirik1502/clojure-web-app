(ns app.http.routes
  (:require [reitit.ring :as ring]
            [reitit.ring.middleware.parameters :as parameters]
            [reitit.ring.middleware.muuntaja :as muuntaja]
            [muuntaja.core :as m]
            [app.http.handlers :as handlers]
            [integrant.core :as ig]))

(def default-muuntaja (m/create (assoc m/default-options :default-format "application/json")))

(defn routes [ctx]
  (ring/ring-handler
   (ring/router
    [["/ping" {:get (fn [req] (handlers/ping req))}]
     ["/time" {:get (fn [req] (handlers/get-time req))}]
     ["/examples" {:get (fn [req] (handlers/list-examples ctx))
                    :post (fn [req] (handlers/create-example ctx req))}]]
    {:data {:muuntaja default-muuntaja
            :middleware [parameters/parameters-middleware
                         muuntaja/format-negotiate-middleware
                         muuntaja/format-response-middleware
                         muuntaja/format-request-middleware]}})
   (ring/create-default-handler)))

(defmethod ig/init-key :http/handler [_ {:keys [context]}]
  (routes context))
