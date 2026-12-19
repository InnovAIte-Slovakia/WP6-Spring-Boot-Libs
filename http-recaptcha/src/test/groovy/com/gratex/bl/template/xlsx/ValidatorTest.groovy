package com.gratex.bl.template.xlsx

import com.gratex.bl.http.Http5Client
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

@CompileStatic
class ValidatorTest {

    @Test
    void test(){
        ReCaptchaValidator v = new ReCaptchaValidator()
        v.client = new Http5Client()

        v.proxyServer = '127.0.0.1:8080'
        v.secretKey = '123'

        //v.isReCaptchaValid('abc')
    }

}
