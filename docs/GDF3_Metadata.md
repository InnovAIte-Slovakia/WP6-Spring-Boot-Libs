
---

<!-- TODO - lradosky summarizes: Explanations in early stages could be more precise, enumerations of features in middle-end are ok, but I could not make a single Hello world based on this -> as a reference fine, but if others are supposed to use it, we need a tutorial-->


### GDF3 Metadata

The **GDF3 Metadata Layer** is an architectural component that defines the application's business logic, data model, and business processes by layer of declarative rules with binding to functions implementing dynamic system behaviour in the programming language of application. The **GDF3 Metadata Layer** uses *metadata-driven approach*, i.e. the application logic is interpreted from metadata at runtime. This metadata acts as a blueprint, dictating data structures, validation rules, user interface layouts, and process flows. Consequently, changes to application behavior can be implemented by modifying the metadata, which is typically faster and less error-prone than altering procedural code. This approach enhances system flexibility and reduces the development cycle time for new features or adjustments. The GDF3 framework therefore enables dynamic application configuration and extension.

The metadata layer can be exported from runtime in form of structured **JSON files** as the centralized, authoritative source for all application configuration. **JSON (JavaScript Object Notation) files** are utilized due to their lightweight, text-based format, which is both human-readable and machine-parseable. This format provides a standardized way to represent structured data, making it suitable for defining complex configurations declaratively. The schema of these JSON files is strictly defined to ensure consistency and validity across the system. The use of a declarative format allows contributors to specify *what* the system should do, rather than detailing *how* it should be done. This abstraction simplifies the definition of business entities, state transitions, and security policies, allowing technical and non-technical stakeholders to define and review application behavior.

The primary objective of this metadata layer is to improve the efficiency of the software development lifecycle through automation by:
*   Reducing the need for repetitive boilerplate code.
*   Automating database schema generation.
*   Generating **RESTful API** endpoints from the metadata configuration.

A **RESTful API** (Representational State Transfer Application Programming Interface) is an architectural style for designing networked applications. It uses a stateless, client-server communication protocol, typically HTTP, to expose resources. In the **GDF3 Metadata Layer**, the metadata definitions for business entities are used to automatically generate a complete set of API endpoints for create, read, update, and delete (CRUD) operations. These generated endpoints adhere to REST principles, including standard HTTP methods (GET, POST, PUT, DELETE), status codes, and a uniform resource interface. This automation removes the need for manual implementation of API controllers and data serialization logic for each entity.

This approach abstracts from common development tasks such as writing data transfer objects, implementing object-relational mapping (ORM) for database entities, and coding validation logic. The framework's runtime engine parses the JSON metadata upon application initialization or in response to specific requests. Based on the parsed metadata, the engine dynamically instantiates in-memory data structures, generates the corresponding database queries, and enforces all specified constraints and business rules. This dynamic interpretation of metadata allows software engineers to focus on defining the business model declaratively, while the framework handles the underlying implementation details.

<!-- TODO - lradosky suggests: this calls for a diagram of the flow described in previous paragraph -->

#### Metadata-Driven Process Orchestration

In contrast to monolithic or microservice architectures where state transition logic is typically implemented within application code across multiple service layers, GDF3 centralizes these behavioral definitions within the metadata layer. This architectural approach makes the business rules and process flows accessible and configurable in a single location. Consequently, a single business entity can be configured to support *multiple parallel lifecycles simultaneously*. Each lifecycle can progress independently, responding to specific user actions or scheduled system events as defined in the metadata.

<!-- TODO - lradosky explains: I believe it makes more sense to first say how GDF3 handles workflows - in metadata layer - and then expand that apart from CRUD it supports more sophisticated workflows -->

The GDF3 metadata architecture provides functionality that extends beyond standard database **CRUD** (Create, Read, Update, Delete) operations. **CRUD** operations represent the four fundamental functions for persistent data storage and management. These functions allow for the creation of new records (C), the retrieval or reading of existing records (R), the modification or updating of records (U), and the deletion of records from a dataset (D). While essential for data management, these operations do not inherently define or enforce business process logic. The GDF3 architecture enables more sophisticated operations than the standard CRUD. It functions as a centralized orchestrator for business processes using its integrated workflow models.

<!-- TODO - lradosky suggests: How about an extra paragraph here that would explain possibilities of more sophisticated (non-CRUD) scenarios in GDF3? Perhaps not to full depth, but to support our claim that GDF3 does more than just the CRUD -->

The framework enables binding custom business logic functions to lifecycle events for automatic execution. The business function is implemented as lambda function taking a context object as a parameter. The context object contains reference to the current entity instance, original entity instance (in case of update), metadata definition and transaction object. Business functions implement imperative logic for business rules, data validations, workflow and security predicates. This functionality provides an interface between the declarative metadata configuration and the execution of imperative business logic at specific points in a process workflow.

<!-- TODO - lradosky suggests: perhaps a diagram where we see simple example of context object, current entity instance, original entity instance (in case of update), metadata definition and transaction object? -->

#### Core Principles

The architecture of the GDF3 metadata layer is based on three primary principles:

*   ***Declarative Configuration***: The system utilizes a declarative paradigm where developers define the desired state and behavior of the application through metadata. This is accomplished by specifying data models, required fields, relational constraints, and state transition logic. The developer specifies *what* the application must accomplish, such as enforcing a unique constraint on a data field. The framework is then responsible for interpreting these declarations and implementing the underlying imperative logic to achieve the defined outcome. This approach abstracts the execution details and allows developers to focus on the business rules rather than the procedural steps of implementation.

*   ***Strict Separation of Concerns***: A strict separation is maintained between the application's business logic definition and its technical implementation. The metadata layer encapsulates the business rules, while the framework handles the underlying execution details. These details include technology-specific implementations such as database query languages (SQL dialects), HTTP request routing, and data serialization formats. This abstraction decouples the business logic from the technology stack. As a result, engineers can modify or define business behavior without needing to manage the low-level implementation, and the underlying platform components can be updated independently.

*   ***Instant Transparency***: The metadata serves as both a system configuration and as a form of *living documentation*. Because the metadata directly drives the system's execution, it provides an accurate and current representation of the application's runtime behavior. This ensures alignment between the documented system specification and its actual implementation. This accurate reflection of system behavior improves communication between technical and non-technical stakeholders and ensures the application accurately models the business domain it is designed to support.

### Architecture of GDF3 Metadata

Applications developed using the **GDF3 framework** utilize metadata for runtime configuration and schema definition <!-- TODO - lradosky suggests: Schema of what? Database structure, comunication format, ...?-->. The metadata is stored in the **JSON format**. **JSON (JavaScript Object Notation) format** is a lightweight, text-based, data interchange standard that is both human-readable and machine-parsable. It represents data structures using a key-value pair syntax and supports ordered lists and nested objects, which is suitable for representing complex, hierarchical configuration data. The GDF3 framework uses this standard for its configuration files to ensure both human readability and interoperability with a wide range of programming languages and development tools. The selection of JSON facilitates efficient parsing and manipulation of the metadata by standard JSON parsers available in all modern programming languages.

<!-- TODO - lradosky suggests: IF we dedicate half a paragraph to explaining what JSON is, we might as well also document it with an example demonstrating its features -->

Each **business entity** is defined within a dedicated JSON metadata file to promote modularity. A **business entity** represents a primary data object within the application's domain, e.g. customer, product, or invoice. It functions as the fundamental structural unit for the application's data and associated logic. The entity's definition within the metadata file encapsulates all its properties, validation rules, and relationships to other entities. This encapsulation ensures that all aspects of a business object are managed from a single, authoritative source file. This design approach simplifies system architecture and maintenance by isolating the definition of each component.

<!-- TODO - lradosky suggests: In previous paragraph - Perhaps also add a sentence or two to highlight that the approach 1 file : 1 entity resembles typical OOP approach where this rule is also often applied (1 file : 1 class) - therefore many developers will find this rule familiar, possibly improving adoption rate and learning curve -->

Each metadata file defines the entity's structural **data model** and can optionally include a list of dynamic **workflow models**. The **data model** specifies the structure of a business entity, detailing its attributes, data types, and constraints. It defines the fields that constitute the entity, such as `string`, `integer`, or `boolean`, and establishes rules like mandatory fields or value ranges. The data model also describes the relationships between the entity and other entities, such as one-to-one or one-to-many associations. This structural definition is used by the framework to generate database schemas, validate data inputs, and construct API payloads. The model serves as the canonical schema for all operations involving the entity. **Workflow models** define the state transitions and business processes associated with an entity. These models are typically represented as state machines or directed graphs within the JSON metadata. Each workflow specifies the sequence of states an entity can occupy and the actions or events that trigger transitions between those states. For instance, an order entity might have a workflow with states such as `Pending`, `Processed`, and `Shipped`. Including these models in the metadata allows for the definition and modification of business logic without altering the application's compiled source code.

The hierarchy of structures defined within a JSON metadata file determines the application's behavior, from the persistence layer (database) to the service layer (API).

#### Hierarchy of structures in a JSON metadata file:

<!-- TODO - lradosky suggests: In previous paragraphs, terms 'data model' and 'workflow model' are established. Then why in the diagram, there is term 'entity model' (as opposed to 'data model')? Pick one and stick with it. If there is a difference, make it very explicit. Moreover,  if I read text in previous paragraph - 'detailing its attributes, data types, and constraints' - I do not see any 'attributes', 'data types' or 'constraints' in the diagram. Instead I see 'object properties' or 'properties'. Why are the terms not consistent? And why are those explicitly stated in text missing in the diagram?-->

```plantuml
@startmindmap Metadata Structure
top to bottom direction
* JSON model
** controller
** collection
** entityModel
*** object (building block)
**** objectProperties
***** property (building block)
***** object (building block)
****** objectProperties
****** additionalProperties
***** array (building block)
****** items
***** oneOf (building block)
****** types
**** additionalProperties
** workflowModels
*** workflow
**** states
***** actions
****** gatewayExclusive
****** followUp
@endmindmap
```


*   **`JSON model`**
    The `JSON model` is the root object and top-level container for the entire metadata configuration file. It serves as the primary entry point for parsing the schema that defines a specific application module or domain <!-- TODO - lradosky wonders: So far, 1 JSON file for a single entity was discussed. What is a schema of application module or domain?  -->. This model encapsulates all other high-level structures, including `controller` definitions for API interactions, `collection` schemas for data presentation, `entityModel` definitions for data structures, and `workflowModels` for business process logic. The `JSON model` acts as the single, authoritative source for the rendering engine and business logic layer. Its comprehensive structure enables the dynamic generation of user interfaces, data validation rules, and state management from a single configuration.

    *   **`controller`**
        The `controller` object defines the mapping to base URL for REST API endpoint handling specific business entity. Depending on the metadata configuration and allowed operations the base URL provides the API for basic CRUD and workflow operations, by REST convention. The REST API definition is for even better transparency described by Swagger UI too.

    *   **`collection`**
        A `collection` object defines the mapping to the primary physical data table created in underlying database engine. The physical tables stores all the data defined by entityModel starting with primary table that holds properties from the top level. The physical model consists of set of physical tables (one for each sub structure) connected with foreign keys to support complex `entityModel`s containing sub object or array structures. Properties can be configured to be stored as JSON structures inside one text column in primary table.

    *   **`entityModel`**
        The `entityModel` provides the canonical schema for a single data entity or business object within the application domain. It functions as the core data model, containing a complete description of the entity's fields, data types, constraints, and validation rules. This model is referenced by other components, such as `collection` views or data entry forms, to ensure data consistency and integrity across the application. An `entityModel` is primarily composed of one or more `object` structures that define its attributes in a hierarchical fashion. It is the fundamental definition used for all data manipulation operations, including creation, retrieval, updating, and deletion (CRUD).

        *   **`object` *(building block)***
            The `object` is a fundamental, reusable component that defines a structured set of key-value pairs, analogous to a standard JSON object. As a designated building block, it is designed to be nested within other structures to compose complex, hierarchical data models. An `object` contains an `objectProperties` definition to explicitly declare its fields and may include an `additionalProperties` rule to manage extensibility. This structure is versatile, used to model everything from a simple grouping of related fields to the entire `entityModel` itself. Its primary function is to group related properties into a single, logical unit with a defined schema.

            *   **`objectProperties`**
                The `objectProperties` structure is a container within an `object` that explicitly defines the named fields or attributes belonging to that object. Each key within this structure corresponds to a property name, and its value is a schema that defines the type and constraints of that property. The associated schema can be a primitive `property`, a nested `object`, an `array` of items, or a `oneOf` structure for conditional validation. This section enforces the static structure of the data, ensuring that all required fields are present and conform to their specified types. It is the core component for defining the explicit schema of an `object`.

                *   **`property` *(building block)***
                    A `property` is the most granular building block, defining a single data field with a primitive data type. It specifies essential attributes of the field such as the type (e.g., string, number, boolean, integer), validation rules (e.g., required, minimum/maximum length, pattern), and UI-related metadata (e.g., label, description, placeholder text). A `property` represents a terminal node in the data model's hierarchical tree structure. It is used within `objectProperties` to define the individual attributes of an entity. This level of definition allows for precise control over data validation and the rendering of corresponding user input controls.

                *   **`object` *(building block)***
                    This is a recursive use of the `object` structure, allowing for the creation of nested data hierarchies. When an `object` is used as a property within another `object`'s `objectProperties`, it models a complex attribute that has its own set of fields. This enables the representation of structured data and parent-child relationships within a single entity model. For example, an `entityModel` for a "User" might contain an "address" `object` with its own properties like "street" and "city". This recursive capability is essential for modeling real-world data structures that are not flat.

                    <!-- TODO - lradosky suggests: If we can have an example for 'object', why not for other elements as well?-->

                *   **`array` *(building block)***
                    The `array` building block defines an ordered list of items, where all items must conform to a specified schema. This structure is used to model one-to-many relationships, such as a list of tags, phone numbers, or line items in an order. The `array` schema specifies the structure of its elements, which can be a simple `property` for a list of primitive values or a complex `object` for a list of structured items. The definition can also include constraints such as the minimum and maximum number of items allowed in the list. This enables the modeling and validation of collections of data within an entity.

                *   **`oneOf` *(building block)***
                    The `oneOf` building block is a schema composition keyword that enforces that instance data must be valid against exactly one of the specified sub-schemas. It provides a list of potential structures, and the data must match one, and only one, of those structures to be considered valid. This is commonly used to model polymorphism, where a field can represent different types of objects depending on context. For example, a "contactMethod" field could be one of an "emailAddress" `object` or a "phoneNumber" `object`. This structure facilitates the creation of flexible and conditional data models that can adapt to different scenarios.

            *   **`additionalProperties`**
                The `additionalProperties` keyword within an `object` schema controls whether properties not explicitly defined in the `objectProperties` section are permitted. When set to `false`, any property not listed in `objectProperties` will cause a validation failure. If set to a schema object, it defines a schema to which all additional, non-specified properties must conform. This mechanism allows for the creation of extensible objects that can accommodate dynamic or arbitrary key-value pairs while maintaining a degree of structural validation. It is frequently used for implementing features like metadata, custom fields, or tags.

    *   **`workflowModels`**
        The `workflowModels` object is a top-level container that aggregates all business process definitions for the application module<!-- TODO - lradosky wonders: The JSON file is supposed to represent a single entity. What does a an application module has to do with it?-->. It encapsulates a collection of individual `workflow` configurations, each representing a distinct, multi-step process or state machine. By grouping these definitions, it provides a centralized registry of all available business workflows. The application's logic layer references `workflowModels` to instantiate and manage the lifecycle of entities according to predefined processes. This structure isolates business process logic from core data models and UI configurations, promoting modularity.

        *   **`workflow`**
            A `workflow` structure defines a specific state machine, outlining the sequence of `states` and transitions that constitute a complete business process. It specifies an initial state, a set of possible intermediate states, and one or more terminal states that conclude the process. The `workflow` contains the rules that govern how an entity transitions from one state to another, including the conditions and `actions` required for each transition. It serves as the formal blueprint for managing the lifecycle of a business object, such as a document approval or an issue resolution process. Each `workflow` is a self-contained and executable model of a specific operational procedure.

            *   **`states`**
                The `states` object is a container within a `workflow` that defines the complete set of possible states in the state machine. Each key in this object is a unique identifier for a state (e.g., "Draft", "InReview", "Published"), and its value is an object describing that state's properties and available `actions`. A state represents a specific status or condition of an entity at a point in time within the workflow. The configuration of `states` dictates the system's behavior and the available user operations when an entity is in a particular phase of its lifecycle. This structure forms the foundational nodes of the workflow graph.

                *   **`actions`**
                    The `actions` object, nested within a specific `state`, defines the set of permissible operations or transitions that can be initiated from that state. Each action represents a user- or system-driven event that can trigger a state change. The configuration for each action specifies its properties, the conditions under which it is enabled, and the target state upon successful execution. These definitions are used by the UI to dynamically render controls, such as buttons or menu items, that allow users to advance the entity through the `workflow`. The set of available `actions` is context-dependent and changes as the entity moves between states.

                    *   **`gatewayExclusive`**
                        A `gatewayExclusive` is a type of action component that models a conditional branching point within a workflow, also known as an exclusive decision gateway. It represents a point where the subsequent path is determined by evaluating a set of mutually exclusive conditions against the entity's data. Based on the first condition that evaluates to true, the workflow transitions to one of several possible downstream states. This structure ensures that only one path is taken from the decision point, preventing parallel or ambiguous state transitions. It is used to implement business rules that direct the flow of the process based on specific criteria.

                    *   **`followUp`**
                        A `followUp` is a type of action component that enforces client to provide required inputs in order to complete the action. The followUp function can return the generic definition of missing input parameters that is interpreted by UI. This way the business process can interact with user to provide additional data and implements some form of human in the loop (HITL). 

### Entity Model Metadata

The entity model describes the hierarchical, nested structure of data that is serialized and deserialized into *JSON format*.

It establishes the defined **schema** that consistently governs how business data is represented, stored, and transported across the *GDF3 framework*. This model acts as the governing contract between the backend *relational database*, the intermediate *application logic*, and the external *client APIs*.

It is constructed from a specific set of fundamental building blocks that define both *structure* and *type*. It consists of the following basic building blocks:

| Building Block | Description | Details & Use Case |
| :--- | :--- | :--- |
| **`object`** | A named, hierarchical value container designed to hold other building blocks within the schema hierarchy. It provides the structure for building complex, nested, and hierarchical domain data types. | During incoming and outgoing client API communication, the framework serializes this block into a standard **JSON object**.<br><br>It establishes the primary structural root of an entity as well as any nested sub-entities.<br><br>Software engineers use this block to logically group related business fields, creating organized and modular *API schemas*. |
| **`array`** | Represents a list, collection, or series of other building blocks within the metadata. | Enables the data model to handle **one-to-many** business relationships or lists of scalar data types.<br><br>During runtime processing and payload serialization, it is transformed into a standard **JSON array**.<br><br>This block is used for multi-valued business attributes, sub-records, or collections where the number of elements is not known in advance.<br><br>Developers use `array` blocks to architect data structures that can grow or shrink based on user input or system events. |
| **`property`** | A ***scalar leaf node*** within the hierarchical JSON metadata structure. It represents a single, specific data point. | Binds to system-level data types defined by the framework, such as *strings*, *integers*, *decimals*, or *booleans*.<br><br>Within REST API JSON payloads, a `property` is serialized as a native **JSON scalar value** corresponding to its configured data type.<br><br>Properties hold the business data, capturing granular attributes like user names, financial amounts, or system identifiers.<br><br>They constitute the most granular level of the data model, to which *validation rules*, *format constraints*, and *persistence instructions* are applied. |
| **`oneOf`** | Introduces structural ***polymorphism*** into the data model, representing a runtime choice among several distinct `object` building blocks. | Enables the framework to select, parse, and instantiate a specific object structure at runtime based on the incoming data payload.<br><br>This polymorphic selection is driven by a dedicated **discriminator property** within the data, which is typically assigned a specific `enum` value.<br><br>It is used for modeling heterogeneous entity types that share common base attributes but also possess unique fields depending on their sub-type.<br><br>Developers can create flexible APIs that handle multiple related data shapes through a single, unified endpoint. |

```plantuml
@startuml Metadata Entity Model
title Entity Metadata Class Model

' Common Modifiers - Applied to all building blocks
class "Common Modifiers" as Common {
  + type: string
  + required: boolean
  + name: string
  + description: string
  + persistent: boolean
  + calculated: boolean
  + internal: boolean
  + framework: boolean
  + saveNullValues: boolean
}

' Property - Scalar leaf node
class "Property" as Property {
  + type: string
  + entityId: boolean
  + generated: boolean
  + identity: boolean
  + itemId: boolean
  + resolve: boolean
  + enum: string[]
  + oneOfId: string
  + default: any
  + columnName: string
  + importName: string
  + regexp: string
  + localized: boolean
  + format: string
  + dbRequired: boolean
  + dmsId: boolean
  + maxLength: int
  + minLength: int
  + multipleOf: number
  + precision: int
  + minimum: number
  + maximum: number
  + exclusiveMinimum: number
  + exclusiveMaximum: number
  + minLengthSearch: int
  + partitionByMonthStart: date
  + partitionByMonthSpan: int
}

' Ref Modifier - Foreign key configuration
class "Ref Modifier" as Ref {
  + repository: stringskill
  + entity: string
  + data: object[]
  + checkConstraint: boolean
  + checkConstraintDiff: boolean
  + cascadeDelete: boolean
  + errorMessage: string
  + resolve: string[]
  + overrideResolve: boolean
}

' Index - Database index configuration
class "Index" as Index {
  + name: string
  + fields: string[]
  + unique: boolean
  + text: boolean
  + filter: string
  + drop: boolean
  + applicationUniqueCheck: boolean
}

' SubCollection - Separate table storage configuration
class "SubCollection" as SubCollection {
  + name: string
  + global: boolean
  + lazyLoad: boolean
}

' Object - Hierarchical container
class "Object" as Object {
  + type: string
  + objectProperties: object
  + additionalProperties: boolean|object
  + additionalPropertiesAny: boolean
  + maxItems: int
  + indexes: Index[]
  + subCollection: SubCollection
  + columnName: string
  + projectionExcludeReadProperties: string[]
  + projectionExcludeProperties: string[]
  + projectionIncludeProperties: string[]
  + versionInterval: boolean
  + classModelSplit: boolean
  + classModelLeftRight: boolean
  + beanPath: string
  + className: string
  + baseClass: string
  + useJavaClass: boolean
  + generateJavaClass: boolean
}

' Array - Ordered list
class "Array" as Array {
  + type: string
  + items: object|property|oneOf
  + minItems: int
  + maxItems: int
}

' OneOf - Polymorphic structure
class "OneOf" as OneOf {
  + type: string
  + types: object[]
  + className: string
  + classModelSplit: boolean
  + discriminator: string
  + enum: string[]
}

' Attachment Points - Entity Model
class "Attachment Points" as AttachmentPoints {
  == Entity Model Attachments ==
  + init.rules
  + input.validations
  + input.rules
  + delete.rules
  + save.validations
  + save.rules
  + predicates (entity)
  
  == Function Types ==
  + Rules
  + Validations
  + Predicates
  
  == Function Modifiers ==
  + name: string
  + description: string
  + priority: int
  + implementedInClass: string
}

' Relationships
Common <|-- Property : applies to
Common <|-- Object : applies to
Common <|-- Array : applies to
Common <|-- OneOf : applies to

Object *-- "objectProperties" Property
Object *-- "indexes" Index
Object *-- "subCollection" SubCollection
Property --> Ref : uses

Array *-- "items" Property
Array *-- "items" Object
Array *-- "items" OneOf

OneOf *-- "types" Object

AttachmentPoints *-- Common : contains

@enduml

```

#### Common Modifiers (All Building Blocks)

These modifiers apply to all building block types, including `object`, `array`, `property`, and `oneOf`.

| Modifier | Description |
| :--- | :--- |
| **`type`** | This modifier defines the structural data classification or primitive type of the item being modeled in the JSON schema.For defining nested structures, it can be assigned values such as `object`, `array`, or `oneOf` to establish the data hierarchy. For defining leaf nodes, it maps to one of the primitive data types supported by the GDF3 framework, such as `string`, `int32`, or `boolean`. Note: `int32`, `int64`, `decimal`, `currency`, `objectId`, and other GDF3-specific types are internal framework types that map to standard JSON Schema types (`integer`, `number`, `string`) during JSON Schema generation for API documentation.<br><br>This configuration metadata is a primary component of the schema, as it dictates how the framework will *parse*, *validate*, *serialize*, and *deserialize* the data during network transit. The type definition also influences the database column types that are generated during framework-driven database schema migrations. This ensures consistency between the application's data model and the underlying database storage structure. |
| **`required`** | This boolean flag determines whether a non-null value for the item is mandatory during data creation or modification operations.If set to `true`, the framework's validation engine enforces the presence of this item and rejects API requests that do not include it.<br>If set to `false`, the item is considered optional, allowing the framework to accept data payloads with empty or missing values.<br><br>This flag allows developers to enforce data completeness constraints without writing custom validation code. It provides a declarative mechanism for defining the core data integrity rules directly within the schema. The default behavior promotes flexibility unless a stricter contract is explicitly defined.<br><br>**Default value**: `false`, which ensures backward compatibility and API leniency unless overridden. |
| **`name`** | This modifier provides the human-readable business name assigned to the data item.It is utilized by client-side applications for labeling UI elements or formulating user-facing error and alert messages. It provides a standardized way to reference the business context of the field across different teams, both technical and non-technical.<br><br>By embedding the business name within the source metadata, frontend applications can dynamically generate forms and data tables without hardcoding field labels. This metadata-driven approach can accelerate UI development and helps ensure consistent business terminology is presented to the end user. This practice reduces the maintenance overhead associated with keeping UI labels synchronized with the data model. |
| **`description`** | The description modifier provides a detailed, long-form business explanation of the item, detailing its intended purpose and usage context.It functions as embedded documentation that can be presented in application UI tooltips, contextual help menus, or auto-generated API portals. It clarifies the intended business usage of the item in more detail than is possible with the `name` modifier.<br><br>This modifier is useful for onboarding new developers, as it provides business context alongside the data model definition. It helps bridge the gap between technical schemas and the business requirements they are intended to fulfill. This embedded information improves the maintainability and comprehensibility of the data model over time. |
| **`persistent`** | This flag dictates whether the framework should store the item in the backend relational database storage system.If marked as `true`, the framework's ORM layer will map the property, generate the corresponding schema columns, and save the data during transaction commits.<br>If marked as `false`, the data point exists in memory during runtime processing and is ignored during all database write operations.<br><br>If a parent item is marked as not persistent, all of its nested sub-items inherit this non-persistent state by default. This allows for entire sub-trees of a data model to be treated as transient. This behavior is useful for temporary calculation results or runtime-only state.<br><br>**Default value**: `true`. |
| **`calculated`** | A calculated item is one that derives its value from backend server logic rather than from direct client input.When this flag is set to `true`, the item becomes read-only for all application clients connecting via the REST API. Client attempts to write or alter the value of a calculated item are ignored or rejected by the framework.<br><br>If a parent container item is defined as calculated, all of its nested sub-items are also considered calculated by inheritance. This ensures that complex, derived data structures remain under the control of server-side logic. This modifier is a security and data integrity feature.<br><br>**Default value**: `false`, meaning data fields accept user input unless restricted. |
| **`internal`** | This security flag is used to hide a data item from the public client REST API.If set to `true`, the item is managed internally by backend server logic and is not exposed for reading or writing over any REST endpoints. This flag is used for internal system flags, state trackers, or auditing timestamps that should not be exposed to external clients.<br><br>Similar to the `calculated` flag, marking an item as internal propagates this state to all its nested sub-items. This provides a mechanism to conceal entire branches of the data model from external consumers. This is critical for protecting sensitive system-level information.<br><br>**Default value**: `false`. |
| **`framework`** | This modifier marks the item as an infrastructural or technical value required solely by the underlying software system.It indicates that the data item does not carry direct business meaning or relevance for the end user. This flag is employed to identify items such as optimistic concurrency tokens, internal message routing flags, or low-level cross-system integration identifiers.<br><br>By flagging these fields, reporting tools and higher-level business logic layers can ignore them during standard business data processing and analysis. This allows business-focused applications to operate on a cleaner, domain-specific view of the data. It separates operational concerns from business logic.<br><br>**Default value**: `false`. |
| **`saveNullValues`** | This configuration flag overrides the framework's default JSON serialization behavior regarding null values.If set to `true`, the framework will include the item and all its sub-items in the generated JSON network output payload, even if their value is `null`.<br>If not set to `true`, `null` values are omitted from the JSON payload to reduce network bandwidth usage and payload size.<br><br>This feature is useful when integrating with legacy systems that expect a consistent JSON structure regardless of data presence. It provides control over the verbosity of the serialized output to meet specific endpoint requirements. This ensures interoperability with consumers that have strict schema validation rules.<br><br>**Default value**: `false`. |

#### Property Modifiers

These modifiers configure the behavior, validation constraints, and relational mapping of `property` definitions.

| Modifier | Description | Details |
| :--- | :--- | :--- |
| **`entityId`** | Designates the property as part of the entity's primary key. | It informs the framework how to uniquely identify records during database lookups, joins, and updates.<br><br>Without this flag, the ORM cannot distinguish between individual records, which prevents the execution of update and delete operations.<br><br>This is a mandatory requirement for any top-level persistent entity.<br><br>**Default**: `false` |
| **`generated`** | Indicates the property's value is generated by the backend server, not provided by the client. | For `objectId` types, this setting triggers the generation of a new universally unique identifier (UUID).<br><br>For `int32` and `int64` types, it triggers the generation of a sequential integer value.<br><br>This mechanism supports data uniqueness and decouples key generation from the client application.<br><br>**Default**: `false` |
| **`identity`** | Delegates primary value generation to the underlying relational database engine. | When set to `true`, the property value is supplied by the database's identity column feature, such as an auto-incrementing sequence.<br><br>This approach is used to maintain sequential numeric primary keys at the database level, which mitigates the risk of application-tier race conditions during key generation.<br><br>Its usage determines how the ORM formulates SQL `INSERT` statements for the entity. |
| **`itemId`** | Marks a property as a unique identifier within the context of a parent JSON array. | This modifier is applied when a property belongs to an `object` nested inside an `array` or `oneOf` block.<br><br>This enables the framework to track, identify, and update individual array elements during merge operations, which prevents overwriting the entire array.<br><br>**Default**: `false` |
| **`resolve`** | Marks a property within an entity as the default resolution target. | If set to `true`, this property's value is returned by default when this entity is referenced by another entity's `ref` configuration.<br><br>It establishes a standard display field, such as 'Name' or 'Code', for use across the system, reducing redundant configurations. |
| **`enum`** | Defines a list of acceptable scalar string values for the property. | It constrains incoming client input to the predefined values listed in the metadata array.<br><br>It is used in conjunction with the `oneOfId` modifier to determine which polymorphic object type to instantiate. |
| **`oneOfId`** | Marks the property as the discriminator key used to resolve a polymorphic `oneOf` block. | It signals to the runtime that this property's string value determines which object type from the schema is active for a given instance.<br><br>The property using this flag must be paired with an `enum` modifier to define the valid discriminator states. |
| **`default`** | Establishes a fallback value for the property if the client omits it from the payload. | The backend injects this value during new entity creation or data processing.<br><br>It supports data consistency, can prevent null-value errors, and establishes baseline values for optional fields. |
| **`columnName`** | Maps the JSON property to a specific database column name. | This is used when the framework's default naming conventions conflict with existing database schemas or other naming restrictions.<br><br>It overrides the default property-to-column name translation process. |
| **`importName`** | Defines the column header or data field name to be used when importing data from external sources. | It binds an external data identifier, such as from a spreadsheet or CSV file, to this entity property.<br><br>This facilitates the development of data ingestion routines by defining the mapping in the metadata. |
| **`regexp`** | Enforces text validation by applying a regular expression pattern to the property's string value. | The framework evaluates the input against this pattern and rejects the input if it does not match.<br><br>It is available only for properties mapped to the `string` data type.<br><br>This is used for formats such as serial numbers, national IDs, or postal codes. |
| **`localized`** | Configures a string property to support multiple languages. | When set to `true`, the database schema is structured to store distinct translations for each supported language.<br><br>This flag is available only for properties defined as the `string` data type.<br><br>This feature supports the development of applications with internationalization requirements. |
| **`format`** | Applies standard format validation constraints to the generated JSON Schema for the API. | It specifies that the property value must conform to standard string formats, such as `email`, `uri`, or `date-time` (ISO 8601). Note: The GDF3 framework type `datetime` maps to JSON Schema `string` with format `date-time` (hyphenated) for OpenAPI compliance. The framework's internal type name (`datetime`) differs from the JSON Schema format name (`date-time`).<br><br>This aligns the metadata with standard OpenAPI validation rules, so that API documentation reflects runtime behavior. |
| **`dbRequired`** | Specifies that the corresponding database column must contain a value, even if the client is not required to provide it. | This indicates that the backend logic is responsible for populating the value before database persistence.<br><br>It decouples the API payload requirement from the database schema `NOT NULL` constraint.<br><br>**Default**: `false` |
| **`dmsId`** | Marks the property as an identifier for a resource in an external Document Management System (DMS). | The framework handles properties with this flag using specific binary and document processing logic.<br><br>This routes file uploads, streaming, and document access through the designated subsystems.<br><br>**Default**: `false` |
| **`maxLength`** | For variable-length types (`string`, binary), this enforces an upper limit on size. | It determines the maximum number of characters or bytes that the validation engine and corresponding database column will accept.<br><br>This serves as a control against buffer overflow or database truncation errors.<br><br>**Default**: `512` |
| **`minLength`** | For variable-length types, this enforces a lower limit on size. | It determines the minimum number of characters or bytes required for the input to be considered valid.<br><br>This is used for enforcing password policies or required text input.<br><br>**Default**: `0` |
| **`multipleOf`** | Restricts numeric inputs to values that are a multiple of the provided number. | This is used for enforcing decimal precision, for example, `0.01` for currency values.<br><br>It supports mathematical consistency and defined rounding for quantitative and financial fields. |
| **`precision`** | For decimal and floating-point types, this limits the maximum number of digits allowed after the decimal point. | It controls data precision at the application validation tier and the database schema generation tier.<br><br>**Default**: `4` for decimal types, `2` for currency types. |
| **`minimum`** | For numeric types, this establishes an inclusive lower boundary. | The validation engine requires that a submitted value is greater than or equal to this specified minimum.<br><br>It prevents the ingestion of values below the specified boundary. |
| **`maximum`** | For numeric types, this establishes an inclusive upper boundary. | The validation engine requires that a submitted value is less than or equal to this specified maximum.<br><br>It is used to enforce system capacity or data type limits. |
| **`exclusiveMinimum`** | For numeric types, this establishes an exclusive lower boundary. | The validation engine requires that the submitted value is greater than this modifier's value.<br><br>This is used for enforcing constraints such as non-zero or positive values. |
| **`exclusiveMaximum`** | For numeric types, this establishes an exclusive upper boundary. | The validation engine requires that the submitted value is less than this modifier's value.<br><br>This is used for percentage bounds, for example, a value that must be less than 100. |
| **`minLengthSearch`** | Defines the minimum number of characters required to execute a database search query. | This applies when the property is used in a SQL filtering condition.<br><br>It prevents the execution of resource-intensive, broad wildcard queries that can result from minimal character inputs. |
| **`partitionByMonthStart`** | For architectures using time-based SQL table partitioning, this specifies the start date for the first partition. | It establishes the start date for the automated partitioning strategy for time-series data entities.<br><br>By default, the framework generates partitions for a 10-year period based on this start date. |
| **`partitionByMonthSpan`** | For time-based partitioning, this defines the time duration of each database partition. | It specifies the number of calendar months of data to be grouped into a single SQL partition.<br><br>This allows the configuration to balance table size against index complexity.<br><br>**Default**: `1` |

---

##### The `ref` Modifier

The `ref` modifier configures a property as a foreign key, establishing referential integrity with another entity. It specifies that the property's value must match an existing primary key in the referenced entity. This modifier is used to define relational data models, which abstracts the underlying SQL join validation logic. It contains a nested object of sub-modifiers to configure the reference behavior, validation rules, and data fetching strategies.

###### `ref` Sub-Modifiers

| Sub-Modifier | Description |
| :--- | :--- |
| **`repository`** | Defines the name of the repository component that serves as the data source for the referenced entities. By convention, this is the target entity name with a 'Repository' suffix.<br><br>This links the metadata model to the compiled backend components. |
| **`entity`** | Specifies the case-sensitive name of the entity model being referenced. The framework uses this name to locate the referenced entity model within its associated JSON definition file. |
| **`data`** | Provides a static data source defined within the metadata file, which bypasses a database query. It contains a list of object values representing the acceptable primary keys and descriptions.<br><br>This is used for managing static enumerations, configurations, or fixed state lists. |
| **`checkConstraint`** | Controls whether the framework validates the property's value against the referenced repository during save operations. If `true`, the framework confirms the value exists in the target entity table before committing the transaction.<br><br>If `false`, validation is skipped. This can be used for loosely coupled or eventually consistent integrations.<br><br>**Default**: `true` |
| **`checkConstraintDiff`** | A conditional optimization that limits when the referential validation query occurs. If `true`, the framework executes validation only if the foreign key value has changed during an update operation.<br><br>If `false`, validation is applied every time the entity is saved, regardless of whether the value was modified.<br><br>**Default**: `true` |
| **`cascadeDelete`** | Configures the deletion behavior between the parent (referenced) and child (referencing) entities. If `true`, deleting a record in the referenced (parent) repository will cascade and delete all child entities that hold the matching foreign key.<br><br>This supports relational cleanup and prevents orphaned records, which mirrors the behavior of SQL `ON DELETE CASCADE`. |
| **`errorMessage`** | Defines a custom text message to be returned when referential integrity validation fails. Instead of a generic database error, the API returns this text to assist the client in correcting the input.<br><br>This improves the API's error handling. |
| **`resolve`** | Specifies which properties from the referenced entity should be fetched and returned to the client. Enables the API to return display names (e.g., a user's name) in addition to the foreign key value.<br><br>This reduces the need for client applications to make subsequent lookup requests to fetch related data. |
| **`overrideResolve`** | Determines how the current `resolve` list interacts with default resolve properties on the referenced entity. If `true`, the list defined here replaces the default configuration on the referenced entity.<br><br>If `false`, the two lists are merged to provide a combined set of resolved properties.<br><br>**Default**: `false` |

#### Object Modifiers

These modifiers define the structural, relational, and physical database characteristics for `object` building blocks.

***

**`objectProperties`**

The `objectProperties` modifier contains the named collection of all sub-building blocks nested within the current object. It defines the object's structure by listing its constituent properties. This collection maps directly to the keys expected in a JSON payload. Each entry specifies the name and data type of a nested field. This modifier is the primary mechanism for declaring the schema of a JSON object.

*   It maps to the *JSON keys* in the network payload and defines whether those keys represent properties, arrays, or other nested objects.
*   It represents the structural definition of the object and is a frequently edited block in the schema.
*   It functions as the *data dictionary* for the *JSON node* it governs.
*   Software engineers use this modifier to define the hierarchy of the *domain model*.

***

**`indexes`**

This metadata modifier instructs the framework to generate specified physical *database indexes* when the entity is persisted to the *underlying database engine*. This allows for the declarative definition of database indexes directly within the application's metadata. The framework uses this information to create the corresponding index structures during schema migration or deployment. This approach centralizes performance-tuning configurations with the domain model definition. The modifier includes several sub-modifiers to control the behavior and structure of the resulting database index.

*   It allows developers to optimize *database query performance* without writing *database specific scripts*.
*   It contains several sub-modifiers designed to configure the behavior and structure of the resulting database index.
*   It facilitates database performance tuning within the declarative domain model.

| Sub-Modifier | Description | Default |
| :--- | :--- | :--- |
| **`name`** | Defines the name assigned to the generated physical database index within the *SQL engine*. This ensures predictable naming conventions are maintained across different database environments. | N/A |
| **`fields`** | Specifies the list of property names that constitute the columns of the generated index. The order of these fields dictates the internal structure, *B-tree layout*, and optimization strategy of the resulting composite *SQL index*. | N/A |
| **`unique`** | Determines whether the database index enforces data uniqueness across the targeted fields. If set to `true`, the database engine will reject insert or update operations that result in duplicate data combinations for the indexed columns. If `false`, the index is used only for performance enhancement. | `false` |
| **`text`** | Instructs the framework to generate a *full-text search database index* instead of a standard *B-tree index*. If set to `true`, the targeted string values are indexed to support word-by-word and fuzzy search queries within the database. | `false` |
| **`filter`** | Allows the creation of a *partial expression database index* by defining an *SQL `WHERE` condition* in the metadata. The resulting index will include only the database rows that satisfy this condition, which can reduce storage space and improve query performance for specific use cases. | N/A |
| **`drop`** | If set to `true`, this flag instructs the framework to drop an existing, named physical database index instead of creating it. This is used to manage the index lifecycle and remove unused indexes as data query patterns change. | `false` |
| **`applicationUniqueCheck`** | A validation flag that instructs the application layer to execute a `SELECT` query to check for potential data duplicates before attempting a save operation. If `true`, the application can intercept a potential unique violation and provide a business-level message instead of allowing the operation to fail with a database constraint exception. | `false` |

***

**`subCollection`**

This modifier allows the data for a nested object to be stored in a *separate physical database table*. This is a common strategy for managing hierarchical data structures or for decomposing large entities into smaller, related tables. Using a separate table can improve performance and maintainability for certain data models. It is particularly useful for implementing one-to-many relationships where the child objects have their own lifecycle. The modifier provides sub-options to control table naming and data loading strategies.

*   It is used for managing *recursive hierarchical data shapes* and for decomposing large, single-table entities into smaller relational tables.
*   It provides sub-modifiers to control the table naming and data loading strategies of the secondary relational table.
*   It helps address the *object-relational impedance mismatch* at runtime.

| Sub-Modifier | Description | Default |
| :--- | :--- | :--- |
| **`name`** | Specifies the base name used for the generated physical database table. Depending on the `global` flag, this acts as either the full *SQL table name* or as a suffix appended to the parent entity's table name. | N/A |
| **`global`** | Determines the naming scope of the generated sub-collection table. If `true`, the `name` modifier is treated as the globally unique database table name. If `false`, the framework constructs the table name by combining the parent entity's table name as a prefix with the provided `name` as a suffix. | `false` |
| **`lazyLoad`** | A performance optimization flag that dictates how the *ORM framework* retrieves the sub-collection data. If set to `true`, the data is loaded *lazily* on-demand when requested by the business logic. If `false`, the data is loaded alongside the parent entity via an *eager SQL join*. | `false` |

***

**`columnName`**

This modifier acts as a *physical database column prefix* applied to all properties nested within this object. It is used to avoid naming collisions when multiple nested objects are flattened into a single database table. This prefix is prepended to the column name generated for each property within the object's scope. This functionality is useful when mapping complex object hierarchies to a relational schema. It also provides a mechanism to conform to legacy database naming conventions.

*   It resolves database naming conflicts and circumvents restrictive database column naming rules when default name generation is insufficient.
*   It scopes the nested column names to prevent schema collisions within flattened relational tables.
*   It provides flexibility when mapping *JSON to legacy SQL* schemas.

***

**`additionalProperties`**

This schema modifier controls whether properties not explicitly defined in the `objectProperties` collection are permitted. It can be set to `false` to disallow any additional properties, or to a schema object to define a schema that all additional properties must conform to.

*   When set to `false`, any property not listed in `objectProperties` will cause a validation failure. This is the default behavior when `additionalProperties` is not specified.
*   When set to a schema object, it defines the schema that all additional, non-specified properties must conform to. This provides a way to handle dynamic keys in a payload while still enforcing a schema on their corresponding values. This pattern is commonly used for implementing key-value maps.
*   It defines the single data type allowed for all properties whose names are not listed in the `objectProperties` array.
*   It allows the object to accept *dynamic network keys* while enforcing a schema on the values assigned to those keys.
*   It restricts dynamic properties to the specified building block type and is used for mapping generic *key-value maps* into the API.

***

**`boolean additionalPropertiesAny`**

This flag relaxes schema validation for any unlisted, dynamic properties within the object. When set to `true`, the object will accept properties not defined in the schema, regardless of their data type. This provides maximum flexibility for ingesting unstructured or partially structured data payloads. Using this flag effectively bypasses type safety for the dynamic portion of the object. It should be used in scenarios where the structure of incoming data is unknown or highly variable.

*   If set to `true`, the object will accept dynamic network keys containing any data type.
*   It provides flexibility for ingesting *unstructured or generic JSON payloads* from external systems.
*   It bypasses schema type validation for dynamic properties on the object.

***

**`maxItems`**

When dynamic properties are enabled via the `additionalProperties` modifier, this modifier acts as a *safety limit*. It restricts the maximum total number of properties that the object can contain. This count includes both properties explicitly defined in the schema and those added dynamically. The primary purpose of this limit is to prevent resource exhaustion caused by excessively large incoming payloads. It serves as a security and stability control for objects that support dynamic properties.

*   It restricts the maximum number of combined properties (both explicitly defined and dynamically added) that the object can contain.
*   It helps prevent *memory exhaustion attacks* resulting from large incoming payloads.
*   It is a *security safeguard* for dictionary-based object architectures.

***

**`projectionExcludeReadProperties`**

An optimization modifier that limits the default *API payload size* when fetching lists of entities. It specifies a list of properties that the framework should exclude from the network response. This exclusion applies when a client performs a generic list-read operation without providing a specific *projection mask*. By omitting large or unnecessary fields by default, this modifier can improve network performance and reduce database load. It is a mechanism for implementing lean API responses for collection-based endpoints.

*   It lists properties that the framework excludes from the network response if the client performs a generic *list read* without providing a *projection mask*.
*   It improves network performance and database load for list views by omitting large or unnecessary data.
*   It enforces *lean API responses* by default.

***

**`projectionExcludeProperties`**

An optimization modifier intended for single-entity read operations. It specifies properties that should be omitted by default when a client requests the details for a single entity. This behavior is triggered when the request does not include a specific *projection mask* to override the default. This is commonly used to hide large binary fields or sensitive data that should only be returned upon explicit request. This ensures that standard detail views remain performant and do not expose unnecessary data.

*   It lists large or sensitive properties that are omitted by default when a client requests a single entity's details without providing a *projection mask*.
*   It is used to hide *binary fields* or *sensitive security fields* unless they are explicitly requested by an authorized client.
*   It helps ensure that detail views remain performant.

***

**`projectionIncludeProperties`**

A restrictive optimization modifier that operates as an *allow-list* for default entity reads. If this modifier is defined, the backend will include only the specified properties in the response for a generic read operation. All other properties of the entity are automatically excluded from the payload. This represents a strict approach to minimizing network payload size and controlling data exposure. It is typically used when an entity contains many fields, but only a small subset is needed for most client use cases.

*   If defined, the backend will include only the specified properties and exclude all others when a generic read occurs.
*   It represents a strict approach to *network payload minimization* and *data exposure control*.
*   It is used when an entity is large, but only a small subset of its data is generally required by clients.

***

**`versionInterval`**

This flag enforces a *temporal versioning pattern* on the object. If set to `true`, the framework validates that the object contains two mandatory date properties named `from` and `to`. These two properties together establish the object's validity lifespan or time interval. This feature is designed for historical data modeling use cases. It helps ensure that no gaps or overlapping intervals exist within an entity's version history.

*   If set to `true`, the framework validates that the object contains two date properties named `from` and `to`, which establish the object's validity lifespan.
*   It is used for *historical data modeling* to ensure no gaps or overlapping intervals exist within the entity's history.
*   The default value is `false`.

***

**`classModelSplit`**

This documentation modifier controls how visual *technical documentation* is generated. If set to `true`, the documentation generation tool will separate the generated *class diagrams*. This places the specified object and its sub-objects into distinct visual models. This can be used to break down large, complex object hierarchies into more manageable diagrams. The purpose is to improve the readability of the generated documentation.

*   If set to `true`, the documentation generation tool separates the generated *class diagrams*, placing this object and its sub-objects into distinct visual models.
*   The default value for this rendering flag is `false`, which groups them together.
*   It prevents the generation of large, unreadable *UML diagrams*.

***

**`classModelLeftRight`**

An aesthetic modifier used by the automated *technical documentation generation engine*. It controls the layout orientation of the generated class diagrams for the specified object. If set to `true`, the diagrams for this object and its sub-objects will be drawn using a horizontal left-to-right layout. The standard layout is a top-to-bottom orientation. This option can improve the readability of entity structures that are particularly wide.

*   If set to `true`, the generated class diagrams for this object and its sub-objects will be drawn using a horizontal *left-to-right layout* instead of the standard top-to-bottom layout.
*   The default value is `false`.
*   It is used to improve the readability of wide entity structures in generated documentation.

***

**`beanPath`**

This integration modifier defines the fully qualified *Java namespace path* and bean name associated with the object. It serves as a bridge between the declarative *JSON metadata definition* and the compiled backend *Spring architecture*. This path allows the framework to locate the intended custom business logic bindings within the *Java classpath*. It provides the physical link that connects the JSON schema definition to its corresponding Java implementation. This is necessary for frameworks that dynamically wire components based on metadata.

*   It bridges the gap between the declarative *JSON metadata definition* and the compiled backend *Spring architecture*.
*   It allows the framework to locate the intended custom business logic bindings within the *Java classpath*.
*   It provides a link between the *JSON* definition and the *Java* implementation.

***

**`className`**

This integration modifier specifies the fully-qualified *Java class name* used by the backend *ORM*. This class is used to map, *serialize*, and *deserialize* the object's data payload. It ensures that the incoming *JSON structure* is cast into the correct, strong-typed *Java domain model*. This explicit mapping is required for custom data parsing and handling within the application's business logic. It maintains data fidelity between the untyped JSON payload and the typed *Java layer*.

*   It ensures the incoming *JSON structure* is cast into the correct, strong-typed *Java domain model*.
*   Without this mapping, custom data parsing would fail.
*   It ensures data fidelity in the *Java layer*.

***

**`baseClass`**

This modifier defines the *Java base class* or *abstract superclass* that the serialization class must inherit from. This applies to both automatically generated and explicitly mapped classes. It allows developers to inject common architectural patterns, shared interfaces, or utility methods into the object's domain layer representation. This promotes *code reuse* and *architectural consistency* across different entities defined in the schema. The inheritance is driven directly from the *JSON metadata*.

*   It allows developers to inject common architectural patterns, shared interfaces, or utility methods into the object's domain layer.
*   It promotes *code reuse* and *architectural consistency* driven by *JSON metadata*.

***

**`useJavaClass`**

This flag instructs the framework to attempt *strongly-typed Java mapping* for the object. If set to `true`, the framework will use the specified Java serialization class if it exists in the classpath. If the class is not found, the framework will fall back to parsing the data into generic *Java Map* and *List* data structures. This allows for a hybrid approach to data handling, supporting both typed and untyped structures within the same system. The default value is `true`.

*   If set to `true` and the specified Java serialization class exists in the classpath, the framework will use it; otherwise, it will parse data into generic *Java Map* and *List* structures.
*   The default value is `true`.
*   It allows for a hybrid approach to typed and untyped data handling.

***

**`generateJavaClass`**

This modifier is a directive for the framework's build-time *source code generator*. If set to `true`, the code generator will automatically construct a *boilerplate Java class* that represents the object's *JSON structure*. This encourages the use of strong typing by default within the application. If set to `false`, code generation is skipped for this object, which is useful if a custom implementation is provided manually. The default value is `true`.

*   If set to `true`, the code generator will construct a *boilerplate Java class* representing this object's *JSON structure*.
*   If set to `false`, code generation is skipped for this object.
*   The default value is `true`, which encourages *strong typing*.

#### Array Modifiers

These modifiers define the structural constraints, boundaries, and element types for dynamic array structures.

| Modifier | Description |
| :--- | :--- |
| **`items`** | This is a **mandatory structural modifier** that defines the data type for all elements contained within the array. It specifies whether the array contains `object` structures, scalar `property` types, or polymorphic `oneOf` definitions. The `items` modifier enforces **type consistency** across all elements within the array instance. This constraint is applied during operations such as *network parsing* of incoming data and *database serialization* for storage. An array definition that omits this modifier is considered untyped, which can lead to data integrity issues and runtime errors. The framework validates the `items` constraint at load time when the metadata is parsed, and also at runtime during data validation. |
| **`minItems`** | This **validation modifier** specifies the *minimum number* of elements an array must contain to be considered valid. It is used to prevent the submission of empty or insufficiently populated arrays in contexts where business logic requires a certain quantity of data. By enforcing a minimum element count at the schema level, it helps ensure that *downstream processes* receive a sufficient volume of data to execute correctly. This validation can reduce the need for explicit *empty-array logic checks* within the application code. The constraint is evaluated during data validation, rejecting any array that does not meet the specified minimum. |
| **`maxItems`** | This **validation modifier** establishes the *maximum number of elements* permitted within the array. It serves to *protect the application and database* from performance degradation that can result from processing excessively large data sets. By setting a defined upper bound, it functions as a **security defense** mechanism against certain denial-of-service vectors. These vectors include *unbounded data ingestion attacks*, where a malicious actor sends a large volume of data to consume system resources. It also mitigates the impact of unintentional client-side issues, such as *runaway client loops*, that could generate an unexpectedly high number of array elements. |

#### OneOf Modifiers

These modifiers are used to configure *polymorphic behavior* within **`oneOf`** structures. They provide the necessary metadata for the system to handle data payloads that can conform to one of several predefined schemas. This allows for the definition of a field that can accept multiple, distinct object types at runtime. The specific modifier used determines how the structure is defined, how it is handled in the application code, and how it is represented in generated documentation. Each modifier serves a distinct purpose in the lifecycle of a polymorphic data model.

| Modifier | Description |
| :--- | :--- |
| **`types`** | The **`types`** modifier is a *structural modifier* that contains a list of all permissible object data type definitions for the polymorphic field. This list defines the complete set of schemas that a data payload can validate against at runtime. Each entry in the list corresponds to a potential structure the **`oneOf`** field can assume. The runtime engine uses this list to identify and validate the incoming data against one of the specified types. Therefore, this modifier is fundamental to establishing the contract for the polymorphic data.- Each option defined in this list represents an *exclusive structural execution path* for the data payload. This means that at any given time, the data can only conform to one of the specified object types, not multiple. The selection of one type precludes all others for a given instance of the data. This exclusivity is enforced during data validation and processing. The system's logic branches based on which of these paths is chosen.<br>- Each listed object type must contain a **`oneOfId`** *discriminator property* with a unique **`enum`** value. This property allows the runtime engine to unambiguously identify which object type is present in a given data payload. The value of the discriminator field is matched against the `enum` values of the potential types to select the correct schema for deserialization and validation. Without a unique discriminator for each type, the runtime would be unable to resolve the polymorphism. This mechanism is the primary method for type identification within the **`oneOf`** structure.<br>- This modifier defines the bounded set of all possible structures for the polymorphic field. Any data structure not explicitly listed in the `types` array is considered invalid for this field. This provides a strict contract for consumers and producers of the data. The scope of polymorphism is therefore limited to the schemas enumerated within this modifier. This exhaustive definition is essential for type safety and predictable system behavior. |
| **`className`** | The **`className`** modifier is an *integration modifier* that specifies the fully-qualified name of the **Java wrapper class** used to *serialize* and *deserialize* the polymorphic options. This class acts as a container or interface in the application's Java layer for the **`oneOf`** data structure. It provides a single entry point for handling data that could be one of several underlying types. The specified class name is used by code generation tools to create the appropriate Java type bindings. This facilitates the integration of the polymorphic data model with the application's business logic.- This modifier enables the generation of a single, **strong-typed Java type** that can hold any of the object configurations chosen at runtime. This wrapper type abstracts the polymorphism away from the consuming code, providing a consistent interface. The application can then interact with this single type, with internal mechanisms handling the specific instance of the object present. This approach improves type safety and simplifies the application code that consumes the polymorphic data. It serves as a common supertype or container for all possible variations.<br>- The specified class serves as the **base class** or common interface for all polymorphic variations in the Java application tier. Each of the concrete types defined in the `types` modifier will typically extend or implement this base class. This allows for standard object-oriented patterns, such as polymorphism, to be used when processing the data. Code can be written against the base class abstraction, reducing coupling to the specific, concrete implementations. This is a foundational element for integrating the data model with a Java-based system. |
| **`classModelSplit`** | The **`classModelSplit`** modifier is a *documentation-focused modifier* that controls the rendering behavior of the automated documentation generator for polymorphic types. It specifically affects how class diagrams and data models associated with a **`oneOf`** structure are visually represented. This setting allows the author to configure the level of detail and separation in the generated output. The primary purpose is to manage the complexity of diagrams for APIs that utilize polymorphism. It directly influences the final visual structure of the generated documentation.- If set to `true`, the documentation generator will render a separate *class diagram* for each object type option defined in the `types` list. This action splits the comprehensive model into multiple, independent diagrams. Each diagram will represent one of the possible polymorphic structures in isolation. This can improve the readability of the documentation when the individual object types are complex. The result is a set of focused diagrams instead of a single, large diagram that attempts to show all possible variations simultaneously.<br>- The default value for this modifier is `false`. If the modifier is not explicitly included in the definition, the system will operate as if it were set to `false`. This default behavior results in a single, consolidated diagram for the polymorphic type. To enable the split diagram functionality, the modifier must be present and its value set to `true`. This design choice favors a more compact documentation output by default.<br>- This modifier is used to manage the visual complexity of documentation for polymorphic APIs. When a **`oneOf`** structure contains numerous or intricate types, a single diagram can become large and difficult to interpret. By setting this modifier to `true`, the documentation author can prevent the generation of such overly complex diagrams. This improves the clarity and usability of the technical documentation. It provides a mechanism to control the granularity of the visual representation. |

### Workflow Model Metadata

The workflow model defines the state machines and human-driven workflows that are continuously evaluated for entities within the *GDF3 framework*. This model serves as the metadata structure that specifies the states, transitions, and actions for a given business process. The *GDF3 framework* utilizes this model to manage the lifecycle of entities by providing a declarative and configurable definition of a process. This approach separates the process logic from the core application code. The model contains the sequence of operations and the conditions required for an entity to change state.

A **state machine** is a computational model defined within the workflow model that represents the lifecycle of a specific entity type. Each state machine consists of a finite number of states, and an entity instance can only be in one state at any given time. Transitions between these states are triggered by specific system events or user actions. The workflow model defines the valid transitions, the guard conditions that must be met for a transition to occur, and the actions to be executed upon entering or exiting a state. This formalism provides an unambiguous method for managing the status and progression of entities through a defined process.

**Human-driven workflows** are processes within a state machine that require manual intervention or decision-making from a user. In contrast to fully automated processes, these workflows pause execution to await input, such as an approval, data entry, or a review. For example, an expense approval process requires a manager to review and act on a report before it can transition to a subsequent state. The system manages these interactions by assigning tasks to specific users or roles and tracking their completion as triggers for state transitions. This functionality integrates human judgment and operational control into the automated processes managed by the framework.

An **entity** is a data object or record that is the subject of a workflow. Within the *GDF3 framework*, an entity can represent a business object such as a customer account, a product order, or a support ticket. Each entity instance is associated with a specific workflow model and progresses through its corresponding state machine as actions are performed. The entity's current state is a persistent attribute managed by the workflow engine. The framework continuously evaluates the state and attributes of these entities against the rules defined in the workflow model to determine available actions and potential state transitions.

The ***GDF3 framework*** is the software system responsible for interpreting and executing the processes defined in the workflow model. Its primary function is to act as a workflow engine, managing the state of entities and orchestrating transitions based on system events or user actions. The framework loads the workflow model metadata at runtime, which allows it to dynamically configure its behavior without requiring code changes for process modifications. The continuous evaluation process involves the engine actively monitoring entities and events to apply workflow rules and determine if state transitions should occur. The framework provides the core infrastructure for state management, task assignment, and rule evaluation for all entities under its control.

#### Core Concepts

*   **Single State Principle**: The Single State Principle mandates that an entity managed by the workflow model must exist in one, and only one, defined *workflow states* at any point in time. An entity represents a specific data object or resource whose lifecycle is governed by the system's state machine. These workflow states are discrete, enumerated statuses that represent a specific stage in a business process. This constraint ensures deterministic behavior by preventing state ambiguity, which could otherwise lead to inconsistent processing or data corruption. By enforcing mutual exclusivity between states, the model guarantees that all operations and transitions are based on a single, verifiable status, simplifying state validation and transactional logic.

*   **State Persistence**: State Persistence dictates that the current workflow state of an entity is stored as an attribute within the primary *entity data model*. This approach co-locates the state information with the entity's other data, typically as a dedicated field in the corresponding database table or document. Storing the state directly with the entity ensures that state transitions can be performed atomically with other data modifications as part of a single database transaction. This tight coupling guarantees data consistency and durability, as the state is subject to the same transactional integrity constraints as the rest of the entity's data. Consequently, this design avoids the complexities and potential for synchronization issues that can arise from maintaining state in a separate system.

*   **Parallel Workflows**: The system supports Parallel Workflows, allowing a single entity to be subject to multiple, independent state machines concurrently. An entity can have a primary *main workflow* governing its core lifecycle, alongside one or more *side or sub-workflows* that manage orthogonal aspects or processes related to that entity. Each workflow maintains its own state, which is persisted independently, allowing state transitions in one workflow to occur without affecting the state of others. This architecture is designed to model multifaceted business processes where an entity has several non-conflicting, concurrent lifecycles, such as an order entity having separate workflows for payment authorization and fulfillment. This capability enables the decomposition of complex state machines into smaller, more manageable, and decoupled workflows that operate on the same data entity. In case the synchronization among parallel workflows is required it can be implemented as business rules on the workflow actions. Parallel workflows enable the implementation of similarily complex business processes as other process oriented libraries like BPMN while keeping the simplicity and transparency of process serialization to data model.

#### State Transitions

An entity's workflow state can be changed only by the execution of one of the configured ***actions*** permitted for the current *source state*. An ***action*** is a predefined operation that can be invoked when an entity is in a specific state. The set of available actions for a given state is explicitly defined in the workflow configuration. These actions represent the complete set of valid state transition triggers from that state. The system will reject any attempt to change state that does not correspond to the execution of a valid, configured action. The execution of an action is the sole mechanism by which a state transition is initiated.

The *source state* refers to the entity's current state in the workflow prior to an action's execution. This state functions as a precondition, determining the specific set of actions that are available for invocation. The system evaluates the entity's source state to enforce the defined workflow sequence and prevent unauthorized or out-of-order operations. An action can only be applied if the entity currently occupies the source state associated with that action in the configuration. This constraint ensures the integrity and predictability of the workflow progression.

Each executed action can have a specified *target workflow state* in its configuration. The *target workflow state* is the destination state that the entity will occupy following the successful completion of an action. This is an optional configuration parameter on the action definition. If a target state is defined, the entity's state is atomically updated to this new value upon the action's successful execution. This state change is the final step of the operation.

If a *target workflow state* is not specified in the configuration for the executed action, the entity's workflow state remains unchanged. The action completes its defined logic, but no state transition occurs. This allows for actions that perform operations, such as modifying entity data or triggering external processes, without altering the entity's current position within the state machine. After the action's execution, the entity persists in its original *source state*.

#### Workflow Lifecycle

The workflow lifecycle is initiated through the invocation of an action designated as `start`. This `start` action serves as the exclusive entry point for the instantiation of any new workflow. A mandatory parameter for this action is a target state, which establishes the initial status of the workflow upon its creation. The definition for this initial target state must be explicitly declared at the root level of the workflow's configuration schema. This structural requirement ensures that every workflow instance begins from a consistent, system-defined state, and any initiation attempt lacking this configuration will be rejected.

```plantuml
@startuml Metadata Workflow Model
title Workflow Metadata Class Model

' Common Modifiers - Applied to workflow components
class "Common Modifiers" as Common {
  + name: string
  + description: string
}

' Workflow Model - Root level state machine
class "Workflow Model" as WorkflowModel {
  + name: string
  + history: boolean
  + updateInfo: boolean
  + start: StartConfig
  + states: State[]
  + actions: Action[]
  + events: Event[]
}

' Workflow State
class "Workflow State" as WorkflowState {
  + name: string
  + description: string
  + requiredProperties: string[]
  + actions: Action[]
}

' Workflow Action
class "Workflow Action" as WorkflowAction {
  + name: string
  + description: string
  + state: string
  + componentId: string
  + internal: boolean
  + skipHistory: boolean
  + delete: boolean
  + actions: WorkflowAction[]
}

' GatewayExclusive - Exclusive decision gateway
class "GatewayExclusive" as GatewayExclusive {
  + type: gatewayExclusive
  + actions: WorkflowAction[]
}

' FollowUp - User input collection
class "FollowUp" as FollowUp {
  + type: followUp
  + actions: WorkflowAction[]
  + objectProperties: object
}

' Attachment Points - Entity Model
class "Attachment Points" as AttachmentPoints {

  == Workflow Model Attachments ==
  + predicates (workflow)
  + rules (workflow)
  
  == Function Types ==
  + Rules
  + Predicates
  
  == Function Modifiers ==
  + name: string
  + description: string
  + priority: int
  + implementedInClass: string
}

' Relationships
Common <|-- WorkflowModel : applies to
Common <|-- WorkflowState : applies to
Common <|-- WorkflowAction : applies to

WorkflowModel *-- "states" WorkflowState

WorkflowState *-- "actions" WorkflowAction

WorkflowAction --> GatewayExclusive : uses
WorkflowAction --> FollowUp : uses

GatewayExclusive *-- "actions" WorkflowAction
FollowUp *-- "actions" WorkflowAction

AttachmentPoints *-- Common : contains

@enduml

```

#### Common Modifiers (Workflow, State, Action)

These modifiers are applicable to all levels of the workflow hierarchy, including workflows, states, and actions.

| Modifier | Description |
| :--- | :--- |
| **`name`** | This modifier provides the human-readable business identifier assigned to the specific workflow, state, or action. It functions as the official business label for the item, intended for display and reference by various stakeholders. This identifier is designed to be stable and directly correspond to established business terminology.<br><br>It is utilized by client-side applications for labeling UI elements, such as buttons, and for formulating user-facing notifications about state transitions. This allows the UI to display contextually appropriate text without maintaining a separate mapping of workflow items to display strings. The client can directly consume this metadata to render the correct labels.<br><br>It provides a standardized reference to the business context of a workflow component for both technical and non-technical teams. This common vocabulary helps align system behavior with business processes during discussions and in documentation. Using a shared, defined name reduces ambiguity when coordinating between engineering, product, and business analysis groups.<br><br>Embedding the business name within the workflow metadata enables frontend applications to dynamically generate UI components, such as action menus. This approach decouples the UI from the workflow logic, as labels do not need to be hardcoded in the client application. This can reduce development time and maintenance overhead for the user interface. |
| **`description`** | The description modifier provides a detailed, long-form explanation of the workflow item. It specifies the component's intended purpose, operational scope, and relevant business context. This field is designed to contain more comprehensive information than the `name` modifier allows.<br><br>It functions as embedded documentation that can be programmatically extracted and displayed in various contexts. Potential use cases include UI tooltips, contextual help systems, and automated generation of workflow diagrams or reports. This ensures that the documentation remains synchronized with the workflow definition itself.<br><br>It clarifies the intended business usage and nuances of a state transition or action. This is particularly useful for complex workflows where the `name` modifier alone may be insufficient to convey the full operational meaning. The description can detail preconditions, postconditions, or side effects associated with the item.<br><br>This modifier is useful for onboarding team members, such as business analysts or developers, who are new to the system. It provides immediate business context directly within the state machine definition. This reduces the time required to understand the purpose and function of specific workflow components.<br><br>It serves to align the technical implementation of a state with its corresponding business requirement. By documenting the business rationale alongside the technical definition, it reduces ambiguity and facilitates communication between technical and business teams. This ensures the implemented logic accurately reflects the intended business process. |

#### Workflow (Root Level) Modifiers

These structural modifiers configure the root-level definition of the state machine:

| Modifier | Description |
| :--- | :--- |
| **`states`** | This modifier contains the named collection of all workflow state definitions for the state machine.It maps to the discrete states an entity can occupy and defines the available actions for each state.<br><br>This modifier represents the structural definition of the *state machine* and is a frequently referenced component of the workflow schema.<br><br>It functions as a *data dictionary* for the lifecycle it governs.<br><br>Engineers and analysts use this modifier to define the flow of the business domain model. |
| **`start`** | This configuration object defines the mandatory *entry point* where the workflow is initiated.It specifies the initial action that must be executed to transition a new entity into the state machine.<br><br>If this start action is not available, for instance due to business rule predicates or insufficient user permissions, the workflow initiation is prevented.<br><br>This modifier acts as a control mechanism, preventing unauthorized or invalid initializations of the lifecycle.<br><br>It ensures that an entity only enters the workflow through a valid, defined process. |
| **`history`** | This *auditing flag* determines whether the workflow engine persists a history of all state transitions executed within the workflow.If set to **`true`**, the engine logs the user, the action, the timestamp, and the resulting state, creating an *audit trail*.<br><br>If set to **`false`**, the engine updates the entity's state without retaining historical context of the transition.<br><br>This historical data can be used for business analytics, compliance auditing, and user activity tracing.<br><br>The default value for this flag is **`false`**. |
| **`updateInfo`** | This *UI integration flag* determines whether the workflow engine provides extended structural information to the client about available actions from the current state.If set to **`true`**, the network payload describes which entity properties can be submitted by the user and which of those are mandatory.<br><br>This determination is based on the context of the authenticated user, current entity data, and the current workflow state.<br><br>If the value is **`false`**, only the action ID and display name are provided to the client.<br><br>This functionality allows the frontend to dynamically render context-specific input forms. The default value is **`false`**. |
| **`events`** | This configuration object contains the named collection of workflow actions that are executed by an automated *workflow event scheduler*.These actions are distinct from user-initiated actions and are triggered by time-based criteria.<br><br>These scheduled workflow events are scheduled for a specific time in the future by application logic, without direct human intervention.<br><br>They are utilized for handling cases where a user is inactive for a defined time period, such as auto-canceling an order after 30 days.<br><br>This enables the system to execute autonomous, time-sensitive business transitions based on metadata definitions. |
| **`actions`** | This object modifier contains the named collection of all workflow *global action definitions* available for the entity.*Global actions* are available from any workflow state without requiring a local definition within each state.<br><br>This means a user can invoke a global action regardless of the entity's current position in the lifecycle.<br><br>They supplement the local actions defined at the individual workflow state level.<br><br>This approach reduces configuration duplication for common actions, such as 'Add Comment' or 'Cancel Process', that need to be accessible from all states. |

#### Workflow State Modifiers

These structural modifiers are used to configure the specific behaviors and constraints that apply to an entity when it occupies a particular state within a workflow.

| Modifier | Description |
| :--- | :--- |
| **`requiredProperties`** | This *validation modifier* specifies a list of **string type properties** that must contain a non-null value for an entity to enter this state.The framework's **validation engine** evaluates this requirement whenever a workflow action attempts to transition an entity into this state. If any of the specified properties are missing or null, the validation fails, and the state transition operation is aborted. The associated transaction is rolled back, ensuring the entity remains in its original state.<br><br>This modifier functions as a **data completeness safeguard** at defined points within the *entity lifecycle*, preventing incomplete data from propagating to subsequent stages where it could cause processing errors. |
| **`actions`** | This modifier contains the collection of **workflow state action definitions** that are permitted to execute from the current *source state*.It explicitly defines which state transitions are valid, establishing the paths an entity can take to move from this state to another. This collection constitutes the functional definition of the state's **outbound connections** within the context of the overall *state machine*.<br><br>Consequently, it serves as the primary mechanism for controlling an entity's progression through its lifecycle at this particular stage. Software engineers utilize this modifier to implement the prescribed flow of the *business domain model*. |

#### Workflow Action Modifiers

These execution modifiers control the transactional behaviors that occur when a workflow transitions from one state to another.

| Modifier | Type | Description |
| :--- | :--- | :--- |
| **`state`** | `String` | This string value modifier contains the *target workflow state name*.<br><br>The entity's current state is set to this value upon the successful completion of the action.<br><br>This modifier functions as the *primary directional pointer* for advancing the state machine.<br><br>If this modifier is omitted, the system treats the action as a functional operation that does not change the entity's state.<br><br>In the context of the workflow definition, this modifier represents the *graph link*, or directed edge, between two state nodes. |
| **`componentId`** | `String` | This string value modifier contains an *action component identifier*.<br><br>This identifier is mapped to internal business logic that is executed when the action is applied.<br><br>It extends a standard workflow action with customized, framework-level functionality.<br><br>The supported internal framework values include **`gatewayExclusive`** and **`followUp`**, which invoke specific *framework interception logic*.<br><br>This mechanism allows for the invocation of framework sub-routines as part of a metadata-defined state transition. |
| **`internal`** | `Boolean` | This boolean *security flag* is used to control the visibility of an action in the list of available actions returned by the client REST API.<br><br>If set to **`true`**, the action is not exposed to the client UI; however, it can still be executed by a client with the required permissions and knowledge of the direct endpoint.<br><br>If set to **`false`**, the action's metadata is provided to the client, typically for rendering UI elements such as buttons.<br><br>This flag is typically used for *systemic transitions* that are not intended for direct user interaction.<br><br>The default value for this flag is **`false`**. |
| **`skipHistory`** | `Boolean` | This boolean *auditing flag* determines whether the execution of an action is recorded in the *workflow history table*.<br><br>If set to **`true`**, the workflow engine does not create a history record for the action's execution.<br><br>This is intended to prevent high-volume or routine technical actions from populating the *audit trail* with extraneous entries.<br><br>This modifier is useful for *technical save operations* or other automated processes that do not represent a business-level lifecycle transition.<br><br>The default value is **`false`**. |
| **`delete`** | `Boolean` | This boolean flag specifies whether the successful execution of the action results in the *irreversible deletion* of the entity associated with the workflow.<br><br>If set to **`true`**, the framework issues a *database delete command* for the entity at the end of the transaction, after all other action logic has completed successfully.<br><br>If set to **`false`**, the entity transitions to the next state and remains persistent in the database.<br><br>This modifier is used to implement lifecycle paths such as *'Archive'* or *'Reject and Destroy'*, where the entity is removed upon reaching a terminal state.<br><br>The default value is **`false`** to prevent unintended data loss. |

#### Action Components

Action Components are structural extensions of a standard workflow action. They are designed to incorporate additional, customized business logic that intercepts and modifies the standard execution flow. These components provide a declarative method for defining complex conditional or data-dependent behaviors within a workflow. The system injects this logic at runtime based on the workflow's metadata definition. This approach allows for the extension of core action functionality without altering the underlying service implementation.

| Component | Description |
| :--- | :--- |
| **`gatewayExclusive`** | The `gatewayExclusive` component contains a named collection of sub-actions, which can be nested to form hierarchical structures. It provides a mechanism for conditional execution, evaluating each sub-action in a predefined sequence. The component executes only the first sub-action in the collection whose associated predicates and user permission requirements are met. If a sub-action's conditions are satisfied, its execution proceeds, and all subsequent sub-actions within the gateway are bypassed. This ensures that only one path is taken from a set of mutually exclusive options.This component functions as a logical *XOR logic gate* within the declarative workflow metadata. It evaluates a set of possible actions and ensures that one, and only one, is executed. This behavior is analogous to how an XOR gate in a digital circuit produces a true output only when its inputs differ. The gateway's logic is defined entirely within the workflow's configuration, not in procedural code. This declarative approach models exclusive choice patterns directly within the system's metadata.<br><br>Instances of the **`gatewayExclusive`** component can be nested within one another to multiple levels. This capability allows for the construction of complex, multi-level *decision trees*. Each level of nesting introduces another set of conditional branches, enabling fine-grained control over the workflow execution path. The entire logical structure of the decision tree is defined declaratively in the workflow metadata. This method avoids the need to implement corresponding conditional logic using imperative code in backend services.<br><br>The component's configuration includes an `actions` object modifier, which is an array of the potential sub-actions to be evaluated. Each entry in this array represents a possible execution path, complete with its own conditions. The gateway processes this array sequentially, evaluating the predicates for each action. Execution is routed down the branch corresponding to the first action that satisfies all its defined constraints. This sequential evaluation ensures deterministic behavior for the conditional routing.<br><br>This component abstracts complex conditional branching logic out of the service layer and into the workflow metadata. By using this declarative approach, the need for extensive `if/else` or `switch` statements in the backend service code is significantly reduced. This separation of concerns simplifies the service implementation, making it more maintainable and less prone to errors. The workflow engine becomes responsible for orchestrating the logic, while the service focuses on executing the business operations. This pattern promotes a cleaner architecture by decoupling workflow control flow from service-level implementation. |
| **`followUp`** | The `followUp` component is a mechanism designed for scenarios where an action requires additional *user-provided values* to complete its execution. It manages interactions where an initial request lacks the necessary data for a state transition. This component is triggered when a server-side validation determines that mandatory information is missing from the client payload. The primary function is to orchestrate a data-gathering step with the user without terminating the workflow. It effectively pauses the current operation pending the submission of the required data.When a client payload lacks required data for an action, the server intercepts the request prior to execution. The server then returns an *HTTP error 409* (Conflict) response to the client. This response signifies that the request could not be completed due to a conflict with the current state, specifically the absence of required data. The body of the 409 response contains a metadata object that describes the validation failure. This metadata provides a structured definition of the specific fields and values the user must provide to proceed.<br><br>The client application is designed to parse the metadata object returned in the HTTP 409 response body. Based on this metadata, the client can dynamically generate and render a user interface element, such as a modal dialog. This UI prompts the user to input the specific data that was identified as missing. After the user provides the necessary information, the client application constructs a new API request containing the original payload augmented with the additional values. This subsequent request is then sent to the server to re-attempt the action.<br><br>The `followUp` component's configuration utilizes an `actions` object modifier. This object serves as a schema, defining the potential data-gathering follow-up interactions. Each entry within this object corresponds to a specific validation failure and describes the data that is required. This structure acts as a set of response functions, mapping a validation condition to the metadata that must be returned to the client. The server uses this configuration to construct the precise metadata payload for the HTTP 409 response.<br><br>This component provides the foundation for creating *multi-step wizard interactions* within the application. The entire flow of these interactions is orchestrated through the exchange of metadata between the client and server. This approach allows for the definition of complex, stateful user workflows without hard-coding the interaction logic on the client. The client remains generic, rendering UI based on server-provided specifications, which makes the user interaction flows highly configurable. Consequently, changes to the wizard's steps or data requirements can be made at the metadata level without requiring client-side code deployments. |

### Business functions

*Business functions* are a mechanism for extending the **entity model** and the **workflow model** with imperative, custom business code. An execution function is a self-contained, executable block of code, typically written in Java or Groovy, that encapsulates a specific piece of business logic. These functions are designed to be invoked by the framework at designated points within the application's lifecycle. This allows developers to inject procedural logic into the system to handle complex operations without modifying the core framework source code. The primary function of an execution function is to augment or override the standard behavior defined in the declarative models.

Business functions can be dynamically attached to various components within the **entity model** and the **workflow model**. The attachment is configured declaratively and is dependent on the specific type of the function and the hook points exposed by the framework's runtime execution logic. For instance, a validation-oriented function may be attached to an attribute of an entity, whereas a post-processing function might be attached to a state transition within a workflow. The framework is responsible for resolving these attachments at runtime to ensure the correct code is executed in the appropriate context. This capability allows for modular and context-specific extension of the application's functionality.

The ***GDF3 framework runtime*** is the execution environment responsible for managing and invoking these functions. The runtime processes incoming client HTTP requests and orchestrates the subsequent operations according to the defined models and business logic. During this process, it identifies the appropriate lifecycle events and executes any corresponding functions that have been attached. The runtime provides a controlled execution context, managing transaction scope, security enforcement, and exception handling for the functions's execution. This ensures that custom logic operates within predictable and secure operational boundaries.

Business functions act as the integration layer between *declarative rules* and *imperative Groovy business logic*. The *declarative rules* define the application's architecture, data structures, and process flows in a non-procedural format, describing the system's intended state and composition. In contrast, the *imperative Groovy business logic* encapsulated within functions provides the explicit, step-by-step instructions required to implement complex business rules or operations. This architectural separation allows the system's structure to be managed via the models while enabling developers to implement detailed functionality in dedicated, procedural code units.

#### Function Modifiers

These execution modifiers govern the identification and execution order of the associated custom logic.

| Modifier | Description |
| :--- | :--- |
| **`name`** | This *string value* modifier contains the name of the **Lambda function**. This name serves as the **execution identifier** for the lambda function within the system.It links the **JSON metadata event hook** to the corresponding **Groovy lambda function** located in the application's compiled **classpath**.<br><br>This modifier functions as the primary **integration point** for associating custom code with the metadata model. The framework uses this name to locate and execute the specified business logic; a mismatch will result in a failure to locate the code. |
| **`description`** | The description modifier provides a long-form business explanation of the function's logic and its intended behavioral purpose.It functions as ***embedded documentation***, explaining the rationale for the custom code and the data it is designed to **mutate** or **validate**.<br><br>This field clarifies the intended business usage in greater detail than is possible with a function name alone. This modifier is intended to provide context for developers who are reading the metadata. By providing this detail directly in the metadata, it can reduce the need for developers to examine the Groovy source files to understand the function's purpose. |
| **`priority`** | This *numeric value* modifier allows developers to configure the **execution sequence** of multiple functions attached to the same event hook.It provides **execution consistency** when functions are dependent on **data mutations** performed by other functions associated with the same hook.<br><br>The execution logic processes functions in ascending order of their priority value. The function with the **smallest numerical priority value** is executed first, which mitigates potential **race conditions** between business rules.<br><br>If not specified, the default priority value is `100`. |
| **`implementedInClass`** | This *string value* modifier contains the **fully qualified Java class name**, including its complete **package path**, where the function's source code implementation is located.The executable custom code, which takes the form of a **lambda function**, is located within this compiled class file. The specific lambda is identified by the `name` modifier's value and is defined within the class's **builder pattern**.<br><br>This value directs the framework's **classloader** to the specific location to find and invoke the code at runtime. By providing a direct path, this modifier avoids the performance overhead associated with **global classpath scanning** during event execution. |

#### Function Types & Behaviors

The specified function type defines the operational contract for how the associated code is permitted to interact with the data.

##### `Rules`

`Rules` are execution functions designed to perform mutations on entity data. They can also load and modify other related entities within the same transaction. This function type is the designated component for implementing state-changing business logic.

- These functions have a void return type and do not return a value to the calling framework. Their purpose is direct modification of the domain model objects currently loaded in memory. The outcome of a `Rule` is observed through the altered state of the entities it has processed.
- Properties that are marked as `calculated` in the entity's metadata model must be computed within a `Rule` function. This convention centralizes the logic for derived values, ensuring they are updated consistently as part of a state-changing operation. The framework relies on this pattern to maintain data integrity for calculated fields.
- `Rules` are authorized to throw domain-specific business exceptions to indicate a failure in the execution of business logic. Throwing an exception from within a `Rule` will halt the current operation and initiate a rollback of the transaction. This mechanism ensures that the system state remains consistent if a business constraint is violated during mutation.
- This function type serves as the primary mechanism for implementing imperative data mutation logic within the domain model. All direct state changes to entities should be encapsulated within `Rules` to adhere to the architectural pattern. This separation of concerns distinguishes state-changing logic from read-only operations.

##### `Validations`

`Validations` are read-only execution functions designed to inspect the current state of an entity and its related data. Their purpose is to enforce data integrity rules and business constraints without modifying any data. This ensures that state inspection is a safe, non-mutating operation.

- Similar to `Rules`, `Validations` have a void return type and do not return a value to the framework. A successful validation completes its execution without throwing an exception, implicitly signaling that the data is valid. The absence of a return value reinforces their role as procedural checks rather than data transformers.
- `Validations` are strictly prohibited from mutating the entity data they are inspecting. However, they are permitted to load other external or related entities to perform complex, cross-entity relational validations. This capability allows for the implementation of business rules that depend on the state of multiple entities within the domain.
- If a validation check fails, the function must throw a domain-specific business exception. This action signals a validation failure, which halts the current operation and triggers a transaction rollback. The exception object typically contains detailed information about the validation error for consumption by the client or calling service.
- The primary function of `Validations` is to ensure data integrity and adherence to business constraints before the data is persisted to the database. By executing these checks within the transaction scope, the system prevents invalid data from being committed. This serves as a critical layer of defense for the persistence tier.

##### `Predicates`

`Predicates` are specialized, read-only execution functions that are designed to evaluate a condition and return a Boolean value (`true` or `false`). The framework uses this return value to make decisions, such as determining permissions or controlling workflow progression. Unlike `Rules` or `Validations`, their primary output is this explicit Boolean result.

- `Predicates` must adhere to a strict read-only contract. They are prohibited from modifying entity data or causing any other state-changing side-effects, including database writes. This ensures that their execution is idempotent and safe to call in contexts where state changes are not permitted.
- To evaluate a condition, a `Predicate` can load other external or related entities from the database. This capability is necessary for implementing logic that depends on external state, such as evaluating complex permission matrices or workflow gating conditions. The data loading operation itself must not cause mutations.
- Unlike `Rules` and `Validations`, `Predicates` must not throw business exceptions to indicate a negative outcome. A failed condition or denied permission should be communicated by returning the Boolean value `false`. This design allows the calling framework to handle conditional logic through standard control flow without requiring exception-handling overhead.
- This function type is a fundamental component for implementing dynamic, data-driven security and conditional logic. They provide a structured way to encapsulate the logic for authorization checks, feature flags, and other conditional behaviors. This approach separates decision-making logic from core business operations.

#### Function Attachment Points (Types)

The specified attachment point determines the execution timing of the core function within the framework. An **attachment point** is a predefined hook within the framework's execution lifecycle where custom logic can be inserted. These points correspond to specific system events or stages in a transaction's processing sequence, such as `pre-validation` or `post-commit`. By selecting a specific attachment point, developers can control precisely when their code is invoked relative to the core system operations. This mechanism provides a structured and predictable method for extending system functionality without modifying the core codebase.

A **function** in this context refers to a self-contained, executable block of code that encapsulates a specific unit of work. This function has access to variables from its enclosing lexical scope, allowing it to maintain state across invocations if necessary. The framework is responsible for invoking the function when the conditions of its associated attachment point are met. This design pattern decouples the custom business logic from the underlying framework's orchestration logic. Consequently, it promotes modularity and simplifies the maintenance of custom extensions.

---

#### **Entity Model Attachments**

##### `init.rules`

Executed when a new entity is created in memory.

- Initializes default values for entity properties. This process prevents null data states upon object instantiation by assigning initial values.
- The execution is triggered when the client requests a new entity payload.
- A common application is to inject current timestamps or assign the identifier of the authenticated user.
- This attachment point is used to configure default values for the API response.

##### `input.validations`

Executed to validate incoming client data when an entity is created or updated.

- Executes early in the request lifecycle, prior to the framework's data binding process.
- This validation is used for identifying malformed inputs or string lengths that violate business logic before further processing occurs.
- It serves to protect the backend system from processing invalid network payloads.
- This attachment point functions as the initial stage of data validation and sanitization.
- The validation rules defined here are applied to the raw input before it is mapped to the entity model.

##### `input.rules`

Executed to calculate or mutate incoming client data when an entity is created or updated.

- Executes after initial data parsing but before the entity is persisted to the database.
- Common use cases include sanitizing input strings, normalizing data formats, or calculating derived fields based on user-provided data.
- This allows the system to modify the data payload before it is processed by the Object-Relational Mapping (ORM) layer.
- It is used to enforce specific data formatting standards on textual input.
- The mutations performed at this stage ensure data consistency before business logic is applied.

##### `delete.rules`

If attached to the root level of an entity, it is executed upon entity deletion. If attached to a nested sub-level, it executes when that sub-level is deleted.

- Functions as a pre-delete hook in the entity lifecycle.
- It is used to perform cleanup operations in external systems, delete linked binary files from a Document Management System (DMS), or log archival events.
- This provides a mechanism to handle cleanup operations that are external to the primary database transaction.
- It is employed to maintain data consistency across distributed services when a record is deleted.
- The execution of these rules allows for the orderly teardown of dependent resources associated with the entity being removed.

##### `save.validations`

Executed to validate the fully assembled entity data immediately before it is committed to the database.

- Executes late in the persistence lifecycle, serving as the final validation check.
- It is utilized for complex, cross-entity relational checks that require the complete entity payload to be fully populated and in a stable state.
- If this validation fails, the entire database transaction is rolled back to maintain data integrity.
- This mechanism is used to enforce business rules and relational integrity constraints that cannot be implemented at the database schema level.
- These validations operate on the final, computed state of the entity just prior to the `INSERT` or `UPDATE` operation.

##### `save.rules`

Executed to calculate or mutate the final entity data immediately before it is committed to the database.

- Allows for final, late-stage mutations to the persistence payload immediately prior to the formulation of SQL `INSERT` or `UPDATE` statements.
- Common applications include injecting audit trail data, updating 'last modified' timestamps, or performing final encryption on specific fields.
- This ensures the data payload conforms to the requirements of the ORM layer before persistence.
- This represents the last point in the lifecycle to programmatically mutate the entity's state before it is written to the database.
- These rules operate on the fully assembled entity, including any values derived from preceding rule sets.

##### `predicates` (entity)

Evaluated when used in dynamic permission configurations where access is allowed or denied based on the entity's data state.

- Executed by the security framework during authorization checks.
- These predicates determine if a user has read or write permissions for specific fields based on data attributes, such as ownership flags or other business logic.
- They provide a fine-grained access control mechanism for the entity model.
- This feature is used to implement row-level and column-level dynamic security models through metadata configuration.
- The evaluation result is a boolean value that directly controls access to the associated data element for the current user session.

#### **Workflow Model Attachments**

##### `predicates` (workflow)

When defined at the workflow action level, the action is permitted to execute if and only if all attached predicates evaluate to `true`. If any predicate returns `false`, the action is considered unavailable and its execution is prevented.

- Functions as a gating condition that must be satisfied before a state transition can occur.
- These predicates are evaluated when a client application queries the API to determine the set of available actions for a given workflow state.
- A predicate that evaluates to `false` typically results in the corresponding user interface element for that action being hidden or disabled.
- This mechanism is used to implement conditional logic that controls workflow progression based on the state of associated data entities, such as preventing an approval action if a transaction amount exceeds a specified threshold.

##### `rules` (workflow)

Rules are defined at the workflow action level. They are executed as part of the transaction when the associated action is successfully invoked and applied.

- Execution occurs within the same transaction as the state transition.
- Commonly used to trigger side-effects that are coupled to the state transition, such as sending notifications or invoking operations in external systems.
- This pattern couples imperative business logic to a declarative state change, allowing procedural code to be executed in response to a specific transition.
- Developers utilize rules to automate business processes that involve multiple system integrations, ensuring these processes are executed consistently as the workflow advances.

### Permissions, Controller, and Database Info

#### Permission Configuration


Permission configuration can be defined on both the ***entity model*** and the ***workflow model***.

If the permission configuration is defined on the ***entity model***, then all entity data is protected during standard *create* or *update* operations. This protection is applied globally across the system wherever the entity is accessed.

If the permission configuration is defined on the ***workflow model***, then entity data is protected only within the specific context of a *workflow root*, *state*, or *action*.

---

Permissions are categorized as type ***read*** and type ***write***.

***Read permissions*** are evaluated before entity data is serialized and sent to the client. Any entity data properties for which the user is denied read permission are omitted from the JSON result payload.

***Write permissions*** are evaluated when an entity is *created* or *updated*. If the client attempts to change any entity data properties for which write permission is denied, the system returns an *access denied HTTP exception*.

| Modifier | Description |
| :--- | :--- |
| `objectProperties` | This modifier is a list of *string* values that contain the structural paths to specific properties within a data model. These paths determine the precise location where the permission rule is applied. This modifier scopes the security rule to granular scalar fields or nested objects, rather than the entire object. This mechanism prevents the overly broad application of permissions, which would otherwise apply to the entire object by default. The use of this modifier is the primary mechanism for implementing metadata-driven **field-level security**. |
| `tokens` | This modifier is a list of *string* identifiers required for the permission to be granted. System access is granted if the active user's security context possesses at least one of the tokens specified in this list. Tokens can be ***static***, where ownership is derived from a user's assigned application roles (e.g., `'ADMIN_ROLE'`). Alternatively, tokens can be ***dynamic***, where ownership is determined at runtime by executing a predicate function of the same name that is attached to the entity or workflow model. This dual static and dynamic token system facilitates the implementation of **row-level** and **context-aware security authorization**. |
| `deny` | This modifier is a *boolean flag* that inverts the permission logic from an allow-list to a deny-list model. When this flag is set to `true`, the rule denies access rather than granting it. Consequently, if `deny` is `true`, a user possessing the required tokens will be explicitly blocked from accessing the targeted properties. This functionality is used to implement ***blacklist security rules***, which can supplement standard whitelist approaches for managing complex authorization scenarios. The default value for this flag is `false`, which results in the standard "allow" behavior. |
| `nodePermissions` | This modifier is a list of *string* values that specify permissions for elements within collections, such as arrays or nested sub-objects. This modifier grants granular control over operations on these collection items. The specified permissions can include the ability to *create*, *update*, or *delete* a discrete item within an array. For nested objects, it can similarly control the *create*, *update*, or *delete* operations on the sub-object's data payload. This feature extends field-level security principles to complex, nested data structures, ensuring that collections are managed with the same permission granularity as scalar properties. |

#### Controller Information

Controller information contains the *technical metadata* that defines the entity's API endpoint characteristics. This data is accessible through the **JSON REST API** interface. The properties within this object configure the behavior and accessibility of the generated controller.

| Property | Type | Description |
| :--- | :--- | :--- |
| **`baseUrl`** | `String` | This string property specifies the **base relative REST network URL path** for the entity's endpoint, which determines the location where it can be accessed by external clients.This value is used to configure the underlying **Spring HTTP router**, programmatically binding the specified network path to the generated REST controller for this entity. Consequently, this approach removes the requirement for developers to manually add Java `@RequestMapping` annotations within the application's source code. By defining the route in this metadata, it becomes the authoritative *single source of truth* for the API's routing contract. This centralization of route definition facilitates global API path refactoring, as modifications only need to be made to this metadata string value. |

#### Database Model Information

Database model information contains the technical reference to the primary physical relational database table.

| Modifier | Type | Description |
| :--- | :--- | :--- |
| **`collection`** | `string` | This string value modifier contains the physical database table name utilized by the **ORM**.It links the declarative **JSON** entity definition to its corresponding physical **SQL** table representation.<br><br>This modifier is a required component of the *metadata-driven object-relational mapping* configuration.<br><br>It allows database administrators to control physical table naming conventions from the metadata layer.<br><br>**Hierarchical Structures**: For entity models that represent a *hierarchical structure*, the primary database tables can have associated sub-tables. The naming convention for these sub-tables requires the name to start with the primary table name and append a suffix that corresponds to the sub-table's content. |

### GDF3 Simple Data Type Binding

This document specifies the property data type bindings for the ***GDF3 framework***. The following table details the mapping of GDF3 data types to their corresponding implementations across different database systems, programming languages, and data interchange formats. Each entry includes the framework's internal type, applicable modifiers, and the specific type representations used in Microsoft SQL Server, PostgreSQL, Oracle Database, Java, JSON Schema, and associated UI widgets.

<!-- TODO - lradosky suggests: Make the 'Description' column wider or place it outside, the table is unreadable like this-->

| Data Type | Framework | Modifiers | Database MS SQL | Database PostgreSQL | Database Oracle | Java | JSON Schema | UI Widgets | Description |
| :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :---: | :--- |
| **string small** | `string` | `max length` | `char` | `char` | `char` | `String` | `string` | `text` | Represents a fixed-length or short variable-length character string. This data type is optimized for storing brief textual data, such as codes, flags, or short identifiers, with a typical maximum length of *20 characters*. In relational databases, it maps to `char` types, which can offer performance benefits for fixed-length data due to predictable storage allocation. The `max length` modifier is used to define the specific character limit for the field. When serialized to JSON, it is represented as a standard string, and in a user interface, it is typically rendered as a single-line text input field. |
| **string medium** | `string` | `max length` | `varchar` | `varchar` | `varchar` | `String` | `string` | `text` | Represents a variable-length character string suitable for single-line text entries of moderate length. This type is commonly used for names, titles, or short descriptions, with a typical maximum length of *400 characters*. It maps to `varchar` in most SQL databases, which efficiently stores strings up to the specified limit without padding. The `max length` modifier is mandatory to define the storage ceiling for the string. In Java, this is represented by the standard `String` class, and in user interfaces, it corresponds to a standard text input field. |
| **string large** | `string` | `max length` | `varchar(max)` | `text` | `clob` | `String` | `string` | `multiline text` | Represents a variable-length character string for storing extensive textual data of indeterminate size. This type is suitable for content such as detailed descriptions, articles, or log entries, and can accommodate *very large* amounts of text. Database mappings include `varchar(max)` in MS SQL, `text` in PostgreSQL, and `clob` (Character Large Object) in Oracle, all of which are designed for large-scale text storage. The `max length` modifier can be used to impose an upper bound, though it is often omitted to allow for maximum capacity. In user interfaces, this data type is typically rendered as a multiline text area to facilitate editing of large content blocks. |
| **date** | `date` | | `date` | `date` | `date` | `LocalDate` | `string` (with format `date`) | `Date` | Represents a calendar date, consisting of *year, month, and day* components, without any time-of-day or timezone information. This data type is used for storing values where only the date is relevant, such as a birth date or an event date. It maps directly to the native `date` type in most SQL databases, ensuring proper date-based indexing and querying. In Java, it corresponds to the `java.time.LocalDate` class, which immutably represents a date. When serialized to JSON, it is represented as a string following the ISO 8601 `date` format (e.g., 'YYYY-MM-DD'). |
| **datetime** | `datetime` | | `datetime2` | `timestamp` | `timestamp` | `LocalDateTime` | `string` (with format `datetime`) | `DateTime` | Represents a specific point in time, combining both a date (year, month, day) and a time of day (hour, minute, second, fraction of a second), but *without timezone information*. This type is known as a "local" datetime because it is not anchored to a specific timezone and must be interpreted within a given context. It maps to high-precision timestamp types in databases, such as `datetime2` in MS SQL and `timestamp` in PostgreSQL. In Java, the corresponding type is `java.time.LocalDateTime`, which captures this timezone-agnostic behavior. For JSON serialization, it is represented as a string in the ISO 8601 `datetime` format. |
| **time** | `time` | | `time` | `time` | `date` | `LocalTime` | `string` (with format `time`) | `Time` | Represents a specific time of day, consisting of hour, minute, second, and fractional second components, *without any date or timezone information*. This data type is suitable for storing recurring times, such as business operating hours or daily alarm settings. It maps to the native `time` type in MS SQL and PostgreSQL for efficient time-based operations. In Java, it is represented by the `java.time.LocalTime` class. When serialized to JSON, it is formatted as a string conforming to the ISO 8601 `time` format (e.g., 'hh:mm:ss.sss'). |
| **duration** | `duration` | | `char` | `char` | `char` | `Duration` | `string` (with format `duration`) | `Duration` | Represents a span of time measured in seconds and nanoseconds, independent of any specific start or end point. This type is used to store a quantity of time, such as '2 hours and 30 minutes'. It is serialized and stored as a string conforming to the **ISO 8601 duration format** (e.g., 'PT2H30M'). Because native database support for duration types is inconsistent, it is typically mapped to a character-based column like `char`. In Java, this concept is directly represented by the `java.time.Duration` class, which provides methods for performing arithmetic on time spans. |
| **boolean** | `bool` | | `bit` | `boolean` | `number` | `Boolean` | `boolean` | `checkbox` | Represents a binary logical state, which can only be one of two values: **true** or **false**. This data type is fundamental for storing flags, status indicators, and the results of conditional logic. Database implementations vary, mapping to `bit` in MS SQL, `boolean` in PostgreSQL, and `number(1)` in Oracle. In Java, it is represented by the primitive `boolean` or the wrapper class `Boolean`. The JSON Schema standard includes a native `boolean` type, and in user interfaces, it is most commonly rendered as a checkbox. |
| **int 32 bit** | `int32` | | `int` | `int` | `number` | `Integer` | `number` | `Number` | Represents a **32-bit signed integer**, capable of storing whole numbers in the range of -2,147,483,648 to 2,147,483,647. This type is a standard choice for integer values that do not require the extended range of a 64-bit integer, offering a balance between capacity and storage efficiency. It maps directly to `int` types in most SQL databases and the `Integer` wrapper class (or `int` primitive) in Java. In JSON, it is represented as a generic `number` type. This data type is suitable for identifiers, counters, and numerical values within its defined range. |
| **int 64 bit** | `int64` | | `bigint` | `bigint` | `number` | `Long` | `number` | `Number` | Represents a **64-bit signed integer**, also known as a long integer. It supports a significantly larger range of whole numbers than a 32-bit integer, from -9,223,372,036,854,775,808 to 9,223,372,036,854,775,807. This data type is necessary for applications requiring very large integer values, such as high-resolution timestamps, large primary keys in distributed systems, or financial calculations involving large quantities. It maps to `bigint` in SQL databases and the `Long` wrapper class (or `long` primitive) in Java. In JSON, it is represented as a `number`, though care must be taken with JavaScript clients due to limitations in native number precision. |
| **decimal 128 bit** | `decimal` | `max size`, `precision` | `decimal` | `numeric` | `number` | `BigDecimal` | `number` | `Number` | Represents a high-precision, fixed-point decimal number with **128-bit precision**. This data type is designed for applications where exact decimal representation and arithmetic are critical, such as financial or scientific calculations, thereby avoiding the rounding errors inherent in floating-point types. The `max size` and `precision` modifiers define the total number of digits and the number of digits after the decimal point, respectively. It maps to `decimal` or `numeric` types in SQL databases and is represented by the `java.math.BigDecimal` class in Java. In JSON, it is represented as a `number`. |
| **currency** | `currency` | | `decimal` | `numeric` | `number` | `BigDecimal` | `number` | `Currency` | Represents a monetary value, which is a specialized form of a fixed-point decimal number with *specific fixed decimal point precision* appropriate for financial data. This type ensures that calculations involving money are performed without the rounding errors associated with binary floating-point arithmetic. It is typically implemented using the same underlying database types as `decimal`, such as `decimal` or `numeric`, but with precision and scale constraints suitable for currency. In Java, `java.math.BigDecimal` is the standard class for handling currency to maintain precision. The UI widget is often specialized to handle currency symbols and formatting conventions. |
| **float** | `float` | | `float` | `real/float4` | `float` | `Float` | `number` | `Number` | Represents a **single-precision** 32-bit IEEE 754 floating-point number. This data type is used for storing decimal numbers where a high degree of precision is not required and storage or performance is a consideration. It is suitable for scientific and graphical applications where slight inaccuracies are acceptable. It maps to `float` or `real` types in SQL databases and the `Float` wrapper class (or `float` primitive) in Java. As with all binary floating-point types, it is not suitable for exact-value calculations, such as those involving currency. |
| **double** | `double` | | `double` | `double precision` | `float` | `Double` | `number` | `Number` | Represents a **double-precision** 64-bit IEEE 754 floating-point number. This type offers a much larger range and greater precision than a single-precision float, making it the default choice for most applications involving floating-point arithmetic. It is commonly used in scientific, statistical, and engineering computations. It maps to `double` or `double precision` in SQL databases and the `Double` wrapper class (or `double` primitive) in Java. While more precise than `float`, it is still a binary floating-point representation and should not be used for financial or other calculations that require exact decimal precision. |
| **binary small** | `binary` | `max length` | `binary` | `bytea` | `raw` | `Binary` | `string` (base64 format) | `Image`, `Hex code` | Represents a small, fixed-length or variable-length sequence of bytes. This data type is intended for storing small binary objects, such as thumbnails, cryptographic hashes, or serialized configuration data, with a typical maximum size of *100 bytes*. It maps to `binary` or `bytea` in databases, which are optimized for storing raw byte streams. The `max length` modifier specifies the maximum number of bytes. When transmitted via JSON, binary data is typically Base64-encoded and represented as a string. |
| **binary large** | `binary` | `max length` | `varbinary` | `bytea` | `blob` | `Binary` | `string` (base64 format) | `Image`, `Hex code` | Represents a large, variable-length sequence of bytes, also known as a Binary Large Object (BLOB). This data type is designed to store substantial binary data such as a *large image, a document, or a media file* directly within the database. It maps to specialized database types like `varbinary(max)`, `bytea`, or `blob`, which are designed to handle large, unstructured data efficiently. The `max length` modifier can be used to set a size limit. For JSON serialization, the data is Base64-encoded into a string, although this is generally inefficient for very large objects. |
| **objectId** | `objectId` | | `uniqueidentifier` | `uuid` | `varchar2` | `ObjectId` | `string` (UUID format) | `text` | Represents a **globally unique identifier** (GUID) used to uniquely identify entities across different systems and databases without requiring a central generating authority. These identifiers are typically 128-bit values and are often generated by the system upon entity creation. They map to `uniqueidentifier` in MS SQL and `uuid` in PostgreSQL, which are native types optimized for storing and indexing UUIDs. In Java, it can be represented by a custom `ObjectId` class or the standard `java.util.UUID`. When serialized to JSON, it is represented as a canonical string format. |
| **string localized** | `string` | flag **localized=true** | `json` | `jsonb` | `clob` | `LocalizedString` | `object` | `localized text` | Represents a complex string type that stores translations for multiple locales or languages within a single field. This is achieved by setting the **localized=true** flag on a string property. The underlying implementation typically uses a JSON or JSONB column in the database to store a key-value map, where keys are locale identifiers (e.g., 'en-US') and values are the corresponding translated strings. In the application layer, this maps to a dedicated `LocalizedString` class that encapsulates the logic for retrieving the appropriate translation. The corresponding UI widget provides an interface for viewing and editing multiple translations. |

---

### Software Solution Pattern: Dual-Lifecycle Project Task

The **Dual-Lifecycle Project Task** is a software architecture pattern for managing asynchronous operations. This pattern is designed to handle tasks that are composed of two distinct lifecycles: a short-duration *request lifecycle* and a long-duration *execution lifecycle*. The primary function of this pattern is to decouple the initial task submission from its subsequent execution. This allows a client to submit a request and receive an immediate acknowledgment with a task identifier, while the corresponding computational work is processed in the background. This separation of concerns enhances system resilience and scalability by isolating the client-facing services from the background processing infrastructure.

<!-- TODO - lradosky suggests: This calls for a diagram, maybe several-->

#### Core Components

The pattern is composed of the following logical components:

| Component | Description |
| :--- | :--- |
| **Task Submitter** | The client-facing entry point responsible for request validation and initial persistence. |
| **Task Queue** | A message queue that acts as a durable buffer between the submitter and the executor. |
| **Task Executor** | A pool of workers that retrieves tasks from the queue and performs the long-running work. |
| **Durable State Store & Status API** | A database for persisting task state and an API for clients to query task status. |

#### Component Details

##### Task Submitter

The **Task Submitter** is the service endpoint responsible for initiating a new task. Its first function is to validate the incoming request payload against a predefined schema to ensure data integrity and proper formatting. If the validation fails, the component rejects the request and returns an error response to the client, preventing malformed data from entering the system. Upon successful validation, the Task Submitter generates a unique task identifier, which will be used for future status tracking. It then persists the initial state of the task, including its identifier and payload, to a durable data store. This initial persistence step ensures that the request is captured and will not be lost, even if a subsequent system failure occurs before processing begins.

##### Task Queue

The **Task Queue** is an intermediary component, typically implemented using message-oriented middleware, that functions as a temporal buffer. Its primary purpose is to decouple the request lifecycle from the execution lifecycle, allowing the **Task Submitter** and **Task Executor** to operate independently and at different rates. The queue ingests task messages from the submitter and holds them until an executor is available for processing. This behavior facilitates load leveling by absorbing high-volume bursts of incoming requests and distributing them to the execution workers at a sustainable rate. The queue is configured for durability, meaning messages are persisted to disk, which ensures that enqueued tasks will survive service restarts or component failures.

##### Task Executor

The **Task Executor** is a background service or a collection of worker processes responsible for performing the core logic of the task. The workers in the executor pool poll the **Task Queue** to retrieve tasks for processing. When a worker dequeues a task, the long-running execution lifecycle for that task commences. The executor is designed to be robust and capable of handling tasks with highly variable execution times, from seconds to hours. During execution, the worker periodically updates the task's state in the **Durable State Store** at predefined checkpoints. This provides visibility into the job's progress and allows the system to recover from the last known state. The executor also implements configurable retry logic, often with exponential backoff, to handle transient failures and increase the probability of successful task completion.

##### Durable State Store & Status API

The **Durable State Store & Status API** are the components that provide state persistence and external visibility. The **Durable State Store**, typically a relational or NoSQL database, acts as the single source of truth for the status and results of every task. It is written to by the **Task Submitter** upon task creation and updated by the **Task Executor** throughout the processing lifecycle. The **Status API** is a service interface, commonly a RESTful endpoint, that allows clients to query the state of a task using its unique identifier. Clients can poll this API to receive updates on their task's progress without needing to maintain a persistent connection to the system. This asynchronous, polling-based mechanism for status retrieval enhances system scalability and reliability.

#### Pattern Overview

The application's primary data entity is the `ProjectTask`. This object represents a discrete unit of work and contains a set of standard properties, such as *Title* and *Assignee*, which are fundamental attributes for task management. A core system requirement is the implementation of **two separate lifecycles evaluated concurrently** for each `ProjectTask` instance. This design mandates that the entity must simultaneously maintain a valid state within two independent state machines. The purpose of this architecture is to model and manage distinct, parallel business processes that operate on the same underlying data object.

These two distinct lifecycles are detailed below:

| Lifecycle | Description | Workflow States |
| :--- | :--- | :--- |
| **Standard Task Lifecycle** | Controls the engineering workflow. | `To Do` -> `In Progress` -> `Done` |
| **QA Lifecycle** | Controls the testing workflow. | `Pending QA` -> `In Testing` -> `Passed` / `Failed` |

A lifecycle, in this architectural context, represents a finite state machine that defines the permissible states an entity can occupy and the valid transitions between those states. The concurrent evaluation of these lifecycles means that a `ProjectTask` has one state from the Standard Task Lifecycle and one state from the QA Lifecycle at all times. A state transition within one lifecycle is an independent event and does not force a state transition in the other. This separation allows for the decoupling of engineering development from the quality assurance process, enabling them to progress independently.

The implementation of this dual-lifecycle model is achieved through the exclusive use of `GDF3 metadata`. `GDF3 metadata` is a declarative data structure used to define application behavior, including object models, workflows, and business rules, external to the application's compiled source code. By defining the states, transitions, and associated logic as metadata, the system can modify or extend the workflows without requiring code changes. This metadata-driven approach abstracts the process logic from the core implementation, which increases system flexibility and reduces the maintenance overhead associated with hard-coded business processes. The application runtime engine interprets this metadata to enforce lifecycle rules and state transitions for each `ProjectTask` object.

To manage the distinct lifecycle definitions, the system employs separate `namespaces` for each workflow. Within the `GDF3 metadata` framework, a namespace serves as a logical container that isolates a set of related definitions, thereby preventing naming conflicts between different configurations. In this implementation, the Standard Task Lifecycle and the QA Lifecycle are each defined within their own unique namespace. This ensures that state names, transition rules, and other configuration elements for the engineering workflow are segregated from those of the testing workflow. This organizational strategy is critical for maintaining clarity and preventing collisions in a system where multiple state machines are defined within a single metadata repository.

#### Implementation Rules Demonstrated

| Rule | Description |
| :--- | :--- |
| **Strict Isolation** | This architectural principle mandates a distinct separation of concerns between software components. The `controller` is responsible for handling incoming API requests, request validation, and orchestrating responses, serving as the primary interface to the application layer. The `collection` component manages data persistence and retrieval, abstracting all direct database interactions. The `entityModel` defines the data structure, schema, and validation rules for a single data entity. Finally, `workflowModels` encapsulate the business logic, state transition rules, and actions associated with an entity's lifecycle. This clear demarcation of responsibilities ensures that components are loosely coupled, facilitating independent development, testing, and maintenance. |
| **Referential Integrity** | The system maintains data consistency across related data collections through enforced referential integrity. The `assigneeId` field, located within the primary entity's data model, functions as a foreign key. This relationship is formally declared using a `ref` directive, which establishes a direct link to the external `UserRepository` collection. The `UserRepository` serves as the canonical source for all user records within the system. This constraint guarantees that any value stored in the `assigneeId` field must correspond to a valid, existing document in the `UserRepository`, thereby preventing orphaned records and ensuring data accuracy. |
| **State Requirements** | The system's workflow engine applies conditional validation logic during state transitions, known as state requirements. A specific example is the transition of an entity to the terminal *`Done`* state. Before this transition is permitted, a validation rule is executed to verify that the `assigneeId` property on the entity is populated with a non-null value. If the `assigneeId` is absent, the state transition is rejected, and an error is returned to the client. This enforcement mechanism ensures that all work items formally marked as complete have a documented assignee, satisfying business and audit requirements. |
| **Action Follow-Up** | This pattern enables an API to conditionally request additional information from a client in response to an initial action. When a user performs an action corresponding to a quality assurance failure, the workflow engine intercepts the API call. Instead of returning a simple success or failure status, the API responds with a payload containing a `followUp` schema definition. This schema programmatically describes the additional data fields required from the user, such as a text field for a `failureReason`. The client application can dynamically parse this schema to render the necessary input controls, which allows developers to manage complex, multi-step user interactions without implementing custom, single-purpose endpoints for each follow-up action. |

#### Example Metadata Configuration (Clean JSON Instance)



```json
{
  "controller": {
    "baseUrl": "/api/v1/tasks"
  },
  "collection": "ProjectTask",
  "entityModel": {
    "type": "object",
    "name": "Project Task",
    "description": "Represents a unit of work",
    "objectProperties": {
      "id": {
        "type": "objectId",
        "entityId": true,
        "generated": true,
        "name": "Task ID",
        "persistent": true
      },
      "title": {
        "type": "string",
        "maxLength": 200,
        "required": true,
        "name": "Title",
        "persistent": true
      },
      "failureReason": {
        "type": "string",
        "maxLength": 800,
        "required": false,
        "name": "Failure reason",
        "persistent": true
      },
      "assigneeId": {
        "type": "string",
        "name": "Assignee",
        "persistent": true,
        "ref": {
          "repository": "UserRepository",
          "entity": "User",
          "checkConstraint": true,
          "resolve": ["fullName"]
        }
      },
      "workflow" :{
        "type": "object",
        "name": "Project Task",
        "description": "Represents a unit of work",
        "objectProperties": {
          "state": {
            "type": "string",
            "name": "State",
            "calculated": true,
            "persistent": true
          },
          "workflowId": {
            "type": "string",
            "name": "Workflow Id",
            "calculated": true,
            "internal" : true,
            "persistent": true
          }
        }
      }
    },
  "workflowModels": {
    "standardLifecycle": {
      "name": "Standard Task Lifecycle",
      "history": true,
      "updateInfo": true,
      "start": {
        "state": "ToDo"
      },
      "states": {
        "ToDo": {
          "name": "To Do",
          "actions": {
            "startProgress": {
              "state": "InProgress",
              "name": "Start Progress"
            }
          }
        },
        "InProgress": {
          "name": "In Progress",
          "actions": {
            "completeTask": {
              "state": "Done",
              "name": "Complete Task"
            }
          }
        },
        "Done": {
          "name": "Done",
          "requiredProperties": ["assigneeId"],
          "actions": {}
        }
      }
    },
    "qaLifecycle": {
      "name": "Quality Assurance Lifecycle",
      "history": true,
      "updateInfo": true,
      "start": {
        "state": "PendingQA"
      },
      "states": {
        "PendingQA": {
          "name": "Pending QA",
          "actions": {
            "startTesting": {
              "state": "InTesting",
              "name": "Start Testing"
            }
          }
        },
        "InTesting": {
          "name": "In Testing",
          "actions": {
            "pass": {
              "state": "Passed",
              "name": "Pass QA"
            },
            "fail": {
              "state": "Failed",
              "name": "Fail QA",
              "componentId": "followUp",
              "actions": {
                "provideFailureReason": {
                  "description": "Trigger follow-up UI to collect failure reason before continuing.",
                  "objectProperties": {
                    "failureReason": {
                      "type": "string",
                      "maxLength": 800,
                      "required": true,
                      "name": "Failure reason",
                      "description": "Text description of the QA failure reason"
                    }
                  }
                }
              }
            }
          }
        },
        "Passed": {
          "name": "Passed",
          "actions": {}
        },
        "Failed": {
          "name": "Failed",
          "actions": {
            "retest": {
              "state": "InTesting",
              "name": "Retest"
            }
          }
        }
      }
    }
  }
}
```


