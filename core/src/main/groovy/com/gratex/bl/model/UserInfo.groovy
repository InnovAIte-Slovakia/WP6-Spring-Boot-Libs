package com.gratex.bl.model

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.security.UserRoleRepository
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import java.time.ZoneId

import static com.gratex.bl.dsl.DslFactory.*

/**
 * Base class
 */
@Component
@CompileStatic
class UserInfo extends EntityModel {

    @Autowired
    CoreEntity coreEntity

    @Autowired
    HistoryInterface historyInterface

    @Autowired
    //@Lazy
    UserRoleRepository userRoleRepository

    @Autowired
    EventInterface eventInterface

    @Autowired
    ApplicationEnvironment applicationEnvironment

    @Override
    def init() {

        from(coreEntity.model, eventInterface.model, historyInterface.model, object([
                login      : string().required().minLength(5).applicationCheckUnique()
                        .inputRule('toLowerCase', ctx ->
                                ctx.value = ((String) ctx.value).toLowerCase()
                        ),
                external   : bool(),
                language   : string()
                        .inputValidation('allowedLanguage', ctx -> {
                            String languageId = (String) ctx.value
                            if (!applicationEnvironment.allowedLanguageIds.contains(languageId))
                                ctx.error(ValidationExceptions.LANGUAGE_NOT_ALLOWED, languageId, applicationEnvironment.allowedLanguageIds)
                        }),
                locale     : string()
                        .inputValidation('forLanguageTag', ctx -> java.util.Locale.forLanguageTag((String) ctx.value)),
                timeZone   : string()
                        .inputValidation('allowedZone', ctx -> ZoneId.of((String) ctx.value)),
                roles      : array(string().ref(userRoleRepository)),
                tenants    : array(string()),
                email      : string().format('email'),
                newPassword: string().persistent(false)
        ]).initRule('generateId', ctx -> {
            Map map = (Map) ctx.value
            if (!map.code) {
                String usrSeq = ctx.repository.getNextSequence('%05d')
                int rn = new Random().nextInt(95324) * 11 + 7
                map.code = String.format('USR-%06d%s', rn, usrSeq)
            }
        }))

    }

}
