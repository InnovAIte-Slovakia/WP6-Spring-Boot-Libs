// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslOneOf
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic

/**
 * Fresh value builders for the shared DSL schemas in {@link DslTestModels}. Every builder creates
 * a new MapExt/ListExt over the supplied meta, so callers never share mutable value state.
 */
@CompileStatic
class DslTestValues {

    static MapExt of(DslObject m, Map<String, Object> props) {
        MapExt mv = new MapExt(m)
        props.each { k, v -> mv.put(k, v) }
        mv
    }

    /**
     * ListExt from the raw array-items meta. Accepts a plain object and also a polymorphic
     * (oneOf) items meta, which DslTestValues.of-based tree builders cannot express otherwise.
     */
    static ListExt<MapExt> newList(DslModelItem itemsMeta) {
        if (itemsMeta instanceof DslOneOf)
            return new ListExt<MapExt>((DslOneOf) itemsMeta)
        return new ListExt<MapExt>((DslObject) itemsMeta)
    }

    static ListExt<MapExt> newList(DslObject itemMeta) {
        new ListExt<MapExt>(itemMeta)
    }

    static MapExt skill(DslObject m, String id, int lvl, Object rating) {
        new MapExt(m).tap {
            put('skillId', id);
            put('level', lvl);
            put('rating', rating)
        }
    }

    static MapExt member(DslObject m, String id, String name, boolean active, List<MapExt> skills) {
        ListExt<MapExt> list = new ListExt<MapExt>(m.selectOne('skills').asArray().items.asObject())
        skills.each {
            list.add(it)
        }

        new MapExt(m).tap {
            put('userId', id);
            put('name', name);
            put('active', active);
            put('skills', list)
        }
    }

    static MapExt team(DslObject m, String id, String name, List<MapExt> members) {
        ListExt<MapExt> list = new ListExt<MapExt>(m.selectOne('members').asArray().items.asObject())
        members.each {
            list.add(it)
        }

        new MapExt(m).tap {
            put('teamId', id);
            put('name', name);
            put('members', list)
        }
    }

    static MapExt project(DslObject m, String code, String name, Object budget, List<MapExt> teams) {
        ListExt<MapExt> list = new ListExt<MapExt>(m.selectOne('teams').asArray().items.asObject())
        teams.each {
            list.add(it)
        }

        new MapExt(m).tap {
            put('code', code);
            put('name', name);
            put('budget', budget);
            put('teams', list)
        }
    }

    // ---------- oneOfNodesModel (DslTestModels) value builders ----------

    /** PERSON arm node of DslTestModels.oneOfNodesModel(): kind/id + identity payload. */
    static MapExt personNode(DslObject personArm, String id, String firstName, String lastName) {
        new MapExt(personArm).tap {
            put('kind', 'person')
            put('id', id)
            put('firstName', firstName)
            put('lastName', lastName)
        }
    }

    /** ORG arm node: kind/id + company payload; optional extras (rating, address) added by the caller. */
    static MapExt orgNode(DslObject orgArm, String id, String companyName) {
        new MapExt(orgArm).tap {
            put('kind', 'org')
            put('id', id)
            put('companyName', companyName)
        }
    }

    /** NESTED 'address' object meta of the org arm - put the built value on the org node as 'address'. */
    static DslObject orgAddressMeta(DslObject orgArm) {
        ((DslObject) orgArm.selectOne('address')).asObject()
    }

    static MapExt address(DslObject addressMeta, String street, String city) {
        of(addressMeta, [street: street, city: city] as Map<String, Object>)
    }

    /** Root MapExt over DslTestModels.oneOfNodesModel() with a MIXED list of person/org nodes. */
    static MapExt oneOfNodesRoot(DslTestModels.OneOfNodesMeta oneOf, List<MapExt> nodes) {
        ListExt<MapExt> list = newList(oneOf.nodesItems)
        nodes.each {
            list.add(it)
        }

        new MapExt(oneOf.root).tap {
            put('code', 'P1')
            put('nodes', list)
        }
    }
}
