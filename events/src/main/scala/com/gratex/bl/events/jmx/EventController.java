package com.gratex.bl.events.jmx;

import com.gratex.bl.discovery.Reset;
import com.gratex.bl.events.EventSystem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;

@RestController
@RequestMapping("/system/event")
public class EventController {

    @GetMapping(value = "/nodes", produces = MediaType.TEXT_PLAIN_VALUE)
    public String nodes() throws Exception{
        String ip = InetAddress.getLocalHost().getHostAddress();
        return ip+"\n"+ EventSystem.trace(EventSystem.state());
    }

    @GetMapping(value = "/queued", produces = MediaType.TEXT_PLAIN_VALUE)
    public String queued() throws Exception{
        String ip = InetAddress.getLocalHost().getHostAddress();
        return ip+"\n"+EventSystem.trace(EventSystem.queueMonitor());
    }

    @GetMapping(value = "/scheduler", produces = MediaType.TEXT_PLAIN_VALUE)
    public String scheduler() throws Exception{
        String ip = InetAddress.getLocalHost().getHostAddress();
        return ip+"\n"+ EventSystem.trace(EventSystem.scheduler());
    }

    @Autowired(required = false)
    Reset reset;

    @GetMapping(value = "/restart", produces = MediaType.TEXT_PLAIN_VALUE)
    public String restart() throws Exception{
        String ip = InetAddress.getLocalHost().getHostAddress();
        if(reset != null){
            reset.reset();
        }
        return ip;
    }

}
