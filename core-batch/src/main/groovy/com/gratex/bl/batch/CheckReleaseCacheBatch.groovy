package com.gratex.bl.batch


import com.gratex.bl.interfaces.cache.release.ReleaseCacheEventHandler
import com.gratex.bl.interfaces.persistence.RegistryService
import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@CompileStatic
class CheckReleaseCacheBatch extends BatchProcessor implements InitializingBean {

	public static final String RELEASE_CODETABLES_CACHE = "releaseCodeTablesCache"

	@Autowired
	private RegistryService registryService

	@Autowired
	private List<ReleaseCacheEventHandler> releaseCacheEventHandlers

	@Override
	void afterPropertiesSet() throws Exception {
		cronService.add(beanName, "0 0/1 * * * ?", this)
	}

	@Override
	void execute(Map context) {

		if (registryService.getBoolean(RELEASE_CODETABLES_CACHE)) {
			for (handler in releaseCacheEventHandlers)
				handler.releaseAll(System.currentTimeMillis())
			registryService.putBoolean(RELEASE_CODETABLES_CACHE, false)
		}

	}
}
