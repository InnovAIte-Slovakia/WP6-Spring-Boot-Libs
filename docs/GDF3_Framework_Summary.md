# GDF3 Framework: Features Summary

**Generated/modified by AI Kilo Code, used model google/claude-haiku-4-5**

## Overview

GDF3 is a comprehensive application framework designed for implementing generic workflow-oriented applications with built-in support for batch processing, asynchronous processing, and reporting. The framework emphasizes declarative configuration, separation of concerns, and instant transparency through metadata-driven development. 

GDF3 framework is implemented as a set of simple libraries where some of them are mandatory and represents the framework core and the rest is optional and those libraries are included into the application only where it is needed.

The following picture describes all GDF3 features

![Source code layers](media/gdf3-explain-diagram.svg)

## Core Business Implementation

### Entity and Workflow Models

GDF3 enables developers to describe business core specifications using custom Groovy builders for **entity and workflow models**. Entity models define data structures, hierarchies, and constraints—combining both declarative definitions and imperative lambda functions for complex business rules. Workflow models provide declarative workflow definitions with support for states, transitions, permissions, and rules.

A distinctive feature is the ability for a single business entity to support **multiple parallel workflows**, where each lifecycle can progress independently based on user actions or scheduled system events.

The core libraries are:

* interfaces - all core interfaces, model builders and small core implementation classes to minimize dependencies.
* core - core framework implementation
* core-utils - core utility classes
* rql-db - binding to DB driver in order to execute RQL queries. TODO: content should be analyzed and library name changed.
* rql-parser - RQL syntax parser to RQL model
* metaCompiler11 - runtime compiler of native java business classes 

### Key Framework Principles

1. **Declarative Configuration**: Developers specify *what* the application must accomplish through metadata (data models, constraints, state transitions), while the framework handles the underlying imperative implementation details.

2. **Strict Separation of Concerns**: Business logic definition is cleanly separated from technical implementation. The metadata layer encapsulates business rules while the framework manages technology-specific details (SQL dialects, HTTP routing, data serialization).

3. **Instant Transparency**: Metadata serves as living documentation that directly drives system execution, ensuring alignment between documented specifications and actual runtime behavior.

### Model-Driven Code Generation

Entity and workflow models concentrate metadata in a single source, which is used by runtime generators to create multiple application layers:

- **REST API**: JSON schema validations generated at runtime from models, integrated with Swagger/OpenAPI documentation
- **Database Models**: Object-relational mapping (ORM) with dynamic instantiation of in-memory data structures and constraint enforcement
- **Authorization**: Declarative security constraints applied across entity, sub-entity, property, workflow states, and actions
- **JSON Metadata**: Business specifications exportable to JSON for automated testing and documentation tools
- **Export/Import**: Multi-format data exchange with validation consistency
- **Java Entity Classes**: Support for both generic Map objects and native Java classes generated from entity models

## Technical Architecture

### Three-Tier Application Structure

GDF3 applications follow a standard three-tier architecture:

- **Database Layer**: Supports SQL engines (MS SQL, Oracle, PostgreSQL) and NoSQL (MongoDB), with optional NFS storage for binary files
- **Application Layer**: Java Spring Boot applications providing REST/JSON web services
- **UI/Client Layer**: Not part of GDF3 but integrated in typical deployments

### Database Layer Features

The framework supports flexible data storage strategies:

- **Mixed Storage Modes**: Complex JSON tree structures, native relational tables, or hybrid approaches combining both
- **Logical Database API**: Based on MongoDB driver API with support for basic query types; developers can write native SQL for optimal performance
- **JSON Support**: Relational databases' JSON support enables indexing and reasonable query performance for most scenarios
- **Transaction Support**: Available across all supported database engines
- **Audit Journal**: Optional historical tracking of all entity changes as JSON patches, enabling version reconstruction

The database library names and its classes should be renamed in many cases where mongo prefix should be replaced with more generic database to avoid LLM engine confusion.

The database driver level libraries. Each relational database driver implements mongo driver interface over JDBC for relational SQL database. For mongo database itself the framework uses the provided official mongo driver. The goal of this abstraction was to provide mongo document based approach to data on relational databases too.

* mongo-sql - common SQL relational database driver features
* mongo-sqlserver - specific implementation for MS SQL server
* mongo-oracle - specific implementation for Oracle database server
* mongo-postgresql - specific implementation for Postgres SQL server
* mongo-base - generic model specific bindings of events and history for all types of database.

### Application Layer Architecture

Built on Spring Framework, Spring Security, and Spring Boot, the application layer emphasizes DRY principles and developer productivity:

#### Bean Configuration

Groovy-based bean configuration with built-in DSL enables simple, concise declarations for repositories, services, workflows, and controllers. A single configuration snippet can automatically generate repository, service, and controller beans, eliminating boilerplate code for CRUD operations.

#### REST Interface Features

- Automatic JSON schema validation on all REST API inputs/outputs
- Runtime-generated JSON schemas from domain models
- **RQL (Resource Query Language)** support for flexible data querying with automatic translation to SQL or MongoDB dialects
- Standard HTTP paging using Range headers with Content-Range responses
- Reference expansion to inner data objects, reducing client-side WS calls
- **File Upload/Download** support for file upload/download and storage of binary files attached to business entities.
- Swagger UI auto-generation for all controller URLs
- Multi-operation methods combining create, update, workflow actions, and delete in single transactions
- Excel/CSV import-export functionality

The repository level libraries:

* mongo-repository - generic repository code for framework entities (SQL model is generated).
* sql-repository - generic repository code for external entities (SQL model is provided)

The service and controller level libraries:

* core-json - json specific serializers and deserializers.
* http-json - generic code for services and controllers with binding to JSON. Only JSON is supported out of box.
* xlsx-import - import from XLS or CSV format.
* http-json-mongo - Spring bean configuration evaluator
* http-json-dms - generic code for controllers with DMS support (including file upload/download)
* http-recaptcha - optional library for integration with ReCaptcha security

Specific RQL support libraries:

* rql - RQL model API and customization.
* gratex-rql-parser - extension for GDF3 rql parser
* gratex-rql-mongo -  extension for GDF3 that generates mongo driver queries from RQL model

## Security Architecture

### Authentication

Handled by Spring Security with extensible user repository models. Users are identified by both internal code (randomly generated, unpredictable) and login, with internal codes used exclusively in business data references for security.

Authentication related libraries:

* openid-security - integration and configuration for OAuth2 authentication provider using Spring security.
* memory-security - static memory user implementation for demo projects where real security is not important.
* http-json-user - optional implementation internal IAM features. Nowadays it is being replaced by OAuth2 almost everywhere.

Obsolete LDAP authentication library:

ldap-security, ldap-user-ms. ldap-user

### Authorization Framework

Authorization operates across multiple layers with progressive filtering:

1. **Controller Layer**: Fast, context-free authorization using token literals to reject unauthorized requests before business logic execution
2. **Repository Layer**: Security filters injected into queries, automatically filtering inaccessible entities (returns 404 or empty results)
3. **Entity/Model Layer**: Property-level permissions evaluated during create/update/read operations
4. **Workflow Layer**: Transition permissions evaluated on state changes; metadata includes available transitions for current user
5. **Business Code**: Optional explicit permission checks via PermissionService bean

### Security Model Components

- **Security Tokens**: Named symbols representing access to application features (e.g., `enum#read`, `task#approve`, `policy#product/cyber/approve`)
- **Security Activities**: Groups of tokens representing business activities/processes, typically defined by customers
- **Security Roles**: Groups of users performing the same operations, assigned activities at runtime
- **Token Predicates**: Lambda-based dynamic permissions enabling context-specific access (e.g., access to entity creator)

Authorization features are implemented in other libraries (core, repository, service, workflow) and are not concentrated in specific authorization library.

## Optional Features

### Workflow Engine

GDF3 implements a lightweight, custom workflow engine designed for human workflows:

- **DSL-Based Definition**: Workflows defined as code using DSL, no heavy BPMN XML required
- **Flexible Architecture**: Supports states, transitions, predicates, permissions, and rules; easily extensible with new action types
- **Embedded Storage**: Workflow instances serialized as JSON snippets within business entities, no separate storage engine needed
- **Parallel Workflows**: Multiple workflow instances can drive different aspects of a single entity
- **Event Scheduling**: Supports cron-expression-based future event planning
- **Dynamic UI Support**: Provides metadata about available transitions for current user in current state

Workflow libraries:

* core-workflow - internal workflow implementation based on workflow models.
* core-workflow-task - model for default workflow task implementation.
* bpm-workflow - integration to external BPM engine, tested with Camunda7. 

### Batch Processing

Framework supports multiple batch processing scenarios:

- **Event-Based Processing**: Unprocessed events executed by associated handlers
- **Query-Based Processing**: Complex calculations on entities selected by query
- **Data Import/Migration**: Long-running operations from legacy systems
- **Data Export/Reports**: Results stored in DMS or accessible collections
- **Data Replication**: CDC (Change Data Capture) pattern using entity modification timestamps
- **Data Cleanup**: System-level maintenance tasks

Batch processing uses **Pekko** (distributed computing library) for parallel page processing with Pekko master node synchronization ensuring exclusive processing and preventing stale updates.

Batch libraries:

* events - implementation of cron scheduler and back pressure streams for cluster.
* core-batch - implementation of above mentioned batches.
* holiday-calendar - optional integration to Google calendar that allows to calculate business working and free days.

### Document Management System (DMS)

- **Stream-Based API**: Handles large files without loading into RAM
- **Two-Step Upload**: Files uploaded to DMS first, then referenced in entity JSON via DMS IDs
- **Property-Level Security**: File access controlled by entity access and DMS reference property permissions
- **Default Implementation**: File-based storage with directory structure optimization (year/month/day)

The internal DMS implementation libraries:

* dms-fs - file system implementation. Usually NFS is mounted to application in kubernetes runtime.
* samba-dms - The samba file system implementation for compatibility purposes (Kerberos support is included).
* dms-info - Optional metadata extraction from DMS files for various formats. Integration with apache tika and more.

The integration of dms with full text search engines

* dms-index-elastic - elastic DB
* dms-index-lucene - Apache Lucene
* dms-index-openSearch - Open search

### Reporting and Printouts

- **Excel Reports**: Built on Apache POI with custom stream-xlsx library for efficient large report generation
- **Data Preparation**: Combination of MongoDB aggregation queries and per-row Groovy transformations
- **Printout Templates**: MS Word documents with binding fields supporting simple binding, repeater binding, conditional binding, sub-documents, and PDF joining

Report and printout libraries:

* core-report - data model, batch and API for async report processing.
* stream-xlsx - stream processor for XLSX templates
* docx-eval - Word template processor
* sql-xls - SQL query stream processor to XLS data sheet
* docx-debug - Local UI application for debugging complex Word templates.

### REST client integration

Framework can be configured for integration with other REST microservices.

REST integration libraries:

* http-client5 - wrapper and configuration over apache Http5 client

### Mail integration

Framework can be configured to send and process mail communication

Mail integration libraries:

* mail - sending mails via SMTP and reading mails via IMAP
* ms-mail - MS graph mail API implementation for sending and reading mails.

### Cluster and High Availability

All framework features support cluster deployment:

- **Pekko Cluster**: Distributed computing for batch processing and cluster synchronization
- **Enum Cache**: In-memory caching with LevelDB for overflow; supports full cache (small tables) and partial cache (large tables) modes
- **Automatic Cache Invalidation**: Per code table invalidation across cluster nodes on changes

Cluster support libraries:

* cache - Cache using memory and H2 local DB storage. 
* events - implementation of broadcast messages between cluster nodes.
* events-local - NoOp implementation of events when events should be excluded on specific node (pure UI servers).

Obsolete libraries:

core-redis - cache using redis, used for broadcast messages now implemented by Pekko 
core-hazelcast - hazelcast shared memory, used for broadcast messages now implemented by Pekko

### Open Telemetry

Integration to open telemetry 

Comprehensive logging with specific log adaptors with system properties:

- Log time (UTC), severity (INFO/WARN/ERROR/FATAL), application name, thread ID, log class, transaction ID, and user login
- Automatic logging of HTTP requests/responses, database queries, batch jobs, and external integration calls
- Request bodies limited to first 10,000 characters; upload/download bodies excluded intentionally

Integration to open telemetry traces and metrics

* telemetry - wrapper and configuration for open telemetry API

## Database Initialization and Maintenance

- **Internal Script Execution**: Database scripts compiled as resources within application, controlled by framework
- **Groovy Scripts**: Access data using application repository or business API with consistent technical history tracking
- **Automatic Collection Management**: Collections created automatically with first insertion or index creation
- **Data Interventions/Patches**: Numbered patches executed in order with framework tracking of last executed patch

## Testing

Application created in GDF3 can be tested using JUnit testing library. The tests can be simplified and focused on business logic by using test library with the features like:

- **Database snapshots**: Loading and saving the database snapshot to resource files.
- **Authentication nested scopes**: Easy authentication for preconfigured users and application which can be scoped and nested.
- **Simplified REST**: Simplified calling of REST services with data conversion, stale update check, workflow actions and more.
- **Async processes**: Support for testing async calls and batch processes.

Testing library used by JAQ tooling:

core-test - implementation of all common test features for GDF3.

## Unknown, obsolete libraries

launcher, core-spring-integration, dms-ffmpeg, core-xml, graphql, jasper, jwt-security, http-rest, http-rest-client, tools-doc

---

**Document Source**: GDF3_Framework.md  
**Summary Focus**: Core features, architecture, and capabilities overview  
**Page Count**: 2 pages
