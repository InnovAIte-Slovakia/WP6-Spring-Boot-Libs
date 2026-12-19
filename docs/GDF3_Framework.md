## GDF3 application framework

GDF3 provides the list of features for implementing generic workflow
oriented applications with support for batch processing, asynchronous
processing and reports.

For the purpose of explaining the topic of this article it is
important to describe and understand the framework principles and concepts because they are affect the selected testing procedures.

The following picture describes all GDF3 features

![Source code layers](media/gdf3-explain-diagram.svg)

### Business core implementation

In GDF3 the developer describes the business core specification by entity and workflow models using custom groovy GDF3 builders.  

Entity model defines the data structures, hierarchies and all the data constraints. Many model definitions are declarative but many of them are implemented as imperative lambda function in form of some business rule. Of course everything depends on complexity of the specific constraint type where simpler and generic constraints are declarative while more complex are imperative.

Another core business implementation is workflow definition. Very often entity is driven by workflow and GDF3 framework enables declarative workflow definition in specific GDF3 builder pattern with both declarative and imperative constraints similar to entity model concept.

Both entity and workflow models enable declarative and imperative authorization constraints allowing access to entity, sub entity, property and workflow actions.

On top of the pure business core definition developers define application interfaces which are basically technical implementation derived from the business core. In GDF3 architecture REST/JSON interfaces are provided as the basic and built in option. 

The entity model alone represents only basic CRUD interfaces. But when entity model is driven by workflow then each workflow action represents specific method how to transform the entity data. This approach combines the REST native CRUD interface and the need of specific business operations on the entity model.

Consequently, a single business entity can be configured to
support *multiple parallel lifecycles simultaneously*. Each lifecycle
can progress independently, responding to specific user actions or
scheduled system events.

In addition to REST API the application can be further extended by batch processing/asynchronous event processing, reporting and generating outputs but everywhere the business core models are integrated.

The business core enforces the following main concepts.

-   **Declarative Configuration**: The system utilizes a declarative
    paradigm where developers define the desired state and behavior of
    the application through metadata. This is accomplished by specifying
    data models, required fields, relational constraints, and state
    transition logic. The developer specifies *what* the application
    must accomplish, such as enforcing a unique constraint on a data
    field. The framework is then responsible for interpreting these
    declarations and implementing the underlying imperative logic to
    achieve the defined outcome. This approach abstracts the execution
    details and allows developers to focus on the business rules rather
    than the procedural steps of implementation.

-   **Strict Separation of Concerns**: A strict separation is
    maintained between the application’s business logic definition and
    its technical implementation. The metadata layer encapsulates the
    business rules, while the framework handles the underlying execution
    details. These details include technology-specific implementations
    such as database query languages (SQL dialects), HTTP request
    routing, and data serialization formats. This abstraction decouples
    the business logic from the technology stack. As a result, engineers
    can modify or define business behavior without needing to manage the
    low-level implementation, and the underlying platform components can
    be updated independently.

-   **Instant Transparency**: The metadata serves as both a system
    configuration and as a form of *living documentation*. Because the
    metadata directly drives the system’s execution, it provides an
    accurate and current representation of the application’s runtime
    behavior. This ensures alignment between the documented system
    specification and its actual implementation. This accurate
    reflection of system behavior improves communication between
    technical and non-technical stakeholders and ensures the application
    accurately models the business domain it is designed to support.

### How models are used

Entity and workflow models concentrate metadata in one place in source code. Metadata are used for various runtime generators related to specific application layers. Some metadata are common for several application layers ( like property data type, property size, etc.) while other metadata may be specific just for one application layer. 

The runtime generators simplify the development process and enforce some best practices on the project. The following picture describes what is currently generated from entity and workflow models metadata.

![Source code layers](media/gdf3-dsl.drawio.svg)


-   **REST API**: The GDF3 framework enforces JSON schema validations on REST API where the JSON schemas are generated in runtime from models. JSON schemas are then referenced also in swagger OpenAPI definition creating better documented JSON REST API.  
-   **DB Model**: GDF3 framework implements object-relational mapping (ORM) for
business core entities and enforces validation logic. Based on the entity and workflow models, the engine
dynamically instantiates in-memory data structures, generates the
corresponding database queries, and enforces all specified constraints
and business rules.
-   **Authorization**: GDF3 framework enforces declarative security constraints on several layers like entity, sub-entity, property, workflow states and actions.  
-   **JSON Metadata**: The business core specification can be exported to JSON format as an input for another tools that creates automated tests, documentation, etc.
-   **Export/Import**: The GDF3 application out of box supports export/import in several data formats. When importing all the data are validated the same way like they were created using REST API interface.
-   **Java entity classes**: Developers can work with entities in form of generic Map objects or in native java classes depending on the complexity of specific entity. In case native java classes are preferred they must be generated from entity models and stored in source code.

### Entity model examples

Groovy entity model basic example of whole model class for task interface model which is mixed in the final task entity. The sample includes sample rules and security configurations.

```groovy
@CompileStatic
@Component
class TaskItemInterface extends EntityModel {

    @Autowired
    ProjectEntityInterface projectEntityInterface

    @Autowired
    ProjectMemberResolver projectMemberResolver

    @Autowired
    EntityRepository userInfoRepository,
                     projectEnvironmentRepository,
                     projectLobRepository,
                     taskPriorityRepository,
                     projectPriorityRepository,
                     taskSubtypeRepository,
                     taskTypeRepository,
                     waitReasonTypeRepository,
                     taskCategoryRepository,
                     projectTagRepository,
                     controllingCategoryRepository,
                     controllingProjectRepository

    @Override
    def init() {
        from(projectEntityInterface.model,
                object([

                        customerName       : string().description("Translated name provided by customer to real meaning"),
                        customerDescription: string().maxLength(10000).description("Translated description provided by customer to real meaning"),
                        taskPriority             : string().ref(taskPriorityRepository).required()
                            .description("Internal priority of the task as defined by the project team. References the project priority code table."),
                        customerPriority     : string().ref(projectPriorityRepository).calculated()
                            .description("Priority of the task as reported by the customer. References the project priority code table."),

                        approver             : string().ref(userInfoRepository).createIndex()
                            .description("User responsible for approving the task. References the user info code table."),
                        tester               : string().ref(userInfoRepository).createIndex()
                            .description("User responsible for testing the task. References the user info code table."),
                        solver               : string().ref(userInfoRepository).createIndex()
                            .description("User responsible for solving/implementing the task. References the user info code table."),
                        analyst               : string().ref(userInfoRepository).createIndex()
                            .description("User responsible for analysing the task requirements. References the user info code table."),

                        taskType             : string().ref(taskTypeRepository)
                            .description("The type of the task (e.g. feature, bug, change request). References the task type code table."),
                        category             : string().ref(taskCategoryRepository)
                            .description("The category grouping this task belongs to. References the task category code table."),

                        progress             : decimal().minimum(0G).maximum(1G)
                            .description("Completion progress of the task expressed as percentage fraction"),

                        environment          : string().ref(projectEnvironmentRepository)
                            .description("The target deployment environment for this task (e.g. DEV, TEST, PROD). References the project environment code table."),
                        reopenCount          : int32().calculated()
                            .description("Number of times this task has been reopened after being closed. Calculated automatically by the system."),

                        tags          : array(object([
                                itemId    : int64().generated().required().itemId()
                                    .description("System-generated unique identifier for the tag association row."),
                                code  : string().required().parentRef()
                                    .description("Reference to the parent task item this tag is associated with."),
                                tag: string().required().ref(projectTagRepository)
                                    .description("The tag applied to the task. References the project tag code table.")
                        ]).sub(collection('task.item.tag').global()))
                            .description("List of tags assigned to this task for classification and filtering purposes."),

                        lob                  : string().ref(projectLobRepository)
                            .description("Line of business this task is associated with. References the project line-of-business code table."),

                        ranking              : int32()
                            .description("Secondary ordering value used to rank tasks within the same priority level. Lower values indicate higher importance."),

                        referentialRequest   : string().maxLength(1000)
                            .description("External reference identifier linking this task to an originating request or ticket in another system."),

                        waitingFor           : string().ref(waitReasonTypeRepository)
                            .description("Reason why the task is currently blocked or waiting. References the wait reason type code table."),

                        controllingItems     : array(object(
                                category: string().ref(controllingCategoryRepository)
                                    .description("Controlling category assigned to this cost allocation entry. References the controlling category code table."),
                                projectTag: string().ref(projectTagRepository)
                                    .description("Project tag associated with this controlling entry. References the project tag code table."),
                                project: string().ref(controllingProjectRepository)
                                    .description("Controlling project this entry is allocated to. References the controlling project code table."),
                                weight: int32()
                                    .description("Relative weight of this controlling entry used for cost distribution calculations.")
                        ))
                            .description("List of controlling (cost allocation) entries associated with this task, used for financial reporting."),

                ])
        ).json(false)
                .description("Shared interface model for all task-based entities in the project management module. Captures task assignment roles (solver, approver, tester, analyst), priority, type, category, progress, tags, environment, and controlling cost allocation entries.")
                .initRule( function ('checkParentItem').description('''Any task based entity must be assigned to valid parent entity
'''), ctx -> {
                    String parent = ctx.entityMap.string('parentItem')
                    if (parent == null) {
                        ctx.error('Task must be assigned to parent item')
                    }
                })
                .inputRule(function('checkProjectMembers').description('''Task assignees must be members of the parent project
'''), ctx -> {
                    Map<String, String> assignmentFields = [
                            approver: 'Approver',
                            tester  : 'Tester',
                            solver  : 'Solver',
                            analyst : 'Analyst'
                    ]

                    assignmentFields.each { String field, String label ->
                        String user = ctx.entityMap.string(field)
                        if (user != null && !projectMemberResolver.isProjectMember(ctx, user))
                            ctx.error("${label} must be a project member")
                    }
                })

                .allowRead(['controllingItems'], ['pm#prjControlling'])

                .tokenPredicate(function('@solver').description("Evaluates to true when the currently authenticated user is the solver assigned to this task."), ctx -> {
                    ctx.entityMap.solver == ctx.transactionContext.currentUser
                })
                .tokenPredicate(function('@approver').description("Evaluates to true when the currently authenticated user is the approver assigned to this task."), ctx -> {
                    ctx.entityMap.approver == ctx.transactionContext.currentUser
                })
                .tokenPredicate(function('@tester').description("Evaluates to true when the currently authenticated user is the tester assigned to this task."), ctx -> {
                    ctx.entityMap.tester == ctx.transactionContext.currentUser
                })
                .tokenPredicate(function('@analyst').description("Evaluates to true when the currently authenticated user is the analyst assigned to this task."), ctx -> {
                    ctx.entityMap.analyst == ctx.transactionContext.currentUser
                })

    }
}
```

The final Task entity can be displayed as class model shwowing also sub entities and references to code tables.

```plantuml
        @startuml TaskInterface Entity Model
        hide circle
        task : copyProjectItem() : saveRule 
        task : calculatePath() : inputRule 
        task : checkProjectMembers() : inputRule 
        task : generateId() : initRule 
        task : checkParentItem() : initRule 
        task : //workflow// : workflow
        task "0" *-- "1" workflow
        hide circle
        workflow : //**state**// : String<Ref<Data>> [512]
        workflow : action : String<Ref<Data>> [512]
        task : //**code**// : String [512]
        task : **name** : String [512]
        task : parentItem : String<Ref<projectItem>> [512]
        task::parentItem --> projectItem::code
        task : path : Array<path>
        task "0" *-- "n" path
        hide circle
        path : **pathId** : Long [-,-]
        path : //**code**// : String<Ref<projectItem>> [512]
        path::code --> projectItem::code
        path : **classType** : String [512]
        path : **parentId** : String [512]
        path : **directParent** : Boolean
        task : //work// : work
        task "0" *-- "1" work
        hide circle
        work : //**code**// : String [512]
        work : **totalWorkHours** : Int [-,-]
        work : split : Array<split>
        work "0" *-- "n" split
        hide circle
        split : **itemId** : Long [-,-]
        split : role : String<Ref<projectRole>> [512]
        split::role --> projectRole::code
        split : //**code**// : String [512]
        split : **workHours** : Int [-,-]
        task : note : note
        task "0" *-- "1" note
        hide circle
        note : noteId : ObjectId
        note : text : Json
        note : attachments : Array<attachments>
        note "0" *-- "n" attachments
        hide circle
        attachments : extendFileInfo() : saveRule 
        attachments : extendFileInfo() : inputRule 
        attachments : dmsUrl() : readRule 
        attachments : //fileSize// : Long [-,-]
        attachments : //**fileName**// : String [100]
        attachments : renameFileName : String [100]
        attachments : //created// : created
        attachments "0" *-- "1" created
        hide circle
        created : **date** : Datetime
        created : user : String [512]
        attachments : **docFileId** : ObjectId
        attachments : docType : String<Ref<projectDocType>> [512]
        attachments::docType --> projectDocType::code
        attachments : //entityId// : String [512]
        attachments : //commentId// : ObjectId
        attachments : //noteId// : ObjectId
        attachments : //workItemId// : ObjectId
        note : type : String<Ref<noteType>> [512]
        note::type --> noteType::code
        task : _migration : Json
        task : _migrationFiltered : Json
        task : startDate : Date
        task : dueDate : Date
        task : customerName : String [512]
        task : customerDescription : String [10000]
        task : **taskPriority** : String<Ref<taskPriority>> [512]
        task::taskPriority --> taskPriority::code
        task : //customerPriority// : String<Ref<projectPriority>> [512]
        task::customerPriority --> projectPriority::code
        task : approver : String<Ref<userInfo>> [512]
        task::approver --> userInfo::code
        task : tester : String<Ref<userInfo>> [512]
        task::tester --> userInfo::code
        task : solver : String<Ref<userInfo>> [512]
        task::solver --> userInfo::code
        task : analyst : String<Ref<userInfo>> [512]
        task::analyst --> userInfo::code
        task : taskType : String<Ref<taskType>> [512]
        task::taskType --> taskType::code
        task : category : String<Ref<taskCategory>> [512]
        task::category --> taskCategory::code
        task : progress : Decimal [-,1,0.0001]
        task : environment : String<Ref<projectEnvironment>> [512]
        task::environment --> projectEnvironment::code
        task : //reopenCount// : Int [-,-]
        task : tags : Array<tags>
        task "0" *-- "n" tags
        hide circle
        tags : **itemId** : Long [-,-]
        tags : //**code**// : String [512]
        tags : **tag** : String<Ref<projectTag>> [512]
        tags::tag --> projectTag::code
        task : lob : String<Ref<projectLob>> [512]
        task::lob --> projectLob::code
        task : ranking : Int [-,-]
        task : referentialRequest : String [1000]
        task : waitingFor : String<Ref<waitReasonType>> [512]
        task::waitingFor --> waitReasonType::code
        task : controllingItems : Array<controllingItems>
        task "0" *-- "n" controllingItems
        hide circle
        controllingItems : category : String<Ref<controllingCategory>> [512]
        controllingItems::category --> controllingCategory::code
        controllingItems : projectTag : String<Ref<projectTag>> [512]
        controllingItems::projectTag --> projectTag::code
        controllingItems : project : String<Ref<controllingProject>> [512]
        controllingItems::project --> controllingProject::code
        controllingItems : weight : Int [-,-]
        @enduml
```


Groovy model example of rules and validations on properties that are defined as lambda functions

```groovy
      from(coreEntity.model, eventInterface.model, historyInterface.model, object([
        login      : string().required().minLength(5).applicationCheckUnique()
                .inputRule('toLowerCase', ctx ->
                  //property rule - login is stored always as lowercase
                        ctx.value = ((String) ctx.value).toLowerCase()
                ),
        external   : bool(),
        language   : string()
                .inputValidation('allowedLanguage', ctx -> {
                  String languageId = (String) ctx.value
                  if (!applicationEnvironment.allowedLanguageIds.contains(languageId))
                    ctx.error(ValidationExceptions.LANGUAGE_NOT_ALLOWED, 
                            languageId, applicationEnvironment.allowedLanguageIds)
                }),
        locale     : string()
                .inputValidation('forLanguageTag', ctx -> 
                        java.util.Locale.forLanguageTag((String) ctx.value)),
        timeZone   : string()
                .inputValidation('allowedZone', ctx -> 
                        DateTimeZone.forID((String) ctx.value)),
        roles      : array(string().ref(userRoleRepository)),
        tenants    : array(string()),
        email      : string().format('email'),
        newPassword: string().persistent(false)
]).initRule('generateId', ctx -> {
  Map map = (Map) ctx.value
  if (!map.code) {
    //user code is combined from sequence and random number
    String usrSeq = ctx.repository.getNextSequence('%05d')
    int rn = new Random().nextInt(95324) * 11 + 7
    map.code = String.format('USR-%06d%s', rn, usrSeq)
  }
}))
```

Groovy model code snippet example of application referential integrity check with lambda predicate 

```groovy
 object([
        name       : string().required().name('Section name').description('Section name'),
        id         : objectId().name('Section id').description('Section identifier (system value)')
                .itemId().generated(),
        groups     : array()
                .required()
                .items(string()
                //declarative referential integrity
                        .ref(reference(reiGroupRepository)
                        //additional predicate
                                .predicate("setType", ctx -> ctx.refEntity.type == 'BASIC')
                        //referential integrity on versioned code table
                                .validOn(ctx -> enumReiGroup(ctx)))
                )
                .name('RIG list')
                .description('defines portfolio part covered under section'),
        sectionNumber      : int32().name("Section number").description("Section number")
])
```

Groovy model code snippet example showing how to define list of files attached to business entity including
permission rules (both static and dynamic)

```groovy
files : array ( object( dmsFile.model , [
        fileDescription : string().description('Additional file property')
])
).readPermission( 'rei#manager' ) //read permission as static token
.writePermission(  ctx -> 
        // permission rule as lambda function
        //only owner/creator of entity can 
        ctx.entity.owner == ctx.transactionContext.currentUser?ALLOW_ALL:null )
.description('List of files uploaded and stored in internal DMS')
```

### Workflow model examples

Example of full class workflow model definition in groovy:

```groovy
@CompileStatic
@Component
class TaskWorkflow extends WorkflowModel {
    @Autowired
    TaskModel taskModel

    @Autowired
    ProjectMemberResolver projectMemberResolver
    
    @Override
    def init() {
        DslObject waitingForModel = taskModel.model.include(['waitingFor', '_revision'])
        waitingForModel.pathProperty('waitingFor').required()

        DslWorkflow workflow = workflow().updateInfo(true)
                .name('Task')
                .meta("uiFunctions", ctx -> {
                    MapExt entity = ctx.entity
                    MapExt wf = entity.map('workflow')

                    String state = wf.string('state')
                    return [
                            edit: state in ['initial', 'inProgress', 'completed']
                    ]
                })
                .start(action().model(taskModel.model)
                        .state("initial").allow(['@projectMember', 'pm#office']).denyWriteAll( ['waitingFor', 'progress']),
                )
                .model(taskModel.revision)
                .states([
                        initial   : state()
                                .actions([
                                        update   : action().internal().model(taskModel.model)
                                                .allow( ['@projectMember', 'pm#office'] )
                                                .denyWriteAll( ['waitingFor', 'progress']),
                                        startWork: action().state('inProgress').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office'])
                                                .rule ( 'defaultSolver', ctx -> {
                                                    if ( ctx.entityMap.containsKey('solver')) {
                                                        return
                                                    }
                                                    String user = ctx.transactionContext.currentUser
                                                    if (projectMemberResolver.isProjectMember(ctx, user)) {
                                                        ctx.entityMap.solver = ctx.transactionContext.currentUser
                                                    }
                                                }),
                                        cancel   : action().state('canceled').allow(['@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                        complete : action().state('completed').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                        wait     : action().state('waiting').model(waitingForModel).allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office'])
                                ]),
                        inProgress: state().required(['solver'])
                                .actions([
                                        update       : action().internal().model(taskModel.model)
                                                .allow( ['@projectMember', 'pm#office'] )
                                                .denyWriteAll( ['waitingFor']),

                                        forTesting   : action().state('testing').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                        complete     : action().state('completed').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office'])
                                        .rule ( 'setCompleted', ctx -> {
                                            ctx.entityMap.progress = 1G
                                        }),
                                        wait         : action().state('waiting').model(waitingForModel).allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                        backToInitial: action().state('initial').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                        cancel       : action().state('canceled').allow(['@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                ]),
                        waiting   : state().actions([
                                update   : action().internal().model(taskModel.model).model(taskModel.model)
                                        .allow( ['@projectMember', 'pm#office'] ),

                                backToWork: action().state('inProgress').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office'])
                                        .rule ( 'clearWaitingFor', ctx -> ctx.entityMap.remove('waitingFor')),
                                cancel    : action().state('canceled').allow(['@approver', '@analyst', '@projectAdmin', 'pm#office']),
                        ]),
                        completed : state().actions([
                                update    : action().internal().model(taskModel.model)
                                        .allow( ['@projectMember', 'pm#office'] )
                                        .denyWriteAll( ['waitingFor', 'progress']),
                                forTesting: action().state('testing').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                backToWork: action().state('inProgress').allow(['@tester', '@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                approve   : action().state('approved').allow(['@tester', '@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                cancel    : action().state('canceled').allow(['@approver', '@analyst', '@projectAdmin', 'pm#office']),
                        ]),
                        testing  : state().actions([
                                update   : action().internal().model(taskModel.model)
                                        .allow( ['@tester', '@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office'] ).denyWriteAll( ['waitingFor', 'progress']),
                                backToWork: action().state('inProgress').allow(['@tester', '@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office']),
                                approve   : action().state('approved').allow(['@tester', '@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office'])
                        ]),
                        approved  : state().actions([
                                update   : action().internal().model(taskModel.model)
                                        .allow( ['@approver', '@analyst', '@projectAdmin', 'pm#office'] )
                                        .denyWriteAll( ['waitingFor', 'progress']),
                                restartWork: action().state('inProgress').allow(['@tester', '@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office']),
                        ]),
                        canceled  : state().actions([
                                restartWork: action().state('inProgress').allow(['@solver', '@approver', '@analyst', '@projectAdmin', 'pm#office'])
                        ])
                ])

        for ( entry in workflow.states ) {
            if ( !(entry.key in ['canceled']))
                entry.value.actions.get('update')
                        .allowWrite(['solver', 'tester', 'analyst', 'approver'], ['@projectAdmin', '@approver', '@analyst', 'pm#office'] )
                        .allowWrite(['solver', 'tester'], ['@solver'] )
                        .allowWrite([ 'tester'], ['@tester'] )
        }

        return workflow
    }

}
```

**TODO**: show workflow as mermaid diagram.


```mermaid
---
title Task Workflow Model
---
stateDiagram

[*] --> initial
initial --> inProgress:startWork
initial --> canceled:cancel
initial --> completed:complete
initial --> waiting:wait
initial --> initial:<i>update</i>
inProgress --> testing:forTesting
inProgress --> completed:complete
inProgress --> waiting:wait
inProgress --> initial:backToInitial
inProgress --> canceled:cancel
inProgress --> inProgress:<i>update</i>
waiting --> inProgress:backToWork
waiting --> canceled:cancel
waiting --> waiting:<i>update</i>
completed --> testing:forTesting
completed --> inProgress:backToWork
completed --> approved:approve
completed --> canceled:cancel
completed --> completed:<i>update</i>
testing --> inProgress:backToWork
testing --> approved:approve
testing --> testing:<i>update</i>
approved --> inProgress:restartWork
approved --> approved:<i>update</i>
canceled --> inProgress:restartWork
```

The relevant question may be why in GDF3 framework we are using our own yet another workflow engine. Here is the list of reasons:

* At first, workflow definition is created as code using DSL. No specific UI workflow editor is required because the best editor is already IDE itself. No heavy BPMN like xml documents are necessary.
* Using DSL for workflow definition gives much better flexibility and reuse than any UI editor will ever have.
* Workflow engine is currently very simple, supports states, transitions, predicates, permissions and rules on transition and hierarchical actions. Actions supported now are only GatewayExclusive, Sub-workflow and FollowUp. But workflow architecture is easily extensible with any other actions in future.
* Workflow engine does not require storage engine. Workflow instance is serialized/deserialized as simple json snippet that is stored as part of the business entity inside its json. E.g. if business entity task is driven by workflow then current workflow state is stored transparently as part of the task entity and can be easily queried like any other property.
* There can be many workflow instances stored in business entity so business entity can be driven by several parallel workflows or parts of entity can be driven by separate workflow instances.
* Workflow engine is by design intended to be used for human workflows where in each state human interaction or human input is expected. If workflow requires mandatory human input for given transition the structure of input and other metadata are designed by FollowUp action.
* Workflow engine supports events that can be planned in future by cron expression. This is much lighter implementation of BPMN time events executed by scheduler.
* Workflow engine can be optionally extended/customized with storage of transition history.
* Workflow engine upon request provides metainfo about what transitions are available for current user in current state of workflow, so dynamic UI is possible to be implemented.




<!-- TODO - lradosky suggests: this calls for a diagram of the flow described in previous paragraph -->




<!-- TODO - lradosky explains: I believe it makes more sense to first say how GDF3 handles workflows - in metadata layer - and then expand that apart from CRUD it supports more sophisticated workflows -->



<!-- TODO - lradosky suggests: How about an extra paragraph here that would explain possibilities of more sophisticated (non-CRUD) scenarios in GDF3? Perhaps not to full depth, but to support our claim that GDF3 does more than just the CRUD -->


<!-- TODO - lradosky suggests: perhaps a diagram where we see simple example of context object, current entity instance, original entity instance (in case of update), metadata definition and transaction object? -->

### Technical architecture

Applications implemented in GDF3 framework are typically 3-tier web applications with the standard basic layers as follows:

* Database layer - SQL relational engine MS SQL, Oracle, PostgreSQL or Mongo DB. The binary files are typically stored on NFS outside the database.
* Application layer - Java Spring Boot application providing typically REST JSON web services.
* UI/Client layer - this layer is not part of GDF3 framework but it is always included in typical application

The generic ![GDF3 architecture picture](media/gdf3-architecture.drawio.svg)

The typical application in GDF3 is integrated with external IAM using OAuth2 protocol. 
Integration with mail server is optional but frequently used.
Integration to monitoring infrastructure via Open Telemetry API is mandatory in each application running in OpenShift/Kubernetes environment which is the most used alternative.

#### Database layer

Framework currently supports the following database engine options:

* Relational database engines with json support, namely MS SQL, Oracle, PostgreSQL.
* NoSQL json document database MongoDB.

Originally the framework started implementation on the MongoDb database engine and later support for relational databases was added. This evolution results in the following implications compared to traditional relational database approach.

* Framework can store data in complex json tree structures, native relational tables or in mixed mode where it combines native relational tables and json data. Native tables have advantage of faster queries and much more size efficient storage while json structures are much more flexible when storing complex document structures of different or dynamic types.
* Everything is configurable in entity model metadata. Even if entity model represents complex tree structure the physical data storage can be split to several physical tables and the framework can still work with data on logical level of hierarchical entities.
* Framework provides logical database API to read and store complex tree entities which is based on mongo driver API. It covers the basic query types and in all other cases developer can write native SQL queries or commands to achieve the best possible performance.
* Json support in relational databases provides means to index json data so json query can have reasonable performance in most real life scenarios when number of records is not in millions. 
* Transaction support is required and available in all supported database engines. 
* In general Framework supports architectural/programming style where almost all business logic is implemented on the application level and database engine is used just as plain data storage and fast query engine. This approach results in more portable applications while preserving performance and reliability. It also reduces the need for pure database only programmers but the role of database architect and database administrator is still needed.
* Framework supports optional/configurable historical audit journal of all changes on entity (who, when, what has changed)
  in form of series of json patches.
  By applying patch on current version we get previous version and so on. It means we can construct any historical version
  for given entity id but query search on historical version is not possible using historical journal.


The database engine choice is on customer where customers prefer database engine which is usually the one most used in the institution, supported by customer administrator and allowed by corporate SW policies.

#### Application layer

Application layer is built using generic framework [Spring](https://spring.io/), [Spring Security](https://spring.io/projects/spring-security), [Spring Boot](https://spring.io/projects/spring-boot) and other [Spring modules](https://spring.io/projects).
Framework basically provides support for creating REST interfaces using JSON documents with focus on DRY principle
and focus on maximal speed and productivity for business developer.

##### Bean configuration

Spring framework and its applications are composed of beans that should be reusable, parametrized and replaceable for specific application. It means bean configuration is an important part of application composition. 

In GDF3 framework the most common is groovy based bean configuration with built in bean configuration DSL, where developer can configure and bind repositories, services, workflows and controllers using the simple and concise declarations:

```groovy
beans {
    def config = [:]
    config << [
            enumSimple: [
                    repository: [
                            model : [ bean : ref('enumSimple') ],
                            cached : true,
                            collection : 'enum.simple'
                    ],
                    controller : [
                            url : 'authenticated/enum-simple',
                            write : true,
                            permissions : [
                                    read :  [ 'enum#readAll' ]
                                    write :  [ 'enum#administration' ]
                            ]
                    ]
            ]
    ]

    RestConfigDsl.apply(this,config)
}
```

Let's assume we use de facto standard architecture pattern for building web+database applications in Spring that consists of controller, service, repository and domain model classes.

In Framework the above groovy configuration snippet creates bean enumSimpleRepository for repository on mongo collection based on model enumSimple, that is fully cached on application layer. Then it creates default service bean enumSimpleService and as the last it creates controller bean enumSimpleController.

In simple case of default CRUD pattern we get rid of 3 java classes (3 additional files) and remains only one of them which is domain model. In real
applications we have 70% simple cases (mostly code tables) and the rest are complex entities. Complex entities are typically driven by workflows where any special operations are exposed as workflow actions. In addition the traditional Spring way is still available but it is just more lines of code and configuration to achieve the same complexity and comparable documentation standards.

Another advantage is that configured controllers, services and repositories follow and enforce the Framework patterns that are agreed/selected as the right ones. For example in real application, secure REST interfaces must follow many conventions and rules expressed as Spring annotations and its parameters. Since annotations along with parameters are optional it is very easy to forget something or make typo error. With generic configured controllers this is no longer the issue.

This DSL abstraction layer also does not use technology specific terms and bean classes and that is why is more flexible and prepared for any technological changes like changing database engine or even WS protocol REST for something else.

##### REST interface

With Framework providing generic configurable REST controllers and JSON based services we can summarize all the features available for building REST interfaces.

In general REST controllers in Framework are very thin layer and implement just technical part of REST interface basically no more than what is provided by Spring controllers (url routing, simple parameter binding, static security, JSON schema validation).

More business implementation is provided by services layer which are responsible for validating input/output, optional transformation of input/output calling application business logic like rules in model, workflow and calling data access layer using repositories.


Here is the list of features provided for building REST interfaces.

* All JSON input/output messages are validated by [JSON schema](https://json-schema.org/) automatically in JSON services.
* Current JSON schemas are provided automatically for generic configurable controllers by metadata/documentation REST interfaces in runtime so client in whatever technology (e.g. javascript in browser) can easily understand message format.
* JSON schemas are generated at runtime from domain models so developer does not to create/maintaine separate files for schemas and copy the same metadata structures twice (DRY principle).
* Data are queried by generic [RQL](https://github.com/persvr/rql) queries. RQL queries are url friendly queries that can be matched full featured SQL queries with where condition, select clause, order by clause, join clauses and possibility to implement custom operators.
* RQL queries can be automatically translated to database engine queries in SQL or Mongo dialect. RQL queries can be evaluated on memory structures if data are created by some other data provider or data are provided from cache.
* RQL search controllers support standard paging without extra coding. Page start record and size are defined by standard [request paging headers](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Range) or by RQL operator limit(size,size) and server replies with standard [response paging headers](https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Content-Range).
* References to data in other collections (usually code table references) are expanded to inner data object containing defined properties from referenced entity. Usually it is label but also other data can be added to decrease WS calls needed from client.
* DMS support. Generic REST API provides urls for uploading/downloading files to internal DMS. Internal DMS can be replaced by some other implementation of external DMS if available.
* All generic controller urls are generated to technical API reference documentation in form of swagger UI.
* Generic multi operation methods where more create, update, workflow action or delete operations can be combined in one call and one transaction.
* Generic import/export urls using excel or csv.

Note 1:
Resource queries are not standardized globally in REST or HTTP specs. Some other standard and implementation can be found [here](https://github.com/jirutka/rsql-parser) even with translation to mongodb query [here](https://github.com/RutledgePaulV/rsql-mongodb).

### Security

Security is a broad topic that can be split on several sub-topics and we will describe them one by one. At first, whole Framework is based on Spring so logically security in Framework uses many features from Spring Security module where it is applicable.

#### Authentication

Authentication is part of the security that is almost completely handled by [Spring Security](https://docs.spring.io/spring-security/site/docs/current/reference/htmlsingle/) implementation. 

Any application implemented in Framework must define user repository with extensible data model where all user specific data including authorization options are stored. User is identified by both internal code and login where internal code is random generated string that cannot be predicted or guessed from login.

Any references to users in business data must use exclusively internal codes for security reasons (so login value is stored only in one field in user collection). As a result user login cannot be guessed from any business data returned by REST APIs.


#### Managing users in application

There are three basic cases how users are created and managed in application:

* User identities are created automatically after the first successful authentication in external IAM provider. Later user identities can be extended and configured in application
* Users are created in application by administrator and are bound to external IAM provider using the login identifier.
* users can create account by themselves going through registration process which is usually driven by workflow and may require administrator approval.


#### Authorization

Authorization is the most complicated part of the security just because it consists of several layers and it is part of each service provided by application. In Framework there are several generic concepts that can be used effectively to minimize effort needed to implement authorization.

Implementation of authorization is not done in "Spring way" though there are many similarities in basic concepts. Reasons are:

* Spring authorization is mostly annotation based which simply doesn't work well with dynamic groovy scripts and groovy traits.
* Security evaluation is built into declarative DSLs (workflow, entity model, controller bean configuration) as integral part with consistent syntax.

##### Security Tokens, Activities, Roles

Tokens are named symbols that represent access to some application feature. It means token names and naming convention along with proper granularity must be chosen carefully depending on application size and purpose. By token name everyone should have at least some notion what it secures.

Examples of token names can be:

* enum#read - gives read access to all code tables
* task#approve - gives right to approve tasks
* policy#product/cyber/approve - gives right to approve policies for product cyber

there are also special tokens allowAll (allows access to everybody) and denyAll (denies access to everybody).

Tokens can be declared to secure application feature as a list of token string literal or closures returning list of token string literals under tag permissions.

With closures included in token evaluation we can achieve completely dynamic behavior for current user like giving access to entity creator or giving access if current user is defined somewhere in organization hierarchy that can be modelled as different part of application or part of external system. Example groovy snippet is showing mixed token literal and token closure:

```groovy
[
  accept: action()
     .permission("task#admin") // permission as token literal
     .permission ( "@owner" ) // permission as lambda  
                  
]

// on entity model @owner lambda is defined
.tokenPredicate ("@owner", 
        ctx ->  { // permission lambda allowing access to task owner
                ctx.transactionContext.currentUser == ctx.entity.owner)
        })
```

Another places except workflows where token permissions are used in similar way are:

* controller configuration in groovy bean configuration files allowing access to create, update, read and delete parts of REST urls.
* entity models where access to specific subtree of business entity is controlled by giving access rights to read or write.

If security tokens are the lowest level authorization primitives allowing access to specific business feature then security activities are group of these primitives allowing access to some business activity/process on UI. Typically business activity/process requires permission to read several REST urls and then execute some write operation on another REST urls.

Security activities exists because customer is not able to define access rights on token level but can understand only higher level of security activities. It means tokens are created by developers but activities are created by customer in analysis phase. Adding tokens to activities is responsibility of developer and this grouping is part of source code and is not changed during runtime. Activities can be hierarchical so activity can contain tokens or other activities when it make sense.

Security roles represent groups of users that perform the same set of operations/business processes in application. For more definitions and some theory see Role based access control [RBAC](https://en.wikipedia.org/wiki/Role-based_access_control).

Permissions allowed to security role is defined by set of security activities assigned to each role. One Activity can be assigned to more than one role.

As both security activities and roles are terms well known to customer then customer is allowed to manage roles in application runtime via admin UI interface if this is required. Customer can create, change or even delete roles. Customer assigns users and activities to roles.

For simpler applications with simpler security rules customer may not need to have a chance to modify roles. In all cases application is delivered with pre-configured roles and activities according to requirements defined in analysis.

Authorization is applied in several layers in order as listed below to get better performance. Sooner is the request rejected if unathorized less resources are spent by application.

##### Controller layer

Here is only simple (entity context free) and fast authorization using list of token literals. The purpose of this authorization layer is to quickly reject calls that do not satisfy basic RBAC rules before business logic code is executed. This makes authorization much faster and saves some database queries executed in the first steps of business logic code.

Example:

```groovy
    config << [
            enumSimple: [
                    repository: [
                            model : [ bean : ref('enumSimple') ],
                            exportData : true,
                            memory:true
                    ],
                    controller : [
                            url : 'authenticated/enum-simple',
                            permissions: [
                                    read :  [ 'allDataType#readAll' ]
                            ]
                    ]
            ]]
```

##### Repository layer

Repositories allow to implement security filter as query snippet that is injected into each query executed on repository in business code. This technique automatically filters entities that are not accessible by current user.

One of the benefits is protecting REST resource from unauthorized access which is addressed by convention by entity id or RQL query. If entity or entities are filtered out by security filter then client immediately receives 404 Not found or empty result and access to entity is forbidden.

Example (implementation of tenant security):

```groovy
    @Override
    Bson securityFilter(TransactionContext tctx) {
        return tctx.tenant? Filters.eq( '_revision.created.user', tctx.tenant):null
    }
```

##### Entity/model layer - property permissions

Permissions are evaluated on each entity and each property protected by permissions clause as part of the business logic. In this case entity is already loaded in memory and any token literals or context specific permission rules written as closures can be applied.

In case entity is being created then property write permissions are evaluated before applying business code. If input data contains some properties that are not allowed to be set for current user then error 403 Forbidden is returned.

In case entity is being updated then property write permissions are evaluated before applying business rules. New values coming as input data are compared with values in existing entity loaded from database. Property write permissions are evaluated only on properties that differs. If values are different and user did not pass permission check then error 403 Forbidden is returned.

If entity is being deleted no property permission check is applied because entity is delete as a whole.

In case entity or entity list is being returned from get or search method then property read permissions are evaluated on each entity returned. If entity returned contains properties that are protected by property read permissions and permission check did not pass for current user then such property values are removed from result and client receives empty values.

Example of property rules:

```groovy
[
        objectTest: object(objectModel)
                .writePermission( 'allDataType#writeAll')
                .updatePermission('allDataType#writeAll',['shardKey1','shardKey2'],true)
]
```

Example of array item rules:

```groovy
[
      objectArray    : array(arrayModel)
              .writePermission('allDataType#updateArray',[DslArrayPermission.update])
              .writePermission(SecurityModel.ALLOW_ALL,[DslArrayPermission.create])
              .writePermission(SecurityModel.ALLOW_ALL,[DslArrayPermission.delete])
]

```

##### Workflow layer

In workflows (here internal Framework workflows are mentioned) execute permissions are evaluated on transitions. If current user passes permission check on transition then he/she is allowed to move in workflow to the next state by that transition.
GDF3_Explain_diagram
In read mode when entity driven by workflow is returned to the client it includes metadata about what transitions are allowed for current user in current workflow state. In this case all transitions that did not pass permission check for current user are filtered out from workflow metadata.

In write mode when workflow transition is really applied to entity if current user did not pass permission check on transition then error 403 Forbidden is returned.

Example groovy snippet is from task workflow on transition approve:

```groovy
[
    inProgress : state().actions([
        approve: action()
                .permission("task#admin")        // permission as token literal
                .permission ( ctx ->  { // permission lambda allowing access to task owner
                  ctx.transactionContext.currentUser == ctx.entity.owner?
                          ALLOW_ALL:null
                })
        ])
]
```

#### Permission check in business code

All above mentioned permission layers apply permission checks as declarative clauses. But it is of course possible to apply permission check from business code as simple method call on PermissionService bean and implement some business specific authorization.

Or if there is some business specific DSL it can be easily extended with declarative authorization clauses.

Example:

```groovy
@Autowired PermissionService permissionService

if ( permissionService.hasPrivilege(ctx, ['my#token'])) {
        doSomething()
}
```

#### Permission check on UI

There are cases when security must be evaluated on the UI. Example can be menu sensitive to current user or some tabs or buttons available according to rights of current user.

For these situations server provide current user roles and tokens as part of environment info get method that is called after user is successfully logged in application.

For performance reasons it is better to load all roles and tokens at once when UI application starts, cache them on the client and use where appropriate.


### DMS

Almost every application needs to work with unstructured documents usually attached to the structured data stored as json documents. That's why we use term attachment for unstructured documents to distinguish them from structured json documents.

In Framework structured data are stored as json documents and client uses REST API to work with them. Unstructured documents are uploaded and downloaded to server as files from local disk (technically MIME multipart standard is used for upload). With web browsers architecture attachments can not be edited. They can be only downloaded to local disk, edited in external editor and uploaded as a new version and a separate file back to the server.

All files uploaded to the server are stored in DMS storage which is usually mounted NFS storage. Default implementation of DMS is file based with optimization of directory structure by year/month/day to allow easier backup and optimal distribution of files in directories.

#### DMS REST API

Attachments are always uploaded and downloaded from server using separate stream based urls. Using stream API allows server to process even very large files that server never loads into RAM but are processed in memory chunks.

Because attachments can be very large attachment content is never part of entity JSON but attachments are always only referenced from entity by DMS reference properties containing unique attachment ids. In Spring framework standard parameters on REST controllers are always loaded to memory so large file content inside entity JSON would cause out of memory exceptions.

That's why file upload is implemented in two steps. First client uploads all files in [MIME multipart](https://en.wikipedia.org/wiki/MIME#Multipart_messages) format into DMS storage and server returns
attachment unique DMS ids to the client in the same order as files were ordered in input multipart message. Then client sends business entity as JSON via REST API containing DMS references to attachment ids returned in the first step.

For file upload and download Framework provides generic implementation of controllers which means DMS support is just configured as option per entity in Spring bean config.

After file is attached to business entity (in the second step in REST API call) the file content is from that moment accessible only to user that has access to the entity itself and has access to the DMS reference property of that file. It means access to the file content can be controlled by property security permissions.

### Batch processing

Batch processing is an important part of every complex enterprise system. Here are several scenarios and several different approaches how framework supports batch processing:

* Entity instance processing by events - processing of all unprocessed events due by execution time. Events are processed by executing associated event handlers which are Spring beans.
* Entity instance processing by query - complex calculations performed on business entities selected by query. Each entity is processed in separate logical transaction.
* Large data imports/migration - Data imports or data migrations from legacy systems can be long lasting operations that cannot be processed in simple synchronous REST call. Usual practice is to upload files into DMS, register event with event handler and process data in batch job.
* Large data exports/reports - Data exports/reports can be registered as events and event handler can stored results in DMS accessible by download url or in specific collection accessible by rql.
* Data replication - specific tasks are data replications to external databases or systems that can be implemented as entity processing by query where delta changes are identified by system property '_revision.modified.date' that contains timestamp when entity was changed the last time. It is implementation of [CDC pattern](https://en.wikipedia.org/wiki/Change_data_capture).
* Data cleanup - System level tasks, for example deleting unreferenced temporal files from DMS storage (there may some garbage caused by accidental killing of application JVM process). All these tasks are handled by UPM2 framework.

Batch processing is based on distributed computing library [Pekko](https://pekko.apache.org/) that is activated in each application node in cluster. Each batch job is processed in parallel by pages where each page is handled by Pekko agent invoked on one of the application nodes.

Pekko agents are synchronized by Pekko master node that guarantees that batch jobs or job pages are processed exclusively only once to avoid parallel writes to the same business entities and stale update errors.

#### Paging mechanism

Batches process large amount of data and it means batches must process data in pages (e.g. one page can contain 500 entities). Processing entities by pages offers optimal performance because database engines works much faster when application reduces number of queries by grouping them into pages and uses bulk writes by pages.

On the other hand processing controlled number of parallel pages that can fit into memory also prevents out of memory errors because memory consumed by batch jobs is limited.

The approach of entity instance processing by paging can be described by the following pseudo algorithm:

1. Framework executes the first query returning sorted list of entity ids that are candidates for processing by batch job. In case of event processing candidate entities are selected by event execution time, in other cases query is provided as parameter by business developer of the given job.
2. Framework splits ids to pages by configured page size and fire each page processing unit as separate Pekko task on one of the Pekko nodes in cluster. Selection algorithm for the "best" Pekko node is part of Pekko library and can be configured. Page is identified by lower and upper bound (just two entity ids) to save memory resources.
3. Batch framework at first selects all entity instances (full data) where entity ids are between lower and upper bound. Then for each entity instance the defined job handler is invoked and entity is processed.
4. Page processing is executed in bulk transaction mode which means data writes are not executed immediately after each single entity is processed but are stacked and flushed to database at the end using bulk write command to achieve the best performance.  

#### Batch configuration, composition and management

Each batch job is a Spring bean that defines when it is executed by [cron expression](https://en.wikipedia.org/wiki/Cron) and based on type it implements/overrides some business logic method. In Framework we have currently the following batch job patterns:

* BatchSimplePageProcessor - process entities as one page only. It is suitable for simple jobs where is expected small number of entities to be processed.
* BatchParallelPageProcessor - process entities in parallel pages as explained above. It is suitable for batches where large number of entities is expected.
* BatchCompositeProcessor - Allows to compose a sequence of batch jobs where some jobs are executed one by one while others can be executed in parallel. It is suitable for definition of so called night job which process events that happens due to time passing by. Night job execution is typically planned outside business hours.

Each batch job if configured will create entity BatchInstance which represents instance of batch job execution and is supposed to provide data about job progress for monitoring purposes like start time, end time, status or any other job specific measures implemented in batch job bean.

Framework provides scheduler controller for managing batch job infrastructure that allows:

* list all registered and currently running batch jobs
* explicit execution of job by job id
* explicit cancelling of running job.

If batch instances are used to monitor batch jobs then application must configure batch instance service and controller in groovy config.

### Event/messaging implementation

Framework implements internal event/messaging pattern which is used by other framework components but can be used by business code too. Features of internal event/messaging are:

* Event/message has a type and each type is handled by some Spring bean.
* Event/message contains tree structure of parameters of any complexity.
* Internal event/messaging is transactional and events are stored in the same database in regular tables along with business data within the same database transaction.
* Internal event/messaging is independent on any other messaging infrastructure which decreases the deployment complexity especially for smaller applications. On the other hand business application can be integrated with any external messaging infrastructure (like Kafka, RabbitMQ) if there are performance or scalability benefits.
* Internal events/messages can be processed in parallel pages via pekko distribution computing (the same principle as used for parallel batches)

### Cluster and HA support

All Framework features and modules are created with Cluster support in mind. Creating application cluster at first provides more performance and allows to serve more parallel requests and more users. With cloud technologies available this is very common trend in modern IT.

But making application cluster solves also requirement for High Availability (HA) which means minimizing application downtimes. Only if we have application cluster we can for example upgrade application version or upgrade infrastructure software/hardware without application downtime ( if we upgrade cluster nodes one by one).

Another common HA scenario is if we have problems with some specific cluster node we can diagnose and fix it while the other nodes still provide service. The same applies for database layer which supports cluster deployment out of box ( in case of mongo db). Only with cluster deployment we can make database backups without application downtime (unless whole virtual machine is backed up).

Deployment of cluster is of course more complicated than deployment of the single application and typically requires also other infrastructure components like proxy servers, integrated monitoring SW and so on.

Cluster support in application itself means that we can run several Spring boot processes that communicate and get synchronized with each other. In Framework we use the following technologies for inter process communication:

* [Pekko](https://pekko.apache.org/) cluster for distributed computing in batch processing and message exchange platform for cluster synchronization.

#### Enum Cache

Enum table (synonym is code table) is a collection of documents that is read only or is changed "not very often" by end user. Term "not very often" is not exact but no better definition exists. Enum tables are used if property value should be selected from limited set of valid values (codes).

Enum tables usually contain display value for code displayed for end user on UI which can be optionally localized. Enum tables often contain various configuration values that can be configured by application administrator os some power user role.

Enum tables usually contain small number of records (e.g. under 100 records) but there are exceptions like post code enum that can contain hundred thousands of records for larger countries.

Enum tables are cached in memory for better performance. Enum cache memory size can be set as a parameter. Most often used records are cached in memory and the others are persisted on disk in temp files. Internal Framework cache implementation is using Google's [LevelDB](http://leveldb.org/).

Cache support 2 modes for retrieving data per individual code table:

* Full cache - all rows are loaded to cache at once. Rows in cache can be selected by code or can be traversed using forEach method. This mode is suitable for small code tables.
* Partial cache - rows are loaded to cache by single entity id or set of entity ids. Rows can be only selected by code. This mode is suitable for large code tables.

Enum cache is used on the background when references are expanded to objects when data are retrieved using REST API. Enum cache can be used also by business logic code. In case of full cache mode repository by default evaluates queries in memory using cache so developer uses the same query API and cache mode or no cache is left on bean configuration.

In cluster mode enum cache is automatically invalidated per code table on other nodes when change on one of nodes occurs.

### Database initialization/maintenance

Any application with persistent storage/database must provide some means how to initialize and maintain database model adn application data.

The traditional approach is making native database scripts that are executed by admin tools outside the application. This is of course possible with Framework too and in this case mongo db uses JavaScript as its database language.

But Framework provides also option of internal execution of database scripts where database scripts are compiled as resources inside application and Framework controls its execution. This gives us advantage of simpler deployment because all resources needed are bundled in single binary package.

Moreover Framework allows to execute scripts written in groovy that access data using application repository or business API. This approach has advantage of making changes consistently for example with technical history change journal that is part of database model.

#### Database physical model, collections, indexes

In No SQL and schema-less databases like MongoDB database management is much simplified when compared to traditional RDBMS. Collection (which is MongoDB equivalent for table) is created automatically with the first insertion or with the first index created.

As index definition is part of declarative entity model developers need not carry about physical database modelling but Framework manages database model on the background.

In many cases application needs some default values in code tables but initial values are also optional part of entity model so they are handled by the Framework.

#### Data interventions/patches

The only worry developer cares about in No SQL world are the model changes and data transformations. Data transformations that convert application data to newer versions or that fix some data due to errors in application are named data interventions or data patches.

Data interventions/patches are numbered by naming conventions and Framework executes them in given order. Framework also track which data intervention/patch number was executed as the last and in next application boot it executes only what was not applied yet.

Data interventions/patches can be implemented as native MongoDB JavaScripts or as groovy scripts which one is easier to do.


### Reports

From our business experience customer prefers reports generated as excel files. For working with office document formats java platform provides excellent library [Appache POI](https://poi.apache.org/) that is used to generate excel reports.

There are some additional libraries built on top of Apache POI that are specialized on binding values to excel cells like [Jett](http://jett.sourceforge.net/) or [Jxls](http://jxls.sourceforge.net/index.html) that could be used for generating excel reports (and in previous Framework solutions they were used) but both have missing fundamental feature of stream processing that makes them unusable for bigger real world reports.

This limitation is unfortunately result of above mentioned libraries architecture so this led us to our custom solution based on pure Apache POI library which does support stream processing if conditions are satisfied. Part of the Framework is library stream-xlsx that provides simple binding per row similar to Jett and Jxls libraries but is efficient in terms of speed and memory for large report files.

Data for reports are prepared as combination of [mongo aggregation queries](https://docs.mongodb.com/manual/core/aggregation-pipeline/) and per row groovy transformations. Mongo aggregation queries are efficient for data retrieval but dynamic data shaping is then much easier in groovy language.

### Printouts

Part of each complex application is generating printouts that are created by binding data values to templates. Printouts compared to reports are generated usually in pdf format and contains more text paragraphs than tabular data. Though principle of binding data to templates is similar in reports and printouts technologies used are very different.

In current state of Framework we use different approach where printouts are created/managed as MS Word documents with binding fields directly supported in MS Office format. This allows customer to create templates by his own and developers only add or fix the binding which is very straightforward process.

The printout engine in Framework supports several interesting features that allows to create very complex and dynamic documents:

* simple binding
* repeater binding for tables or sections with dynamic number of rows
* conditional binding (if/else statement)
* sub-documents included to master document
* after step of joining generated pdf documents

### Open Telemetry

All applications running in one solution must produce logs, traces and metrics. Currently the common standard API for enterprise applications is Open Telemetry. The main purpose of gathering telemetry data is to quickly localize source of error or application misbehavior while application is usually running and users are issuing their business transactions at the same time.


#### Logging

In usual deployment scenario each application create textual logs which are parsed and concentrated in common log database where logs can be searched or statistically analyzed.

Framework itself produces majority of log entries but business developers can add log entries of their own if it is helpful. But everyone who is logging must keep in mind that logging infrastructure consumes resources and log entries must be helpful for someone who is looking at logs in production environment.

Framework logs each entry with the following system properties:

* log time in UTC
* severity - one of INFO, WARN, ERROR, FATAL
* application name - e.g. mum
* thread Id - used to filter out entries from given thread
* log class - internal categorization of log
* transaction Id - used to filter out entries by given transaction
* login - login of user assigned to transaction execution. All permissions are evaluated for this user.

#### Open Telemetry Categories

Framework automatically sends the following log, trace and metrics categories:

* Http client requests - REST interfaces or upload/download requests
    * request - contains url including parameters, logged user, request headers, request body (first 10 000 characters). For upload requests the body is **excluded** intentionally.
    * response - contains url, response status, response headers, body is **excluded** intentionally.
* Database read queries - search queries executed against database
    * request - contains collection, query where condition
    * response - contains only time query spent for index optimizations. data retrieved are **excluded** intentionally.
* Database create/udate/delete queries - queries that change data in database
    * request - contains collection, query where condition, query data
    * response - contains only time query spent.
* Batch jobs - only jobs that really made some changes in database are logged. Jobs that execute queries to find there are nothing to process are skipped completely.
    * start - Job id that started
    * end - Job id that completed
* Http integration requests - outbound calls to external systems
    * request - contains url including parameters, logged user, request headers, request body (first 10 000 characters). For upload requests the body is **excluded** intentionally.
    * response - contains url, response status, response headers, body is **excluded** intentionally.

Example queries:

* Http requests - category c.g.b.f.CommonsRequestLoggingFilter.
* Database search queries - category c.gratex.bl.mongo.MongoEntityFinder
* Database create/udate/delete queries - category c.g.b.i.p.EntityRepository
* Batch job started/completed - category c.g.b.batch.BatchProcessor ( old one c.g.b.batch.BatchCompositeProcessor)

Examples of scenarios

Lookup by request:

1. Find http request by criteria
2. Find all entries that belongs to the same transaction
3. Analyze transaction

Lookup by error:

1. Find error log entry
2. Find all entries that belongs to the same transaction
3. Analyze transaction

## Testing

Spring boot libs framework is tested 

Application created in GDF3 can be tested using JUnit testing library. The tests can be simplified and focused on business logic by using test library with the features like:

- **Database snapshots**: Loading and saving the database snapshot to resource files.
- **Authentication nested scopes**: Easy authentication for preconfigured users and application which can be scoped and nested.
- **Simplified REST**: Simplified calling of REST services with data conversion, stale update check, workflow actions and more.
- **Async processes**: Support for testing async calls and batch processes.

Testing library is integrated with JAQ tooling:
