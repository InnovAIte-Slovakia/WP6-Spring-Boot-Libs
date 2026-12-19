package com.gratex.bl.template.xlsx

import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string


/**
 * This is model used for public url when user forgets password
 * and service method sends mail to address associated with user
 * This method must be secured with captcha using custom header
 */
@Component
@CompileStatic
class ReCaptcha extends EntityModel {

    @Autowired ReCaptchaValidator reCaptchaValidator

    @Override
    def init() {
        object( [
                recaptcha:string().maxLength(4096).persistent(false)
                    .inputValidation( 'validateCaptcha' ,  rctx -> {
                        reCaptchaValidator.isReCaptchaValid((String)rctx.value)
                    } )
        ])

    }

}