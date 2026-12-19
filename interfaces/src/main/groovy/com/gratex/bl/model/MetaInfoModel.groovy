package com.gratex.bl.model


import com.gratex.bl.interfaces.doc.DocumentationModuleInfo
import org.springframework.beans.factory.BeanNameAware
import org.springframework.beans.factory.InitializingBean

abstract class MetaInfoModel implements InitializingBean, BeanNameAware, DocumentationModuleInfo {

    String beanName

    /**
     * Runtime documentation info about modularity
     * Technical doc can be generated with module filter
     */
    Set<String> modules

    /**
     * metadata structure
     * TODO: description of metadata format
     */
    Object structure

    @Override
    void afterPropertiesSet() {
        structure = init()
    }

    /**
     * override this method to provide metadata structure
     * @return metadata structure
     */
    abstract def init()
}
