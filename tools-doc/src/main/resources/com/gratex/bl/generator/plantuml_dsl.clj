(ns com.gratex.bl.generator.plantuml-dsl
  (:require [clojure.string :as str]))

(defn sanitize-name [n]
  (-> n name (str/replace "-" "_")))

(let [this-ns *ns*]
  (defn- keyword->function [kw]
    (->> kw name symbol (ns-resolve this-ns))))

;;; relations
;; {:type :relation :from "class1" :to "class2" :arrow "|>" :dash ".." :label "label label" :cardinality ["1" "many"]}
;; class1 "1" ..|> "many" class2 : label label

(defn relation
  "Creates a plantuml relation string"
  [{:keys [from to dash arrow label cardinality] :or {dash "--" arrow "|>"}}]
  (with-out-str
    (print from "")
    (when cardinality
      (pr (str (first cardinality)))
      (print " "))
    (print dash)
    (print arrow "")
    (when cardinality
      (pr (str (second cardinality)))
      (print " "))
    (print to)
    (when label
      (print " :" label))))

;;; notes
;; {:type :note :text "yolo" :position "left"}
;; note left : yolo

(defn note
  "Creates a plantuml note string"
  [{:keys [text position]}]
  (str "note " position " : " text))

;;; fields
;; {:type :field :of "Student" :name "name" :datatype "Integer"}
;; Student : name : Integer

(defn field
  "Creates a plantuml field string"
  [{:keys [of name datatype]}]
  (str of " : " name (if datatype (str " : " datatype) "")))

;;; hides/shows
;; {:type :hide (or :show) :for "Student" :the "circle"}
;; hide Student circle

(defn hide
  "Creates a plantuml hide string"
  [{:keys [for the]}]
  (str "hide " for (if the (str " " the) "")))

(defn show
  "Creates a plantuml show string"
  [{:keys [for the]}]
  (str "show " for (if the (str " " the) "")))

;;; associations
;; {:type :association :of ["Student" "Course"] :by "Enrollment"}
;; (Student, Course) .. Enrollment

(defn association
  "Creates a plantuml association string"
  [{:keys [of by]}]
  (str "(" (first of) ", " (second of) ") .. " by))


;;; toplevel

(defn data->plantuml-string
  "Turns a vector of plantuml data into a complete plantuml definition string"
  [v]
  (str "@startuml\n"
       (->> (for [d v]
              ((keyword->function (d :type)) d))
            (str/join "\n"))
       "\n@enduml"))
