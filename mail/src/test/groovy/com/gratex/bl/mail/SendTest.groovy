package com.gratex.bl.mail

import com.gratex.bl.mail.send.SendMailDms
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

@CompileStatic
class SendTest {

    @Test
    void test01(){

    }

    void test02(){
        def ses = TestSession.session()

        def src = xmlEscapeText('abc')

        def data = "idea.png".getBytes()
        def b64 = java.util.Base64.encoder.encodeToString(data)

        def msg = new SendMailDms()
        msg.subject = 'Base64 img test'

        msg.setHtml("""
            <html>
                <body>
                    <img src="data:image/png;base64,$b64" />
                    <pre>$src</pre>
                </body>
            </html>
        """)
        //TODO: fix unit test
        /* msg.attachment(new SendAttachment().name('SendTest.groovy').contentType('text/groovy').inputStream{
            File f = new File('src/test/groovy/com/gratex/bl/mail/SendTest.groovy')
            new FileInputStream(f)
        }) */

//        msg.send(ses, null)
    }

    String xmlEscapeText(String t) {
        StringBuilder sb = new StringBuilder()
        for(int i = 0; i < t.length(); i++){
            char c = t.charAt(i)
            switch(c){
                case '<': sb.append("&lt;"); break
                case '>': sb.append("&gt;"); break
                case '\"': sb.append("&quot;"); break
                case '&': sb.append("&amp;"); break
                case '\'': sb.append("&apos;"); break
                default:
                    if(c>0x7e) {
                        sb.append("&#"+((int)c)+";")
                    }else
                        sb.append(c)
            }
        }
        return sb.toString()
    }

}
