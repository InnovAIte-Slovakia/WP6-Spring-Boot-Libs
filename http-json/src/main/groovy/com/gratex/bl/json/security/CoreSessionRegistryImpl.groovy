package com.gratex.bl.json.security
/*

@CompileStatic
class CoreSessionRegistryImpl extends SessionRegistryImpl{

    final List<String> urls

    CoreSessionRegistryImpl(String refreshIgnore) {
        urls = refreshIgnore == null || refreshIgnore.trim().isEmpty() ? null : refreshIgnore.split(',').toList()
    }

    @Override
    void refreshLastRequest(String sessionId) {
        ServletRequestAttributes requestAttributes = (ServletRequestAttributes)RequestContextHolder.getRequestAttributes()
        if(urls != null && requestAttributes != null){
            def req = requestAttributes.getRequest()
            def url = req.getRequestURI()
            for(r in urls) if(url.matches(r)) return
        }
        super.refreshLastRequest(sessionId)
    }
}
*/
