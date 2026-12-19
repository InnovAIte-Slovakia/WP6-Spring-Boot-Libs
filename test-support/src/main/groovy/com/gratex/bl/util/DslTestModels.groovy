// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslOneOf
import com.gratex.bl.interfaces.persistence.EntityRepository
import groovy.transform.CompileStatic

import static com.gratex.bl.dsl.DslFactory.*
import static org.mockito.Mockito.mock

/**
 * Shared DSL schema fixtures used by several test suites. Models are built with real DSL builders,
 * in the same style as production entity models - the {@code .ref(...)} dependency receives a
 * mocked EntityRepository.
 *
 * Every call creates FRESH models (no shared mutable state). The fixtures cover:
 *  1. the standard project -> teams -> members -> skills tree used by most tests (projectModel
 *     composes the internal team/member helpers; consumers reach the tree through the meta
 *     helpers teamMeta/memberMeta/skillMeta and the DslTestValues value builders)
 *  2. history / skipHistory variants
 *  3. DATABASE sub-collections (plain, recursive, object-interposed)
 *  4. oneOf arrays and oneOf object properties, plus numeric, composite and degenerate arrays
 *
 * Fixtures used only by a single test suite live locally in that suite; this class keeps only
 * what several suites reuse.
 */
@CompileStatic
class DslTestModels {

    // ---------- section 1: standard project tree ----------

    // mocked only because .ref() stores it - the repository is never queried
    private static EntityRepository repo() {
        mock(EntityRepository)
    }

    static DslObject skillModel() {
        object([
                skillId: string().itemId(),
                level  : int32(),
                rating : decimal(),
        ]).build()
    }

    private static DslObject memberModel() {
        object([
                userId     : string().itemId(),
                name       : string(),
                active     : bool(),
                homeCompany: string().ref(repo()),          // dependency example
                skills     : array(skillModel()),
        ]).build()
    }

    private static DslObject teamModel() {
        object([
                teamId : string().itemId(),
                name   : string(),
                members: array(memberModel()),
        ]).build()
    }

    static DslObject projectModel() {
        from(object([
                code    : string().entityId(),
                name    : string(),
                budget  : decimal(),
                customer: string().ref(repo()).required(),  // dependency example
                teams   : array(teamModel()),
        ])).json(false).build()                             // build() realizes itemId/entityId
    }

    /** Item model of the 'teams' array property. */
    static DslObject teamMeta(DslObject projectMeta) {
        arrayItem(projectMeta, 'teams')
    }

    static DslObject memberMeta(DslObject teamMeta) {
        arrayItem(teamMeta, 'members')
    }

    static DslObject skillMeta(DslObject memberMeta) {
        arrayItem(memberMeta, 'skills')
    }

    // ---------- section 2: special scenario models ----------

    /** HISTORY fixture: 'frozen' is a skipHistory PROPERTY, 'details' a skipHistory OBJECT. */
    static DslObject skipHistoryModel() {
        from(object([
                code   : string().entityId(),
                mutable: string(),
                frozen : string().skipHistory(),
                details: object([
                        id  : string().itemId(),
                        note: string(),
                ]).skipHistory(),
        ])).json(false).build()
    }

    /** Whole-ENTITY model flagged skipHistory at the root (object-flag check at the root). */
    static DslObject skipHistoryEntityModel() {
        from(object([
                code: string().entityId(),
                name: string(),
        ]).skipHistory()).json(false).build()
    }

    /** Root whose 'rows' array items have a COMPOSITE itemId (code + role). */
    static DslObject multiIdModel() {
        from(object([
                code: string().entityId(),
                rows: array(object([
                        code: string().itemId(),
                        role: string().itemId(),
                        text: string(),
                ])),
        ])).json(false).build()
    }

    static DslObject rowsMeta(DslObject parentMeta) {
        arrayItem(parentMeta, 'rows')
    }

    /** Handle for a oneOf array model; hands out the polymorphic arms without DSL casting. */
    static class OneOfNodesMeta {
        DslObject root
        DslOneOf nodesItems     // items meta of the 'nodes' array - passed directly to ListExt
        DslObject person        // 'person' arm, discriminator 'kind'
        DslObject org           // 'org' arm, discriminator 'kind'
    }

    /** Polymorphic (oneOf) 'nodes' array with DISJOINT person/org arms - only 'kind' and 'id' are shared, so wrong-arm selection is visible in the resulting value. Org arm carries a nested 'address'. */
    static OneOfNodesMeta oneOfNodesModel() {
        DslObject root = from(object([
                code : string().entityId(),
                name : string(),
                nodes: array(oneOf([
                        object([
                                kind     : string().oneOfId(['person']).required(),
                                id       : string().itemId(),
                                firstName: string(),
                                lastName : string(),
                                email    : string(),        // optional - 'modelled but absent' scenarios
                                signatory: bool(),          // payload type the org arm does NOT have
                        ]),
                        object([
                                kind       : string().oneOfId(['org']).required(),
                                id         : string().itemId(),
                                companyName: string(),
                                vatId      : string(),      // optional - 'modelled but absent' scenarios
                                rating     : decimal(),     // payload type the person arm does NOT have
                                address    : object([       // nested object inside ONE arm
                                                            street: string(),
                                                            city  : string(),
                                ]),
                        ]),
                ])),
        ])).json(false).build()

        DslOneOf nodesItems = (DslOneOf) ((DslArray) root.selectOne('nodes')).items
        new OneOfNodesMeta(
                root: root,
                nodesItems: nodesItems,
                person: itemsArm(nodesItems, 'person'),
                org: itemsArm(nodesItems, 'org'))
    }

    private static DslObject itemsArm(DslOneOf nodesItems, String kind) {
        (DslObject) nodesItems.types.find { DslObject arm -> arm.oneOfIdProperty.enumValues.contains(kind) }
    }

    /** Root with a scalar (simple-type) array 'tags'. */
    static DslObject simpleArrayModel() {
        from(object([
                code: string().entityId(),
                tags: array(string()),
        ])).json(false).build()
    }

    /** Handle for a oneOf OBJECT property model; hands out the polymorphic arms without DSL casting. */
    static class OneOfPetMeta {
        DslObject root
        DslOneOf pet        // 'pet' oneOf meta
        DslObject cat       // 'cat' arm, discriminator 'kind'
        DslObject dog       // 'dog' arm, discriminator 'kind'
    }

    /** Polymorphic (oneOf) OBJECT property 'pet' with disjoint cat/dog arms. */
    static OneOfPetMeta oneOfPetModel() {
        DslObject root = from(object([
                code: string().entityId(),
                pet : oneOf([
                        object([
                                kind : string().oneOfId(['cat']).required(),
                                lives: int32(),
                                color: string(),
                        ]),
                        object([
                                kind : string().oneOfId(['dog']).required(),
                                breed: string(),
                        ]),
                ]),
        ])).json(false).build()

        DslOneOf pet = (DslOneOf) root.selectOne('pet')
        new OneOfPetMeta(
                root: root,
                pet: pet,
                cat: itemsArm(pet, 'cat'),
                dog: itemsArm(pet, 'dog'))
    }


    /**
     * DATABASE mode fixture: nested 'details' object plus 'teams' array whose items are
     * sub-collection entities (stored in a separate collection, see PersistenceContext).
     */
    static DslObject dbProjectModel() {
        from(object([
                code   : string().entityId(),
                name   : string(),
                details: object([
                        id  : string().itemId(),
                        note: string(),
                ]),
                teams  : array(object([
                        teamId: string().itemId(),
                        name  : string(),
                        status: string(),                       // optional prop - used for "modelled but absent" scenarios
                ]).sub(collection('teamSub'))),
        ])).json(false).build()
    }

    static DslObject dbTeamMeta(DslObject root) {
        arrayItem(root, 'teams')
    }

    static DslObject dbDetailsMeta(DslObject root) {
        ((DslObject) root.selectOne('details')).asObject()
    }

    /**
     * Recursive sub-collection fixture: teams is a sub-collection whose items are sub-collection
     * entities and CONTAIN a nested sub-collection 'checkpoints'. build() propagates the innermost
     * sub-collection name upward (refreshRecursiveFlags), so the team meta reports
     * hasRecursiveSubCollection() == true ('teamSub' vs inherited 'checkpointSub') - the trigger
     * for recursive sub-collection insert/extraction.
     * 'projectRef' / 'teamId' are parent-FK properties (parentIdProperties) consumed by applyParentFk.
     */
    static DslObject dbRecursiveModel() {
        from(object([
                code : string().entityId(),
                name : string(),
                teams: array(object([
                        teamId     : string().itemId(),
                        name       : string(),
                        projectRef : string().parentRef(),          // FK to the owning entity, set by applyParentFk
                        checkpoints: array(object([
                                checkpointId: string().itemId(),
                                teamId      : string().parentRef(), // FK to the owning team
                                note        : string(),
                        ]).sub(collection('checkpointSub'))),
                ]).sub(collection('teamSub'))),
        ])).json(false).build()
    }

    static DslObject dbRecursiveTeamMeta(DslObject root) {
        arrayItem(root, 'teams')
    }

    static DslObject dbRecursiveCheckpointMeta(DslObject teamMeta) {
        arrayItem(teamMeta, 'checkpoints')
    }

    /** Root whose 'entries' array ITEM objects are marked skipHistory (flag on the item model, not the array). */
    static DslObject historySkippedItemsModel() {
        from(object([
                code   : string().entityId(),
                entries: array(object([
                        entryId: string().itemId(),
                        text   : string(),
                ]).skipHistory()),
        ])).json(false).build()
    }

    static DslObject historySkippedItemMeta(DslObject root) {
        arrayItem(root, 'entries')
    }

    /** Root whose 'teams' ARRAY PROPERTY is marked skipHistory (property-level flag on the array itself). */
    static DslObject historySkippedArrayPropModel() {
        from(object([
                code : string().entityId(),
                teams: array(object([
                        teamId: string().itemId(),
                        name  : string(),
                ])).skipHistory(),
        ])).json(false).build()
    }

    static DslObject historyArrayPropTeamMeta(DslObject root) {
        arrayItem(root, 'teams')
    }

    /** Root whose 'rows' object array has NO itemId properties at all (degenerate array model). */
    static DslObject plainRowsModel() {
        from(object([
                code: string().entityId(),
                rows: array(object([
                        text: string(),
                ])),
        ])).json(false).build()
    }

    static DslObject plainRowsItemMeta(DslObject root) {
        arrayItem(root, 'rows')
    }

    /**
     * Numerically-keyed fixtures for MapPathResolver.path bracket selectors. Selector values travel
     * through ModelUtils.convertByProperty, which returns null for plain String -> String (and
     * Integer -> Int32) conversions, so ONLY numeric id models resolve selectors - string id
     * models (teams/rows) always yield a null lookup result.
     */

    /** Root whose 'nums' array items have a single numeric (int32) itemId. */
    static DslObject numSingleModel() {
        from(object([
                code: string().entityId(),
                nums: array(object([
                        numId: int32().itemId(),
                        label: string(),
                ])),
        ])).json(false).build()
    }

    static DslObject numRowsItemMeta(DslObject root) {
        arrayItem(root, 'nums')
    }

    /** Root whose 'nums' array items have a composite itemId of two LONG properties. */
    static DslObject numCompositeModel() {
        from(object([
                code: string().entityId(),
                nums: array(object([
                        x    : int64().itemId(),                    // DslType.Long - the converter's Integer->Long case
                        y    : int64().itemId(),
                        label: string(),
                ])),
        ])).json(false).build()
    }

    static DslObject numCompositeItemMeta(DslObject root) {
        arrayItem(root, 'nums')
    }

    /** Root whose 'nums' array items have a composite itemId of two INT32 properties. */
    static DslObject intCompositeModel() {
        from(object([
                code: string().entityId(),
                nums: array(object([
                        ci   : int32().itemId(),
                        cj   : int32().itemId(),
                        label: string(),
                ])),
        ])).json(false).build()
    }

    static DslObject intCompositeItemMeta(DslObject root) {
        arrayItem(root, 'nums')
    }

    /** Sub-entity FK fixture: the FK property 'fk' resolves its value from the parent key NAMED
     * 'customName' (parentIdName), falling back to parent[prop] and finally the parent entityId. */
    static DslObject namedFkModel() {
        from(object([
                customName: string(),
                id        : string().entityId(),
                items     : array(object([
                        fk  : string().parentRef().parentIdName('customName'),
                        note: string(),
                ])),
        ])).json(false).build()
    }

    static DslObject namedFkItemMeta(DslObject root) {
        arrayItem(root, 'items')
    }


    /**
     * Deep DATABASE fixture: teams are sub-collection entities carrying a plain 'settings' OBJECT,
     * which itself contains a 'seats' sub-collection. The settings object inherits the recursive
     * name ('seatSub') through build() while NOT being a sub-collection itself - the state required
     * to exercise recursiveInsertMap/recursiveInsertList extraction + clone branches.
     */
    static DslObject dbNestedSubModel() {
        from(object([
                code : string().entityId(),
                name : string(),
                teams: array(object([
                        teamId    : string().itemId(),
                        name      : string(),
                        projectRef: string().parentRef(),               // FK to the owning entity
                        settings  : object([
                                detail : string(),
                                teamRef: string().parentRef(),          // FK property toward the team
                                seats  : array(object([
                                        seatId: string().itemId(),
                                        row   : string().parentRef(),   // FK to the team (name mismatch is fine - getItemId fallback)
                                        label : string(),
                                ]).sub(collection('seatSub'))),
                        ]),
                ]).sub(collection('teamSub'))),
        ])).json(false).build()
    }

    static DslObject dbNestedTeamMeta(DslObject root) {
        arrayItem(root, 'teams')
    }

    static DslObject dbNestedSettingsMeta(DslObject teamMeta) {
        ((DslObject) teamMeta.selectOne('settings')).asObject()
    }

    static DslObject dbNestedSeatMeta(DslObject settingsMeta) {
        arrayItem(settingsMeta, 'seats')
    }

    private static DslObject arrayItem(DslObject parent, String arrayProp) {
        ((DslArray) parent.selectOne(arrayProp)).items.asObject()
    }
}
