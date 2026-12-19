package com.gratex.bl.monitoring

import com.gratex.bl.interfaces.events.TickListener
import com.gratex.bl.interfaces.monitoring.BeatService
import groovy.transform.CompileStatic

//import com.gratex.opentracing.TracerX

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@CompileStatic
class AkkaTickBeatListener implements TickListener {

    @Autowired(required = false)
    BeatService beatService

    @Override
    void tick(long time, boolean master) {
        if ( !master || !beatService)
            return

        beatService.beat("master-scheduler","gdf3-akka-system",90,"fatal")
    }
}
