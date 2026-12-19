package com.gratex.bl.workflow.repository

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.repository.CoreEntityRepositoryExtension
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@CompileStatic
@Component
class TaskCategoryRepositoryExtension extends CoreEntityRepositoryExtension {

    @Autowired
    UserInfoRepository userInfoRepository

    @Override
    Bson securityFilter(TransactionContext tctx) {
        if ( tctx.currentUserInfo == null ) //batch user is exception from security
            return null

        Bson rolesFilter = Filters.in( 'roles', userInfoRepository.roles(tctx.currentUserInfo) )
        return rolesFilter
    }
}


