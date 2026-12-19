package com.gratex.bl.model

import com.gratex.bl.interfaces.security.UserInfoRepository
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class RevisionModel extends EntityModel {

    @Autowired @Lazy
    UserInfoRepository userInfoRepository

    @Override
    def init() {

        object([
                created     : object([
                        date: dateTime().required().name('Date created').description("Date time of the record creation"),
                        user: string().name('User created') // required : true, TODO: allow anonymous write?
                                .description("User code who created the record")
                              .ref(reference(userInfoRepository).checkConstraint(false))
                ]).calculated().required().name('Created').description('Revision created data'),
                modified    : object([
                        date: dateTime().required().name('Date modified').description("Date time of the last update"),
                        user: string().name('User modified') // required : true, TODO: allow anonymous write?
                                .description("User code who lastly updated the record")
                                .ref(reference(userInfoRepository).checkConstraint(false))
                ]).calculated().required().name('Modified').description('Revision modified data'),
                transactionId: objectId().required().calculated().framework()
                        .name('Transaction generated id')
                        .description("Transaction ID that lately modified record"),
                revisionId  : objectId().required().revisionId().framework()
                        .name('Revision generated id')
                        .description("Revision ID that identifies latest version either changed by batch or WS client"),
                wsRevisionId: objectId().revisionId().framework()
                        .name('Revision generated id by WS call')
                        .description("Revision ID that identifies latest version changed by WS client"),
                caller      : string().maxLength(2048).calculated().framework()
                        .name('Caller identification')
                        .description("Caller identification, helps to find out source of change"),
                valid       : bool().required().calculated().framework()
                        .name('Record valid')
                        .description("Flag whether record is valid")
        ]).required().revisionId().skipHistory().framework().generateJavaClass(false)
                .name('Revision data')
                .description("System data about current record version")
    }
}
