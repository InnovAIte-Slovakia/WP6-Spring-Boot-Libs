package com.gratex.bl.model

import com.gratex.bl.interfaces.persistence.event.EventStructure
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class EventInterface extends EntityModel {

    @Autowired
    EventStructure eventStructure

    @Override
    def init() {

        object([
                _eventsBlocked: bool().calculated().framework(),
                _events       : array(eventStructure.structure.createIndex(
                        index('nextRetryTime', ['nextRetryTime', 'repository', 'blocked', 'disabled']))
                )    .internal()
                        .calculated()
                        .skipHistory()
                        .framework()
                        .maxItems(32768)
                //internal:true, // cannot be internal yet , FW must provide controller for getting events for tests.

        ])
    }
}
