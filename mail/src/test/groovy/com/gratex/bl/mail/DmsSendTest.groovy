package com.gratex.bl.mail

import com.gratex.bl.dms.fs.FsDms
import groovy.transform.CompileStatic
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll

@CompileStatic
class DmsSendTest {

    static FsDms dms

    // @Test
    void test01(){
        File f = new File('.')
        for(def x in f.listFiles()){
            if(x.isFile()){
                f = x
                break
            }
        }

        // dms id
        def fId = new FileInputStream(f).withCloseable { is ->
            dms.write(f.getName(), is)
        }.fileId()

/*        // dms attachment sender
        def ses = new DmsSendSession(TestSession.session(), dms)

        def msg = new SendMailDms()
        msg.subject = 'hello message'

        msg.setHtml('<html><body>a<b>b</b>c</body></html>')

        ses.send(msg, [fId])*/

    }

    static File rf

    @BeforeAll
    static void setUp(){
        def f = new File('.').absoluteFile.parentFile
        rf = new File(f, 'testData')
        delete(rf); rf.mkdir()

        dms = new FsDms(rf.toPath(), [], 0, null)
    }

    @AfterAll
    static void clean(){
        delete(rf)
    }

    static def delete(File f){
        if(f.isDirectory()) for(i in f.listFiles()) delete(i)
        f.delete()
    }

}
