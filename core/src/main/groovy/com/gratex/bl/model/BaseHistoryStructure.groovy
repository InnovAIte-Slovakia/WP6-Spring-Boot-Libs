package com.gratex.bl.model

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.security.UserInfoRepository
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class BaseHistoryStructure {

    @Autowired @Lazy
    UserInfoRepository userInfoRepository

    DslObject historyStructure () {
        object([
                entityId      : string().required().name('Entity Id').parentRef()
                        .description("Entity ID").createIndex(),
                dateFrom     : dateTime().required().name ('Date from')
                        .description("Date time of the version creation").createIndex(),
                dateTo       : dateTime().required().name ('Date to').createIndex()
                        .description("Date time when version was replaced with other version"),
                user         : string().ref(reference(userInfoRepository).checkConstraint(false))  // not required due to batch mode
                        .name('User Id')
                        .description("User Id who created the record").createIndex(),
                transactionId: objectId().required()
                        .name('Transaction Id')
                        .description("Transaction ID that lately modified record"),
                revisionId   : objectId().required().itemId().name ('Revision Id')
                        .description("Revision ID that identifies historical version"),
                eventId      : objectId().name('Event Id')
                        .description("Event ID that causes historical version if created by event processing. Used internally for de-duplication of event processing"),
                clientCallId : objectId().name('Client call Id')
                        .description("Client call id of request"),
                caller       : string().name('Caller Id')
                        .description("Caller identification "),
                diff         : object().name ('Json diff')
                        .additionalProperties()
                        .description("Version difference from next version stored as json"),
                deleted : bool().required().name('Deleted').description('Record was deleted')

        ]
        ).description("System data about version history record").name('Version history record')
                .revisionId()

    }
}
