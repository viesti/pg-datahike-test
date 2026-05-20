(ns pg-datahike-test.core
  (:require konserve-s3.core
            [datahike.api :as d]
            [datahike.pg :as pg]))

(def cfg
  {:store {;; ID 
           :id #uuid "3ae1381f-bd36-47a9-a4c7-292e105b362c"
           :backend :s3
           :store-id "instance1"
           :bucket "pleasant-osprey-backend"
           :region "eu-west-1"}})

(comment
  ;; Evaluate this before connecting to a database
  (d/create-database cfg))

;; conn can be used for datahike queries/transactions
(def conn (d/connect cfg))

;; Write a schema first
(d/transact conn
            [{:db/ident :person/id   :db/valueType :db.type/long
              :db/cardinality :db.cardinality/one :db/unique :db.unique/identity}
             {:db/ident :person/name :db/valueType :db.type/string
              :db/cardinality :db.cardinality/one}])

;; Then write data
(d/transact conn [{:person/id 1 :person/name "Alice"}])

;; Do datalog query
(d/q '[:find ?e ?n ?id
       :where
       [?e :person/name ?n]
       [?e :person/id ?id]]
     @conn)

(def template-cfg
  {:store {:id #uuid "3ae1381f-bd36-47a9-a4c7-292e105b362d"
           :backend :s3
           :store-id "instance1"
           :bucket "pleasant-osprey-backend"
           :region "eu-west-1"}
   :schema-flexibility :write
   :keep-history? false})

;; start postgresql server, you can stop it with pg/stop-server
;; I initially didn't use :database-template option, it's needed for "CREATE DATABASE"
(def pg-server
  (pg/start-server conn ;; The pg server takes an existing datahike connection
                   {:port 5551
                    ;; template configuration is for when creating new databases
                    :database-template template-cfg}))

;; Here I had created a table in SQL via
;; -- create table todo (id int, content text, person_id int foreign key person (id));
;; and inserted data
;; -- insert into todo (id, content, person_id) values (1, 'buy milk', 1);
;; and then queried in via datalog
(d/q '[:find ?person-name ?todo-content
       :where
       [?t :todo/content ?todo-content]
       [?t :todo/person_id ?pid]
       [?p :person/id ?pid]
       [?p :person/name ?person-name]]
     @conn)
