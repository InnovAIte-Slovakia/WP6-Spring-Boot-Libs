package com.gratex.bl.security

import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

@CompileStatic
class CoreUserDetails implements UserDetails {

    /**
     * The role prefix that will be prepended to each role name
     */
    private String rolePrefix = "ROLE_"

    List<GrantedAuthority> authorities

    String password

    String username

    String code

    boolean accountNonExpired

    boolean accountNonLocked

    boolean credentialsNonExpired

    boolean enabled

    CoreUserDetails() {}

    CoreUserDetails initialize(MapExt userInfo, UserInfoRepository repository, UserDetails userDetails = null) {

        username = repository.login(userInfo)
        code = repository.entityId(userInfo)
        List<String> roles = repository.roles(userInfo)

        authorities = (List) ( roles ? roles.collect {
                new SimpleGrantedAuthority(rolePrefix + it)
        }:[] )

        if ( userDetails) {
            password = userDetails.password
            authorities.addAll( userDetails.authorities)
            accountNonExpired = userDetails.accountNonExpired
            accountNonLocked = userDetails.accountNonLocked
            credentialsNonExpired = userDetails.credentialsNonExpired
            enabled = userDetails.enabled

        } else {
            //default password for memory implementation.
            //ldap implementation will override this
            password = '{noop}changeit'

            accountNonExpired = true
            accountNonLocked = true
            credentialsNonExpired = true
            enabled = true
        }

        return this
    }

}
