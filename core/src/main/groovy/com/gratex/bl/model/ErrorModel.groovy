package com.gratex.bl.model

import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class ErrorModel extends EntityModel {

    @Override
    def init() {

        object([
                code      : string().name('Error code').description("Error internal code"),
                caller    : string().maxLength(2048).name('Caller').description("Caller identification"),
                messages  : array(string().maxLength(8192))
                        .name('Error messages')
                        .description("All messages extracted from exception chain"),
                params    : array(string()).name('Error parameters').description("Parameters of exception"),
                hints     : object(null).name('Free error hints')
                        .description('Free error hints')
                        .additionalProperties(),
                stackTrace: string().internal().maxLength(32768)
                        .name('Error stack trace')
                        .description("Error stack trace recorded from exception")
        ]).skipHistory().calculated().framework().generateJavaClass(false)
                .name('Error description')
                .description("When non empty entity is in inconsistent state. Possible causes are model changed, referential integrity broken, ...")

    }
}
