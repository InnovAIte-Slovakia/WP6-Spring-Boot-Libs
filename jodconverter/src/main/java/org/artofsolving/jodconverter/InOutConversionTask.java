package org.artofsolving.jodconverter;

import com.sun.star.beans.PropertyValue;
import com.sun.star.frame.XComponentLoader;
import com.sun.star.frame.XStorable;
import com.sun.star.lang.XComponent;
import com.sun.star.lib.uno.adapter.ByteArrayToXInputStreamAdapter;
import com.sun.star.lib.uno.adapter.InputStreamToXInputStreamAdapter;
import com.sun.star.lib.uno.adapter.OutputStreamToXOutputStreamAdapter;
import com.sun.star.uno.UnoRuntime;
import com.sun.star.util.CloseVetoException;
import org.apache.commons.io.IOUtils;
import org.artofsolving.jodconverter.document.DocumentFamily;
import org.artofsolving.jodconverter.document.DocumentFormat;
import org.artofsolving.jodconverter.office.OfficeContext;
import org.artofsolving.jodconverter.office.OfficeException;
import org.artofsolving.jodconverter.office.OfficeTask;
import com.sun.star.util.XCloseable;

import java.io.InputStream;
import java.io.OutputStream;

import static org.artofsolving.jodconverter.office.OfficeUtils.SERVICE_DESKTOP;
import static org.artofsolving.jodconverter.office.OfficeUtils.cast;

public class InOutConversionTask implements OfficeTask {

    DocumentFormat inputFormat;
    DocumentFormat outputFormat;

    InputStream inputFile;
    OutputStream outputFile;

    public InOutConversionTask(DocumentFormat inputFormat, DocumentFormat outputFormat, InputStream inputFile, OutputStream outputFile) {
        this.inputFormat = inputFormat;
        this.outputFormat = outputFormat;
        this.inputFile = inputFile;
        this.outputFile = outputFile;
    }

    @Override
    public void execute(OfficeContext context) throws OfficeException {
        try {
            XComponentLoader xComponentLoader = cast(XComponentLoader.class, context.getService(SERVICE_DESKTOP));

            PropertyValue[] conversionProperties = new PropertyValue[2];
            conversionProperties[0] = new PropertyValue();
            conversionProperties[1] = new PropertyValue();

            conversionProperties[0].Name = "InputStream";
            conversionProperties[0].Value = new ByteArrayToXInputStreamAdapter(IOUtils.toByteArray(inputFile));
            conversionProperties[1].Name = "Hidden";
            conversionProperties[1].Value = Boolean.TRUE;

            XComponent document = xComponentLoader.loadComponentFromURL("private:stream", "_blank", 0, conversionProperties);
            try {
                DocumentFamily family = OfficeDocumentUtils.getDocumentFamily(document);

                conversionProperties[0].Name = "OutputStream";
                conversionProperties[0].Value = new OutputStreamToXOutputStreamAdapter(outputFile);
                conversionProperties[1].Name = "FilterName";
                conversionProperties[1].Value = outputFormat.getStoreProperties(family).get("FilterName"); // "writer_pdf_Export";

                XStorable xstorable = (XStorable) UnoRuntime.queryInterface(XStorable.class, document);
                xstorable.storeToURL("private:stream", conversionProperties);
            }finally {
                if(document != null) {
                    XCloseable closeable = cast(XCloseable.class, document);
                    if (closeable != null) {
                        try {
                            closeable.close(true);
                        } catch (CloseVetoException closeVetoException) {
                            // whoever raised the veto should close the document
                        }
                    } else {
                        document.dispose();
                    }
                }
            }

        }catch (Exception exc){
            throw new RuntimeException(exc);
        }

    }

}
