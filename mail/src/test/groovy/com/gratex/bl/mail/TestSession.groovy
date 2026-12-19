package com.gratex.bl.mail

import groovy.transform.CompileStatic

import javax.mail.Authenticator
import javax.mail.PasswordAuthentication
import javax.mail.Session

@CompileStatic
class TestSession {

    static Session session(){
        final String username = "testuser"
        final String password = "changeit"

        Properties props = new Properties()
        props.put("mail.smtp.auth", "true")
        props.put("mail.smtp.starttls.enable", "true")
        props.put("mail.smtp.host", "mail.server.com")
        props.put("mail.smtp.port", "25")

        props.put("mail.debug", "true")
        props.put("mail.smtp.ssl.socketFactory.class", "com.gratex.bl.mail.ssl.DummySSLSocketFactory")

        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password)
                    }
                })

        session
    }

}
