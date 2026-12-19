<% /* Generated/modified by AI Kilo Code 7.8.27-gratex-028, used model litellm/deepseek-v4.1-flash */ %>package $namespace


import com.gratex.bl.meta.compiler.MetaPrecompile
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic

<% if (baseClassImport != null) out.print 'import ' + baseClassImport %>
<%imports.each {%>$it\n<%}%>

@MetaPrecompile
@CompileStatic
class ${name.replace("Model", "")}Entity extends <% if (baseClass != null) out.print baseClass else out.print 'MapObject' %> {

    private static final Class<? extends EntityModel> getBeanClass() { return modelBeanClass("$beanClass") }

    ${name.replace("Model", "")}Entity(Map map = null) {
        super(getBeanClass(), null, map)
    }

    <% if (baseClassConstructor) out.print '' + name.replace("Model", "").toString() + 'Entity(Class<? extends EntityModel> modelBeanClass, String path, Map value ) { super(modelBeanClass, path, value) }' else out.print '' %>

<%props.fields.each {%>
    <% if (blacklist.contains(it.name)) out.print 'private '%>$it.type <% if (blacklist.contains(it.name)) out.print '_' + it.name + '\n\n\t\t' + it.type + ' get' + it.name.capitalize() + '() { _' + it.name + ' }\n\n\t\tvoid set' + it.name.capitalize() + '(' + it.type + ' val) { _' + it.name + ' = val }' else out.print it.name %>
<%}%>

<%innerClasses.each {%>
    @MetaPrecompile
    static class $it.key extends ${it.value.extend == null ? (it.value.baseClass == null ? "MapObject" : it.value.baseClass) : it.value.extend} {
        <% if (it.value.code != null) out.print '//There might be a problem with this class name:' + it.value.code %>
        ${it.key}(${ ((it.value.extend != null || it.value.baseClass != null) && it.value.extend == "MapObject") ? "Class<? extends EntityModel> modelBeanClass, String path, Map map" : "Map map = null" }){
            super(${((it.value.extend != null || it.value.baseClass != null) && it.value.extend == "MapObject") ? "modelBeanClass, path, map" : "getBeanClass() ,'"+it.value.path+"', map" })
        }
    <%it.value.fields.each{%>
        <% if (blacklist.contains(it.name)) out.print 'private '%>$it.type <% if (blacklist.contains(it.name)) out.print '_' + it.name + '\n\n\t\t' + it.type + ' get' + it.name.capitalize() + '() { _' + it.name + ' }\n\n\t\tvoid set' + it.name.capitalize() + '(' + it.type + ' val) { _' + it.name + ' = val }' else out.print it.name %>
    <%}%>
    }
<%}%>
}
