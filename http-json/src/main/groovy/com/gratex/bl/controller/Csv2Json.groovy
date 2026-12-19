package com.gratex.bl.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import groovy.transform.CompileStatic
import org.apache.commons.csv.CSVFormat

import java.util.function.Consumer

@CompileStatic
class Csv2Json {

    static void read(Reader is, ObjectMapper om, CsvTransform transform , Consumer<ObjectNode> c){
        if(transform == null) transform = new CsvTransform() {
            @Override Object convert(List<String> path, String value) { return value }
        }

        is.withCloseable { isr ->
            CSVFormat.EXCEL.withDelimiter((char)';').withFirstRecordAsHeader().parse(isr).withCloseable { p ->
                def i = p.iterator()
                int row = 1
                while (i.hasNext()){
                    def r = i.next()
                    c.accept(toJson(om, r.toMap(), transform, row))
                    row ++
                }
            }
        }

    }

    static ObjectNode toJson(ObjectMapper om, Map<String, String> m, CsvTransform transform, int row){
        def res = new LinkedHashMap()

        for(Map.Entry<String, String> e in m.entrySet()){
            if(e.getValue() != null && !e.getValue().isEmpty()) {
                try {
                    def path = e.getKey().replace('.', '/').split('/')
                    Object act = res

                    List<String> pth = new ArrayList<>(path.length)

                    for (int i = 0; i < path.size(); i++) {
                        def p = path[i]
                        if (!p.matches('[0-9]+')) {
                            pth.add(p)
                        }

                        if (i == path.size() - 1) {
                            if (act instanceof Map) {
                                Map x = (Map) act
                                x.put(p, transform.convert(pth, e.value))
                            } else if (act instanceof List) {
                                List x = (List) act
                                x.set(Integer.parseInt(p), transform.convert(pth, e.value))
                            }
                        } else {
                            if (act instanceof Map) {
                                Map x = (Map) act
                                def y = x.get(p)
                                if (y != null) {
                                    act = y
                                } else {
                                    def pn = path[i + 1]
                                    if (pn.matches('[0-9]+')) {
                                        act = new ArrayList()
                                        x.put(p, act)
                                    } else {
                                        act = new LinkedHashMap()
                                        x.put(p, act)
                                    }
                                }
                            } else if (act instanceof List) {
                                List x = (List) act
                                def y = x.get(Integer.parseInt(p))
                                if (y != null) {
                                    act = y
                                } else {
                                    def pn = path[i + 1]
                                    if (pn.matches('[0-9]+')) {
                                        act = new ArrayList()
                                        x.set(Integer.parseInt(p), act)
                                    } else {
                                        act = new LinkedHashMap()
                                        x.set(Integer.parseInt(p), act)
                                    }
                                }
                            }
                        }
                    }
                }catch(Exception exc){
                    throw new RuntimeException('csv import error at '+row+' '+e.key+':'+e.value , exc)
                }
            }
        }

        return om.convertValue(res, ObjectNode.class)
    }

}
