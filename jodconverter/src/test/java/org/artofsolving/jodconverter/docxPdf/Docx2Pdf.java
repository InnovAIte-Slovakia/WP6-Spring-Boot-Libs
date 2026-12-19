package org.artofsolving.jodconverter.docxPdf;

import org.artofsolving.jodconverter.OfficeDocumentConverter;
import org.artofsolving.jodconverter.document.DefaultDocumentFormatRegistry;
import org.artofsolving.jodconverter.office.DefaultOfficeManagerConfiguration;
import org.artofsolving.jodconverter.office.OfficeManager;
import org.junit.jupiter.api.Test;

import java.io.FileInputStream;
import java.io.FileOutputStream;

public class Docx2Pdf {

	@Test
	public void test() throws Exception{
		DefaultOfficeManagerConfiguration configuration = new DefaultOfficeManagerConfiguration();
		//configuration.setOfficeHome("c:\\Program Files\\LibreOffice 5\\");

		DefaultDocumentFormatRegistry registry = new DefaultDocumentFormatRegistry();
		
		OfficeManager officeManager = configuration.buildOfficeManager();
		try {
			officeManager.start();
			OfficeDocumentConverter converter = new OfficeDocumentConverter(officeManager, registry);

			converter.convert(new FileInputStream("src/test/resources/docxPdf/doc1.docx"),
					new FileOutputStream("tmp/a.pdf"), "docx", "pdf");
		}finally {
			officeManager.stop();
		}

	}

}
