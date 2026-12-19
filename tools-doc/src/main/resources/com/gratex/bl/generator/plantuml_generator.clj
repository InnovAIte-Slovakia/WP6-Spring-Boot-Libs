(ns com.gratex.bl.generator.plantuml-generator
  (:import java.util.Map)
  (:require [com.gratex.bl.generator.plantuml-dsl :as dsl]
            [clojure.string :as str]))

(defmacro aif [expr then-form & else-form]
  `(let [~'it ~expr]
     (if ~'it ~then-form ~@else-form)))

(defmacro dbg [x]
  `(let [x# ~x]
     (println '~x "is:" (pr-str x#))
     x#))

(defn get-key [m k]
  (or (get m k) (.get m (name k))))

(defn get-nested [m & ks]
  (loop [m m [k & ks] ks]
    (if (nil? k)
      m
      (when-let [it (get-key m k)]
           (recur it ks)))))

(defn get-type [m]
  (if-let [it (some-> m (get-key :ref) (get-key :repository))]
    it
    (-> m (get-key :type) (or "?"))))

(defn -ref? [x] (not (or (nil? x) (string? x))))
(defn -name [rf] (.getName rf))
(defn -model [rf] (.model rf))
(defn ref-name [rf] (str "Ref<" (-name rf) ">"))

(defn as-vec [x] (if (vector? x) x [x]))
(defn typestr [tps] (str (str/join "<" tps) (apply str (repeat (dec (count tps)) ">"))))

(defn resolve-datatypes [vs mls]
  (reduce (fn [ac v]
            (if-let [dt (as-vec (:datatype v))]
              (let [rf (peek dt)]
                (if (-ref? rf)
                  (let [nx (conj ac (assoc v :datatype (typestr (conj (pop dt) (ref-name rf)))))]
                    (if (mls (-model rf))
                      (conj nx {:type :relation :from (:of v) :to (-name rf) :arrow ">"})
                      nx))
                  (conj ac (assoc v :datatype (typestr dt)))))
              (conj ac v)))
          [] vs))

(defn map-of [tags data]
  (apply hash-map (interleave tags (repeat data))))

(defmulti handler (fn [_parent-name _parent-tags _a-name a-map] (get-key a-map :type)))
(defmulti array-handler (fn [_types _parent-name _parent-tags _a-name a-map]
                          (let [items (get-key a-map :items)]
                            (if (instance? java.util.List items)
                              :one-of
                              (get-key items :type)))))

(defn tags [a-map]
  (get-nested a-map :doc :tags))

(defn check-tags [the-tags the-name]
  (if (instance? java.util.List the-tags)
    the-tags
    (throw (IllegalArgumentException.
            (str the-name ".doc.tags expected an instance of java.util.List, "
                 "found " (type the-tags) " of value " the-tags)))))

(defn handle-additionals [a-name a-tags a-map]
  (if (instance? java.util.Map a-map)
    (handler a-name a-tags (str a-name "AdditionalProperties") a-map)
    {}))

(defn handle-model [model-name parent-tags java-map]
  (let [the-name (dsl/sanitize-name model-name)
        the-tags (check-tags (or (tags java-map) parent-tags) model-name)
        the-val [{:type :hide :for the-name :the "circle"}]
        props (->> (get-key java-map :properties)
                   (map (fn [[k v]] (handler the-name the-tags (dsl/sanitize-name k) v)))
                   (apply merge-with into))
        additional-props (handle-additionals the-name the-tags (get-key java-map :additionalProperties))]
    (merge-with into (map-of the-tags the-val) props additional-props)))

(defmethod handler "object" [parent-name parent-tags a-name a-map]
  (let [current-tags (check-tags (or (tags a-map) parent-tags) a-name)
        val [{:type :field :of parent-name :name a-name :datatype a-name}]
        relation {:type :relation :from parent-name :to a-name :cardinality [0 1] :arrow "*"}
        data (for [tag parent-tags]
               (if (some #{tag} current-tags)
                 {tag (conj val relation)}
                 {tag val}))
        data (apply merge data)]
    (merge-with into data (handle-model a-name current-tags a-map))))

(defmethod handler "array" [parent-name parent-tags a-name a-map]
  (array-handler ["array"] parent-name parent-tags a-name a-map))

(defmethod handler :default [parent-name parent-tags a-name a-map]
  (map-of parent-tags [{:type :field :of parent-name :name a-name :datatype (get-type a-map)}]))

(defn one-of-id-enum [a-map]
  (reduce (fn [_ v]
            (when (get-key v :oneOfId)
              (reduced (-> v (get-key :enum) first))))
          nil
          (vals a-map)))

;; array-handler handles all non oneOf cases already
;; for oneOf we need to iterate over each case
(defmethod array-handler :one-of [types parent-name parent-tags a-name a-map]
  (let [current-tags (check-tags (or (tags a-map) parent-tags) a-name)
        val [{:type :field :of parent-name :name a-name :datatype (conj types a-name)}]
        names (for [obj (get-key a-map :items)]
                (str a-name "." (one-of-id-enum (get-key obj :properties))))
        relations (for [name names]
                    {:type :relation :from parent-name :to name :arrow "*" :cardinality [0 "n"]})
        all (apply conj val relations)
        data (for [tag parent-tags]
               {tag all})
        data (apply merge data)]
    (->> (for [obj (get-key a-map :items)]
           (handle-model (str a-name "." (one-of-id-enum (get-key obj :properties)))
                         current-tags
                         obj))
         (apply merge-with into {})
         (merge-with into data))))

(defmethod array-handler "object" [types parent-name parent-tags a-name a-map]
  (let [current-tags (check-tags (or (tags a-map) parent-tags) a-name)
        val [{:type :field :of parent-name :name a-name :datatype (conj types a-name)}]
        relation {:type :relation :from parent-name :to a-name :arrow "*" :cardinality [0 "n"]}
        data (for [tag parent-tags]
               (if (some #{tag} current-tags)
                 {tag (conj val relation)}
                 {tag val}))
        data (apply merge data)]
    (merge-with into data (handle-model a-name current-tags (get-key a-map :items)))))

(defmethod array-handler "array" [types parent-name parent-tags a-name a-map]
  (array-handler (conj types "array") parent-name parent-tags a-name (get-key a-map :items)))

(defmethod array-handler :default [types parent-name parent-tags a-name a-map]
  (map-of parent-tags
          [{:type :field
            :of parent-name
            :name a-name
            :datatype (conj types (-> a-map (get-key :items) get-type))}]))

(defn generate-model [model-name java-map]
  (let [model (handle-model model-name ["root"] java-map)]
    (into {}
          (for [[tag data] model]
            {tag (dsl/data->plantuml-string (resolve-datatypes (distinct data) #{}))}))))

(defn map-vals [f mp] (persistent! (reduce-kv (fn [ac k v] (assoc! ac k (f v))) (transient {}) mp)))

(defn handle-models [models]
  (let [mls (mapv #(handle-model (.getName %) ["root"] (.model %)) models)]
    (map-vals #(-> % distinct (resolve-datatypes (into #{} (map -model) models))) (reduce #(merge-with into % %2) mls))))

(defn generate-models [models] (map-vals dsl/data->plantuml-string (handle-models models)))

;; generate-models takes in List<EntityRepository>
;; each EntityRepository has a .getName() and a .model()
;; getName returns a String which is model-name in generate-model
;; model returns a model as a java-map which is java-map in generate-model
;; the models should get drawn in one "root" key

;; models
;; (defn generate-models [models])
