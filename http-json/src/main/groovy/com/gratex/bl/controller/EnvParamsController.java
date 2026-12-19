package com.gratex.bl.controller;

import com.gratex.bl.interfaces.security.PermissionService;
import com.gratex.bl.model.SecurityModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Controller
@RequestMapping(value = "/env/")
public class EnvParamsController {

    @Autowired
    PermissionService permissionService;

    @ResponseBody
    @GetMapping(value = "/params", produces = MediaType.APPLICATION_JSON_VALUE)
    public Object info() {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString());

        Map m = new HashMap<>();
        m.put("env", System.getenv());

        Map props = new HashMap<>();
        m.put("props", props);

        Properties var = System.getProperties();
        Enumeration en = var.propertyNames();
        while (en.hasMoreElements()){
            String p = en.nextElement().toString();
            props.put(p, var.get(p));
        }

        return m;
    }

}
