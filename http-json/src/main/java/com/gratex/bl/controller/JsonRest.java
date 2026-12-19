package com.gratex.bl.controller;

import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.ApplicationExceptions;
import com.gratex.bl.interfaces.doc.DocumentationModuleInfo;
import com.gratex.bl.interfaces.service.CoreEntityOptions;
import com.gratex.bl.interfaces.service.GetOptions;
import com.gratex.bl.model.SecurityModel;
import com.gratex.bl.service.JsonService;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.util.Assert;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * Marker interfaces for Spring lookup
 */
public interface JsonRest<T extends JsonService> extends BeanNameAware, DocumentationModuleInfo {


    /**
     * configurable string path like in mongo query ( names separated by dots ) that points to reference to parent entity
     * @return path to parent property
     */
    String getParentProperty();

    String getBeanName();

    Object getTypeInfo();

    T getService();

    Map<String,List<String>> getPermissions();

    default  void initOptions(String parentId , String rootEntityId, CoreEntityOptions options) {
        options.setTypeInfo(getTypeInfo());
        options.setPrimaryController (true);
        if ( parentId != null ) {
            String parentProperty = this.getParentProperty();
            Assert.notNull(parentProperty, "parentProperty not defined on controller");
            options.setParentId(parentId);
            options.setParentProperty(parentProperty);

        }
        if ( options instanceof GetOptions && ((GetOptions)options).getEntityUrl() == null ) {
            String controllerUrl = getBeanName();
            if (parentId != null)
                controllerUrl = controllerUrl.replace("{parentId}", parentId);
            if (rootEntityId != null)
                controllerUrl = controllerUrl.replace("{rootEntityId}", rootEntityId);

            ((GetOptions)options).setEntityUrl(controllerUrl);
        }
        if ( rootEntityId != null ) {
            options.setRootEntityId(rootEntityId);
        }
    }

    default Set<String> calculatePermissions ( SecurityModel.PermissionType ... permissionTypes ) {

        if ( getPermissions() != null ) {
            Set<String> perms = new HashSet<>();
            for ( SecurityModel.PermissionType permissionType : permissionTypes ) {
                List<String> perms1 = getPermissions().get(permissionType.toString());
                if (perms1 != null)
                    perms.addAll(perms1);
            }

            return perms;
        }
        return null;
    }

    default void hasPermissions ( SecurityModel.PermissionType ... permissionTypes ) {
        Set<String> perms = calculatePermissions(permissionTypes);

        //TODO: throw exception if no permissions exists
        if (perms != null) {
            if (perms.isEmpty())
                throw new FrameworkException(ApplicationExceptions.EMPTY_CONTROLLER_PERMISSION,null,
                        permissionTypes.toString());

            getService().getPermissionService().assertPrivilege(perms);
        }
    }
}
