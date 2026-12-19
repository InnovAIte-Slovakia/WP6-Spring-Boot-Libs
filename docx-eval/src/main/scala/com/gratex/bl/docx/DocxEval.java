package com.gratex.bl.docx;

import com.gratex.bl.docx.zip.ReplaceEntry;
import org.docx4j.TraversalUtil;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.docx4j.openpackaging.parts.WordprocessingML.FooterPart;
import org.docx4j.openpackaging.parts.WordprocessingML.HeaderPart;
import org.docx4j.openpackaging.parts.relationships.Namespaces;
import org.docx4j.openpackaging.parts.relationships.RelationshipsPart;
import org.docx4j.relationships.Relationship;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class DocxEval {
    static final Logger logger = LoggerFactory.getLogger(DocxEval.class);

    private final Map<String, Object> binding;

    public DocxEval(Map<String, Object> variables) {
        if(variables == null) throw new NullPointerException("variables is null");
        this.binding = variables;
    }

    public DocxEval() {
        this.binding = new HashMap<>(0);
    }

    private boolean removePlaceHolder = false;

    public boolean isRemovePlaceHolder() {
        return removePlaceHolder;
    }

    public DocxEval removePlaceHolder(){
        removePlaceHolder = true;
        return this;
    }

    DocxValueFormater docxValueFormater = new DocxValueFormater() {
        @Override
        public String toString(Object o) {
            return o == null ? "" : o.toString();
        }
    };

    public DocxEval valueFormater(DocxValueFormater f){
        docxValueFormater = f;
        return this;
    }

    /** return fn.apply(...);
     *
     * use in docx: load('other.docx')
     *
     * sample implementation:
     *
     * try(FileInputStream in = new FileInputStream("some/"+nm)) {
     *     return fn.apply(in);
     * }catch (Exception exc){
     *     throw new RuntimeException(exc);
     * }
     */
    public <T> T resource(String nm, Function<InputStream,T> fn){
        throw new UnsupportedOperationException();
    }

    public void call(InputStream in, Map<String, Object> data , OutputStream out) {
        if(in == null) throw new IllegalArgumentException("InputStream is null");
        if(out == null) throw new IllegalArgumentException("OutputStream is null");

        ReplaceEntry re = ReplaceEntry.apply(in, data, this);
        in = re.in();

        try {
            WordprocessingMLPackage doc = WordprocessingMLPackage.load(in);
            Merge m = new Merge(this, doc);
            RelationshipsPart rp = doc.getMainDocumentPart().getRelationshipsPart();
            for (Relationship r : rp.getRelationships().getRelationship()) {
                if(r.getType().equals(Namespaces.HEADER)){
                    HeaderPart hp = ((HeaderPart) rp.getPart(r));
                    new TraversalUtil(hp.getContent(), new Visitor(m, binding, data));
                    if(isRemovePlaceHolder()){
                        RemoveSdt rstd = new RemoveSdt();
                        new TraversalUtil(hp.getContent(), rstd);
                        rstd.apply();
                    }
                } else if(r.getType().equals(Namespaces.FOOTER)){
                    FooterPart fp = ((FooterPart) rp.getPart(r));
                    new TraversalUtil(fp.getContent(), new Visitor(m, binding, data));
                    if(isRemovePlaceHolder()){
                        RemoveSdt rstd = new RemoveSdt();
                        new TraversalUtil(fp.getContent(), rstd);
                        rstd.apply();
                    }
                }
            }
            new TraversalUtil(doc.getMainDocumentPart().getContent(), new Visitor(m, binding, data));
            m.merge();
            if(isRemovePlaceHolder()){
                RemoveSdt r = new RemoveSdt();
                new TraversalUtil(doc.getMainDocumentPart().getContent(), r);
                r.apply();
            }
            doc.save(out);
        }catch (Exception exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }finally {
            try { in.close();
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            }
            try { out.close();
            } catch (IOException e) {
                logger.error(e.getMessage(), e);
            }
            re.close();
        }
    }

}
