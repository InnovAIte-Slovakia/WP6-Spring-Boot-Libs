package com.gratex.bl.json.security

import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.security.InsufficientPrivileges
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component

/**
 * sets tenant after login automatically if there is only one tenant allowed for user
 * register manually in ApplicationContext as this feature is optional
 *
 */
@CompileStatic
@Component
class UserCheckAfterLogin implements AfterLogin {
    final static Logger logger = LoggerFactory.getLogger(UserCheckAfterLogin.class)

    @Autowired
    private UserInfoRepository userInfoRepository

    @Autowired
    InsufficientPrivileges insufficientPrivileges

    void check() {
        Authentication authentication = SecurityContextHolder.getContext().authentication

        //for public controllers skip user check
        if ( authentication == null || authentication instanceof AnonymousAuthenticationToken)
            return

        TransactionContext ctx = userInfoRepository.tctx()

        String userCode = ctx.currentUser

        if (userCode == null) {
            def msg = "Current user is authenticated but missing in database. User code: $userCode, user login: ${ctx.currentLogin}"
            logger.error(msg)
            throw new FrameworkException(ApplicationExceptions.INSUFFICIENT_PRIVILEGES,
                    insufficientPrivileges.addHints(['reason': msg]), null)
        }

        MapExt user = ctx.getCurrentUserInfo()
        if ( !userInfoRepository.authorizeUser(user) )
            throw new FrameworkException( ApplicationExceptions.INSUFFICIENT_PRIVILEGES ,
                    insufficientPrivileges.addHints(['reason':"User is not authorized to work with application. User code: $userCode, user login: ${ctx.currentLogin}"]),null )

    }

    @Override
    void handle(HttpServletRequest req, HttpServletResponse res, Authentication auth) {
        check()
    }

}
