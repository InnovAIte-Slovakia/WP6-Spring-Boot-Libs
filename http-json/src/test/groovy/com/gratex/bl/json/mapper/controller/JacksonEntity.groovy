package com.gratex.bl.json.mapper.controller

import com.fasterxml.jackson.annotation.JsonProperty
import groovy.transform.CompileStatic
import org.bson.types.Binary
import org.bson.types.ObjectId

import java.time.LocalDate
import java.time.LocalDateTime

@CompileStatic
class JacksonEntity {

    @JsonProperty
    ObjectId _id

    @JsonProperty
    String str

    @JsonProperty
    boolean bool

    @JsonProperty
    LocalDateTime dt

    @JsonProperty
    LocalDate d

    @JsonProperty
    int intNum

    @JsonProperty
    long longNum

    @JsonProperty
    BigDecimal decNum

    @JsonProperty
    List<Integer> lst

    @JsonProperty
    Binary ba

    boolean equals(o) {
        if (this.is(o)) return true
        if (getClass() != o.class) return false

        JacksonEntity that = (JacksonEntity) o

        if (bool != that.bool) return false
        if (intNum != that.intNum) return false
        if (longNum != that.longNum) return false
        if (_id != that._id) return false
        if (ba != that.ba) return false
        if (d != that.d) return false
        if (decNum != that.decNum) return false
        if (dt != that.dt) return false
        if (lst != that.lst) return false
        if (str != that.str) return false

        return true
    }

    int hashCode() {
        int result
        result = (_id != null ? _id.hashCode() : 0)
        result = 31 * result + (str != null ? str.hashCode() : 0)
        result = 31 * result + (bool ? 1 : 0)
        result = 31 * result + (dt != null ? dt.hashCode() : 0)
        result = 31 * result + (d != null ? d.hashCode() : 0)
        result = 31 * result + intNum
        result = 31 * result + (int) (longNum ^ (longNum >>> 32))
        result = 31 * result + (decNum != null ? decNum.hashCode() : 0)
        result = 31 * result + (lst != null ? lst.hashCode() : 0)
        result = 31 * result + (ba != null ? ba.hashCode() : 0)
        return result
    }

}
