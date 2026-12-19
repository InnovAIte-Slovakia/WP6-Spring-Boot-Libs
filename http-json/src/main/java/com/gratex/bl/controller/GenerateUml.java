package com.gratex.bl.controller;

//import com.gratex.bl.generator.PlantUmlGenerator;
//import net.sourceforge.plantuml.FileFormat;
//import net.sourceforge.plantuml.FileFormatOption;
//import net.sourceforge.plantuml.SourceStringReader;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

public class GenerateUml {

    public static void generate(String nm, Map model, HttpServletResponse res) throws IOException{
        /*        Map src = PlantUmlGenerator.generateModel("model" , model);

        res.setHeader("Content-Type", "image/svg+xml");
        res.setHeader("Content-Disposition", "inline; filename="+nm+".svg");

        SourceStringReader ssr = new SourceStringReader(src);
        ssr.generateImage(res.getOutputStream(), new FileFormatOption(FileFormat.SVG));*/
    }

}
