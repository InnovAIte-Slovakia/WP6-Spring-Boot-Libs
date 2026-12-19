(ns com.gratex.bl.generator.plantuml-generator-test
  (:require [com.gratex.bl.generator.plantuml-generator :as sut]
            [clojure.set :as set]
            [expectations.clojure.test :refer [defexpect expect]]))

(defrecord ER [getName model])

(defexpect ?tests
  (expect :bar (sut/get-key {:foo :bar} :foo))
  (expect :bar (sut/get-key {"foo" :bar} :foo))
  (expect "bar" (sut/get-key (doto (java.util.LinkedHashMap.) (.put "foo" "bar")) :foo))
  (expect "bar" (sut/get-key (doto (java.util.LinkedHashMap.) (.put "foo" "bar")) "foo"))
  (expect nil (sut/get-key {:foo :bar} :baz))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "shard1" :datatype "?"}
                   {:type :field :of "Master" :name "shard2" :datatype "?"}]}
          (sut/handle-model "Master" ["root"] {:properties {:shard1 {} :shard2 {}}}))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "shard1" :datatype "?"}
                   {:type :field :of "Master" :name "shard2" :datatype "?"}]}
          (sut/handle-model "Master" ["root"] (doto (java.util.LinkedHashMap.)
                                                (.put "properties" (doto (java.util.LinkedHashMap.)
                                                                     (.put "shard1" (java.util.LinkedHashMap.))
                                                                     (.put "shard2" (java.util.LinkedHashMap.)))))))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "shard1" :datatype "String"}
                   {:type :field :of "Master" :name "shard2" :datatype "?"}]}
          (sut/handle-model "Master" ["root"] {:properties {:shard1 {:type "String"} :shard2 {}}}))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "shard1" :datatype "?"}
                   {:type :field :of "Master" :name "shard2" :datatype "String"}]}
          (sut/handle-model "Master" ["root"] (doto (java.util.LinkedHashMap.)
                                                (.put "properties" (doto (java.util.LinkedHashMap.)
                                                                     (.put "shard1" (java.util.LinkedHashMap.))
                                                                     (.put "shard2" (doto (java.util.LinkedHashMap.)
                                                                                      (.put "type" "String"))))))))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "shard1" :datatype "?"}
                   {:type :field :of "Master" :name "someObj" :datatype "someObj"}
                   {:type :relation :from "Master" :to "someObj" :arrow "*" :cardinality [0 1]}
                   {:type :hide :for "someObj" :the "circle"}
                   {:type :field :of "someObj" :name "i" :datatype "int"}]}
          (sut/handle-model "Master" ["root"] {:properties {:shard1 {} :someObj {:type "object" :properties {:i {:type "int"}}}}}))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "shard1" :datatype "?"}
                   {:type :field :of "Master" :name "someArray" :datatype ["array" "someArray"]}
                   {:type :relation :from "Master" :to "someArray" :arrow "*" :cardinality [0 "n"]}
                   {:type :hide :for "someArray" :the "circle"}
                   {:type :field :of "someArray" :name "someProp" :datatype "?"}]}
          (sut/handle-model "Master" ["root"] {:properties {:shard1 {} :someArray {:type "array" :items {:type "object" :properties {:someProp {}}}}}}))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "someArray" :datatype ["array" "string"]}]}
          (sut/handle-model "Master" ["root"] {:properties {:someArray {:type "array" :items {:type "string"}}}}))

  (let [a-ref (->ER "aReferenceType" {})]
    (expect {"root" [{:type :hide :for "Master" :the "circle"}
                     {:type :field :of "Master" :name "someRef" :datatype a-ref}]}
            (sut/handle-model "Master" ["root"] {:properties {:someRef {:type "string" :ref {:repository a-ref}}}})))

  (let [a-ref (->ER "foo" {})]
    (expect {"root" [{:type :hide :for "Master" :the "circle"}
                     {:type :field :of "Master" :name "someArr" :datatype ["array" a-ref]}]}
            (sut/handle-model "Master" ["root"] {:properties {:someArr {:type "array" :items {:type "string" :ref {:repository a-ref}}}}})))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "MasterAdditionalProperties" :datatype "string"}]}
          (sut/handle-model "Master" ["root"] {:additionalProperties {:type "string"}}))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "MasterAdditionalProperties" :datatype "MasterAdditionalProperties"}
                   {:type :relation :from "Master" :to "MasterAdditionalProperties" :arrow "*" :cardinality [0 1]}
                   {:type :hide :for "MasterAdditionalProperties" :the "circle"}
                   {:type :field :of "MasterAdditionalProperties" :name "additional" :datatype "string"}
                   {:type :field :of "MasterAdditionalProperties" :name "anyInt" :datatype "int"}]}
          (sut/handle-model "Master" ["root"] {:additionalProperties {:type "object" :properties {:additional {:type "string"} :anyInt {:type "int"}}}}))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "enumObject" :datatype "enumObject"}
                   {:type :relation :from "Master" :to "enumObject" :arrow "*" :cardinality [0 1]}
                   {:type :hide :for "enumObject" :the "circle"}
                   {:type :field :of "enumObject" :name "user" :datatype "string"}
                   {:type :field :of "enumObject" :name "enumObjectAdditionalProperties" :datatype "enumObjectAdditionalProperties"}
                   {:type :relation :from "enumObject" :to "enumObjectAdditionalProperties" :arrow "*" :cardinality [0 1]}
                   {:type :hide :for "enumObjectAdditionalProperties" :the "circle"}
                   {:type :field :of "enumObjectAdditionalProperties" :name "additional" :datatype "string"}
                   {:type :field :of "enumObjectAdditionalProperties" :name "additional2" :datatype "string"}]}
          (sut/handle-model "Master" ["root"]
                            {:properties {:enumObject {:type "object"
                                                       :properties {:user {:type "string"
                                                                           :required true}}
                                                       :additionalProperties {:type "object"
                                                                              :properties {:additional {:type "string" :required true}
                                                                                           :additional2 {:type "string" :required true}}}}}}))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "someObj" :datatype "someObj"}
                   {:type :field :of "Master" :name "str" :datatype "string"}]
           "moo" [{:type :hide :for "someObj" :the "circle"}
                  {:type :field :of "someObj" :name "i" :datatype "int"}]}
          (sut/handle-model "Master" ["root"] {:properties {:someObj {:type "object"
                                                                      :doc {:tags (doto (java.util.ArrayList.)
                                                                                    (.add "moo"))}
                                                                      :properties {:i {:type "int"}}}
                                                            :str {:type "string"}}}))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "str" :datatype "string"}
                   {:type :field :of "Master" :name "someObj" :datatype "someObj"}]
           "moo" [{:type :hide :for "someObj" :the "circle"}
                  {:type :field :of "someObj" :name "i" :datatype "int"}
                  {:type :field :of "someObj" :name "obj" :datatype "obj"}]
           "par" [{:type :hide :for "obj" :the "circle"}
                  {:type :field :of "obj" :name "x" :datatype "float"}]}
          (sut/handle-model "Master"
                            ["root"]
                            {:properties {:str {:type "string"}
                                          :someObj {:type "object"
                                                    :doc {:tags ["moo"]}
                                                    :properties {:i {:type "int"}
                                                                 :obj {:type "object"
                                                                       :doc {:tags ["par"]}
                                                                       :properties {:x {:type "float"}}}}}}}))

  (expect {"a" [{:type :hide :for "Master" :the "circle"}
                {:type :field :of "Master" :name "obj" :datatype "obj"}
                {:type :relation :from "Master" :to "obj" :arrow "*" :cardinality [0 1]}
                {:type :hide :for "obj" :the "circle"}
                {:type :field :of "obj" :name "i" :datatype "int"}
                {:type :field :of "obj" :name "s" :datatype "string"}]
           "b" [{:type :hide :for "obj" :the "circle"}
                {:type :field :of "obj" :name "i" :datatype "int"}
                {:type :field :of "obj" :name "s" :datatype "string"}]}
          (sut/handle-model "Master"
                            ["a"]
                            {:properties {:obj {:type "object"
                                                :doc {:tags ["a" "b"]}
                                                :properties {:i {:type "int"}
                                                             :s {:type "string"}}}}}))

  (expect {"root" [{:type :hide :for "Master" :the "circle"}
                   {:type :field :of "Master" :name "arr" :datatype ["array" "arr"]}
                   {:type :relation :from "Master" :to "arr.one" :arrow "*" :cardinality [0 "n"]}
                   {:type :relation :from "Master" :to "arr.two" :arrow "*" :cardinality [0 "n"]}
                   {:type :hide :for "arr.one" :the "circle"}
                   {:type :field :of "arr.one" :name "a" :datatype "string"}
                   {:type :hide :for "arr.two" :the "circle"}
                   {:type :field :of "arr.two" :name "b" :datatype "string"}]}
          (sut/handle-model "Master"
                            ["root"]
                            {:properties {:arr {:type "array"
                                                :items [{:type "object"
                                                         :properties {:a {:type "string"
                                                                          :oneOfId true
                                                                          :enum ["one"]}}}
                                                        {:type "object"
                                                         :properties {:b {:type "string"
                                                                          :oneOfId true
                                                                          :enum ["two"]}}}]}}}))

  (let [properties {:properties {:x {:type "object"
                                     :properties {:y {:type "object"
                                                      :properties {:s {:type "string"}}}}}
                                 :y {:type "object"
                                     :properties {:s {:type "string"}}}}}]
    (expect {"root" [{:type :hide :for "Master" :the "circle"}
                     {:type :field :of "Master" :name "x" :datatype "x"}
                     {:type :relation :from "Master" :to "x" :arrow "*" :cardinality [0 1]}
                     {:type :hide :for "x" :the "circle"}
                     {:type :field :of "x" :name "y" :datatype "y"}
                     {:type :relation :from "x" :to "y" :arrow "*" :cardinality [0 1]}
                     {:type :hide :for "y" :the "circle"}
                     {:type :field :of "y" :name "s" :datatype "string"}
                     {:type :field :of "Master" :name "y" :datatype "y"}
                     {:type :relation :from "Master" :to "y" :arrow "*" :cardinality [0 1]}
                     {:type :hide :for "y" :the "circle"}
                     {:type :field :of "y" :name "s" :datatype "string"}]}
            (sut/handle-model "Master" ["root"] properties))
    (expect {"root" "@startuml
hide Master circle
Master : x : x
Master \"0\" --* \"1\" x
hide x circle
x : y : y
x \"0\" --* \"1\" y
hide y circle
y : s : string
Master : y : y
Master \"0\" --* \"1\" y
@enduml"}
            (sut/generate-model "Master" properties)))

  (expect IllegalArgumentException
          (sut/handle-model "Master" ["root"]
                            {:properties {:obj {:type "object"
                                                :doc {:tags "bad"}
                                                :properties {:s {:type "string"}}}}}))
  )


(defexpect ?models
  (let [er0 (->ER "Z" {:properties {:x {:type "string"}
                                    :y {:type "object"
                                        :properties {:s {:type "string"}}}}})
        er1 (->ER "A" {:properties {:x {:type "object"
                                        :properties {:y {:type "object"
                                                         :properties {:s {:type "string"}}}}}
                                    :y {:type "object"
                                        :properties {:s {:type "string"}}}}})
        er2 (->ER "B" {:properties {:a {:type "object"
                                        :properties {:y {:type "object"
                                                         :properties {:s {:type "string"}}}
                                                     :er0 {:type "string" :ref {:repository er0}}
                                                     :er1 {:type "string" :ref {:repository er1}}}}
                                    :b {:type "object"
                                        :properties {:b1 {:type "string"}}}}})]
    (expect (fn [[a b]] (set/subset? a b)) [#{{:type :relation :from "a" :to "Z" :arrow ">"}
                                              {:type :relation :from "a" :to "A" :arrow ">"}}
                                            (-> (sut/handle-models [er0 er1 er2]) (get "root") set)])
    (expect {"root"
             "@startuml
hide Z circle
Z : x : string
Z : y : y
Z \"0\" --* \"1\" y
hide y circle
y : s : string
hide A circle
A : x : x
A \"0\" --* \"1\" x
hide x circle
x : y : y
x \"0\" --* \"1\" y
A : y : y
A \"0\" --* \"1\" y
hide B circle
B : a : a
B \"0\" --* \"1\" a
hide a circle
a : y : y
a \"0\" --* \"1\" y
a : er0 : Ref<Z>
a --> Z
a : er1 : Ref<A>
a --> A
B : b : b
B \"0\" --* \"1\" b
hide b circle
b : b1 : string
@enduml"}
            (sut/generate-models [er0 er1 er2]))))
