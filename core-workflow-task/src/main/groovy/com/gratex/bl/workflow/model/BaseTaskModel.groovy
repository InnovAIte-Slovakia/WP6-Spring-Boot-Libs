package com.gratex.bl.workflow.model

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.interfaces.service.UpdateOptions
import com.gratex.bl.model.CoreEntity
import com.gratex.bl.model.EntityModel
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@CompileStatic
@Component
class BaseTaskModel extends EntityModel {
    @Autowired
    CoreEntity coreEntity

    @Autowired
    UserInfoRepository userInfoRepository

/*    @Autowired(required = false)
    EntityRepository entityServiceRepository

    @Autowired(required = false)
    EntityRepository taskCategoryRepository*/

    @Override
    def init() {
        from(
                coreEntity.model,
                object([
                        name: string().calculated(),
                        action : string().persistent(false),
                        active : bool().calculated().required(),
                        dueDate: date(),
                        description: string().unicode().maxLength(20000),
                        entityId : string().calculated().required(),
                        itemId : string().calculated().required(),
                        entityService: string().calculated().required().ref('entityServiceRepository'),
                        taskCategory: string().calculated().ref('taskCategoryRepository'),

                        completed: object([
                                date: dateTime().required(),
                                user: string().ref(userInfoRepository),
                        ]).calculated(),
                        roles : array ( object ( [
                                roleId : int64().generated().itemId().required(),
                                code : string().parentRef(),
                                role : string().required()

                        ]).json(false).sub( collection('role'))),
                        assignedTo: string().ref(userInfoRepository)

                ])
        ).json(false)
        .initRule('generateId', ctx-> {
            Map map = (Map) ctx.entity
            map.code = ctx.repository.getNextSequence("TSK-%06d")
        })
        .inputRule('applyAction', ctx-> {
            String action = ctx.entity.string('action')
            if ( action != null ) {
                String serviceName = ctx.entity.string('entityService')
                EntityService masterService = ApplicationEnvironment.applicationContext.getBean(serviceName, EntityService)

                UpdateOptions options = new UpdateOptions()
                options.set('applyAction', action)
                options.set('currentTask', ctx.entity)

                ctx.entity.active = false
                ctx.entity.roles = null
                masterService.update( ctx.entity.string('entityId'), options /* , masterCtx -> {
                    ListExt<MapExt> subTasks = masterCtx.entity.list('subTasks')
                    subTasks.removeIf ( item-> FastUtils.equal(item.string('taskId') , ctx.entityId ))
                }*/)
            }

        })
    }
}
