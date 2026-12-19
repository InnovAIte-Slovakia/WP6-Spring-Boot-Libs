package com.gratex.bl.httpreport.model

import com.gratex.bl.events.AkkaQuartzService
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.CoreEntityRepositoryExtension
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@CompileStatic
@Component
class HttpReportRequestRepositoryExtension extends CoreEntityRepositoryExtension{

    @Autowired AkkaQuartzService akkaQuartzService

    @Override
    void onDataChanged (EntityRepository.PersistAction action, MapExt entity){
        if ( action == EntityRepository.PersistAction.create ){
            akkaQuartzService.runAsync( 'httpReportExecution' )
        }
    }

}
