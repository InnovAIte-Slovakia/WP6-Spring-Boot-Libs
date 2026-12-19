(ns com.gratex.bl.generator.plantuml-dsl-test
  (:require [com.gratex.bl.generator.plantuml-dsl :as sut]
            [expectations :refer [expect]]
            [clojure.spec.test.alpha :as stest]))

(let [result (-> 'com.gratex.bl.generator.plantuml-dsl stest/enumerate-namespace stest/check)
      report (stest/summarize-results result)]
  (expect nil (:check-failed report)))
