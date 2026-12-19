package com.gratex.bl.mail.send

import com.gratex.bl.interfaces.persistence.dms.FileStorageService
import groovy.transform.CompileStatic
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.select.Elements

import javax.activation.DataHandler
import javax.activation.DataSource
import javax.activation.URLDataSource
import javax.mail.internet.MimeBodyPart
import javax.mail.internet.MimeMultipart
import javax.mail.util.ByteArrayDataSource

@CompileStatic
class HtmlPart {

    Document doc
    Elements imgs

    HtmlPart(String html){
        doc = Jsoup.parse(html)
        imgs = doc.getElementsByTag("img")
    }

    boolean isMultipart(){
        imgs.size() > 0
    }

    MimeMultipart multipart(FileStorageService fileStorageService){
        MimeMultipart mp = new MimeMultipart('related')

        String uid = UUID.randomUUID().toString().replace('-', '')
        int uidNum = 0

        List<MimeBodyPart> att = new ArrayList<>()

        for (Element img : imgs) {
            uidNum ++
            String src = img.attr("src")

            DataSource s = null

            if(src.startsWith('cid:')) {
                continue

            }else if(src.toLowerCase().startsWith("data:image/")) { // "data:image/"+nm+";base64,"+b64
                int ind0 = src.indexOf('/')
                int ind1 = src.indexOf(';', ind0)
                int ind2 = src.indexOf(',', ind1)

                String iTpe = src.substring(ind0+1, ind1)
                String tpe = src.substring(ind1+1, ind2)
                if(tpe.equalsIgnoreCase("base64")){
                    byte[] data = Base64.decoder.decode(src.substring(ind2+1))
                    if(iTpe.isEmpty()) iTpe = "jpg"

                    s = new ByteArrayDataSource(data, "image/"+iTpe+"; name=\"image"+uidNum+uid+"."+iTpe+"\"")
                }

            }else if(src.startsWith('dmsId:')) { // <img src="dmsId:123"
                def id = src.substring('dmsId:'.length())
                def fi = fileStorageService.readFileInfo(id)
                def os = new ByteArrayOutputStream()
                fileStorageService.read(id){ os << it }
                s = new ByteArrayDataSource(os.toByteArray(), fi.contentType())
            }else if(src.startsWith('resource:')) { // <img src="resource:/logo.jpg"
                s = new URLDataSource(HtmlPart.getResource(src.substring('resource:'.length())))
            }else{
                s = new URLDataSource(new URL(src))
            }

            if(s == null) throw new RuntimeException('unable get DataSource for '+src)

            MimeBodyPart bp = new MimeBodyPart()
            att.add(bp)

            bp.setDataHandler(new DataHandler(s))
            bp.setHeader("Content-ID", "<image" + uidNum+uid + "@C>")

            String tpe = null
            String ct = s.getContentType()
            if(ct != null && ct.toLowerCase().startsWith("image/")) { // image/jpeg;charset=UTF-8
                int ind1 = ct.indexOf('/')
                int ind2 = ct.indexOf(';')
                if(ind1 > 0 && ind2 > 0) tpe = ct.substring(ind1+1, ind2)
            }

            if(tpe != null) bp.setDisposition("inline; filename=\"image"+uidNum+"."+tpe+"\"")
            else bp.setDisposition("inline")

            img.attr("src", "cid:image" + uidNum+uid  + "@C")

        }

        MimeBodyPart htmlPart = new MimeBodyPart()
        htmlPart.setContent(doc.html(), 'text/html; charset=utf-8')
        mp.addBodyPart(htmlPart)

        for (MimeBodyPart x : att) mp.addBodyPart(x)

        mp
    }

}
