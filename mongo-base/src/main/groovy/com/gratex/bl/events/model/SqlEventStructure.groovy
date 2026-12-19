package com.gratex.bl.events.model

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.persistence.event.EventStructure
import com.gratex.bl.model.BaseEventStructure
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class SqlEventStructure extends BaseEventStructure implements EventStructure {

    @Override
    DslObject getStructure() {
        DslObject base = super.eventStructure()
        DslObject event = from ( base, object([
                eventId : objectId().required().entityId().itemId().generated()
                        .name('Event generated id')
                        .description("Event id generated automatically by framework."),
                entityId: string().createIndex().parentRef()
                        .name('Parent entity id')
                        .description("Parent entity id - foreign key."),
                ])).json(false).sub(collection('sql.event').global().lazyLoad())
                .beanPath('com.gratex.bl.events.model.EventModel').generateJavaClass(false)
        return event
    }

}
