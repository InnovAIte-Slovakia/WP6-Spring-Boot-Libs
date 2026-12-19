// Modified by AI Kilo Code, used model google/claude-sonnet-5-5: structure is DslActivities
package com.gratex.bl.model

import com.gratex.bl.dsl.DslActivities
import groovy.transform.CompileStatic
import org.springframework.util.Assert

/**
 * provides collection of activities with security token definitions or children activities
 * init() returns {@link DslActivities}, each activity ({@link com.gratex.bl.dsl.DslActivity}) contains
 *
 * code - unique activity code
 * tokens - collection of token ids activity allows
 * roles - roles activity is directly assigned to
 * activities - collection of children activities parent activity contains
 *
 * This list is processed and transformed for fast usage in enum cache
 */
@CompileStatic
abstract class ActivityModel extends MetaInfoModel {

    DslActivities dslActivities

    @Override
    void afterPropertiesSet() {
        super.afterPropertiesSet()

        Assert.isTrue(structure instanceof DslActivities,
                "init() of ${getClass().name} must return DslActivities, but returned: ${structure?.getClass()?.name}")
        dslActivities = (DslActivities) structure
        dslActivities.build()
    }
}
