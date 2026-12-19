
### Resource Query Language (RQL)

**RQL (Resource Query Language)** is a syntax for constructing data queries as a string literal, providing a standardized interface for requesting data from *GDF3 REST APIs*. The RQL string is passed as a URL query parameter within a standard *HTTP GET URL*. On the server side, the API endpoint parses this string to formulate and execute a corresponding database query against the underlying data source. This architecture allows clients to define specific data requirements, including field selection and relational data inclusion, without requiring dedicated API endpoints for each unique data view. The primary function of RQL is to abstract the underlying database query language and expose a consistent data retrieval mechanism over HTTP.

This model enables client applications to define data retrieval operations, including filtering criteria and sorting directives, by appending a structured query string to the base resource URL. The query string contains a set of operators and expressions that specify the conditions a record must meet to be included in the result set. Furthermore, the string can contain directives for ordering the returned data based on one or more resource attributes, in either ascending or descending sequence. This method decouples the client's data presentation logic from the server's data access implementation. Consequently, the responsibility for defining the structure of a specific data request is shifted from the server to the client.

#### A Metadata-Driven Approach

This metadata-driven query language provides an alternative to the practice of implementing numerous, specific *Spring backend controller methods* to handle discrete search requirements. This approach utilizes a data model's schema to interpret and execute queries dynamically, rather than relying on pre-compiled, operation-specific logic. It decouples the query capabilities from the application's service layer implementation, allowing for greater flexibility. The system can adapt to different data structures by reading their metadata definitions. This centralization of data definition and query logic can improve system maintainability and reduce code duplication.

*   **Simplified Endpoints**: This architecture consolidates multiple specific search endpoints into a single, generic endpoint. Instead of defining distinct endpoints for each query permutation, such as `/searchByDate` or `/searchByNameAndStatus`, the system exposes one endpoint that accepts a structured query string as a parameter. This parameter specifies the filtering, sorting, and projection criteria for the request. This design pattern reduces the API surface area, which simplifies client-side integration and server-side maintenance. It also removes the requirement to deploy new application code to support new types of queries.

*   **Dynamic Translation**: The framework processes the incoming RQL (RESTful Query Language) string at runtime. It parses the string to interpret the requested filtering conditions, field selections, and sorting orders. Using the application's entity metadata model—which defines the data structures, fields, and relationships—the framework validates the query against the available data model to prevent invalid operations. Subsequently, it constructs an equivalent and efficient *SQL query* for execution against the underlying database. This translation process is designed to mitigate security risks, such as SQL injection, through mechanisms like input parameterization.

---

**Spring backend controller methods**

In the Spring Framework, a controller method is a function within a class annotated with `@RestController` or `@Controller` that is mapped to handle specific HTTP requests. Each method is typically bound to a unique URL endpoint and HTTP method, such as `GET /users/{id}`. These methods are responsible for processing incoming request parameters, invoking business logic in service layers, and serializing a response to the client. In conventional architectures, a distinct controller method is often created for each specific query permutation, leading to a large number of methods as searchable attributes increase. This pattern can result in significant code duplication and an expanded API surface area that requires frequent modification.

**SQL queries**

SQL (Structured Query Language) is the standard declarative language used for managing and manipulating data in a relational database management system (RDBMS). An SQL query is a command, typically beginning with `SELECT`, `INSERT`, `UPDATE`, or `DELETE`, that instructs the database engine to perform an operation. In the context of this architecture, the framework dynamically generates `SELECT` statements based on the parsed RQL input. These generated queries are constructed to be performant by including specific `WHERE` clauses for filtering, `JOIN` clauses for relating tables, and column lists for data projection. The abstraction of SQL generation from the application developer simplifies data retrieval and helps ensure that database interactions are consistent and secure.

#### Client-Side Querying Capabilities

Using the Resource Query Language (RQL), client-side applications can execute complex data operations without requiring modifications to the backend codebase. This functionality includes the ability to:

*   Query any exposed entity property.
*   Traverse complex relational links.
*   Control data pagination.

#### Security and Integrity

The ***GDF3 framework*** is the software architecture component responsible for processing and fulfilling data requests. It functions by receiving an incoming ***RQL query*** and validating it against a corresponding ***JSON metadata schema*** before execution. This validation is a mandatory first step in the request lifecycle. The framework's primary role is to serve as a secure gateway to the underlying data services, ensuring that all interactions adhere to a predefined contract. This process isolates the data persistence layer from direct client interaction.

An ***RQL query***, or Request Query Language query, is a structured data request submitted to the framework. It specifies the data entities, fields, and filter conditions for the desired operation. RQL is designed to provide clients with a flexible interface for data retrieval and manipulation. The syntax of an RQL query must conform precisely to the structure defined within the system's metadata. This includes correct field names, appropriate data types for values, and valid logical operators.

The ***JSON metadata schema*** is a declarative contract that defines the valid structure and constraints for all RQL queries. This schema enumerates all permissible data fields, specifies their expected data types (e.g., string, integer, boolean), and can define access control permissions for specific operations or fields. The validation process involves a systematic comparison of the incoming query's structure against this schema. If the query attempts to access a field not defined in the schema, or if it violates a data type constraint, the framework rejects the transaction and returns an error response.

This validation mechanism is integral to maintaining system security and data integrity. By enforcing schema compliance for every request, the framework prevents malformed queries or unauthorized access attempts from propagating to the data layer. This design allows the system to support a dynamic query language without compromising the structural integrity or security of the stored data. The separation of validation logic from execution logic ensures that system stability is maintained.

#### Standard Relational Operators

These operators perform mathematical and equality comparisons against metadata properties.

##### `eq($property, $value)`

This equality operator filters the dataset to return objects where the specified metadata property's value is equal to the provided constant value.

**Key Features:**
- Translates to standard SQL `=` condition for equality-based filtering
- Validates and casts values to the property's defined data type (integer, boolean, etc.)
- Case-sensitive comparison by default, controlled by database collation settings

**Use Cases:**
- Exact-match lookups for retrieving specific records
- Filtering by unique identifiers (email, status codes)
- Optimized with database indexes on target properties

---

##### `ne($property, $value)`

This inequality operator filters the dataset to return objects where the specified property's value is not equal to the provided constant value.

**Key Features:**
- Translates to standard SQL `<>` or `!=` syntax for exclusion filters
- Prevents SQL injection attacks through parameterized queries
- Offloads filtering logic to the database for efficient execution

**Use Cases:**
- Excluding records with specific states (obsolete, inactive, error status)
- Creating exclusion-based search patterns
- Building scalable applications by delegating filtering to the database

---

##### `lt($property, $value)`

This mathematical operator filters objects to include only those where the specified property's value is less than the provided comparison value.

**Key Features:**
- Works with quantitative data types: integers, decimals, dates, timestamps
- Validates property compatibility to prevent invalid operations
- Delegates comparison to the database's SQL engine for efficient execution

**Use Cases:**
- Retrieving records created before a certain date
- Finding values below a specified threshold
- Time-series analysis and threshold-based alerting

---

##### `gt($property, $value)`

This mathematical operator filters objects to include only those where the specified property's value is greater than the provided comparison value.

**Key Features:**
- Designed for quantitative metadata data types (numeric, temporal)
- Translates to standard SQL `>` condition with index utilization
- Scales with underlying database system through query optimizer

**Use Cases:**
- Querying for data after a certain point (future events, logs)
- Identifying records exceeding quantitative thresholds
- Forward-looking queries in scheduling, analytics, and monitoring

---

##### `le($property, $value)`

This inclusive mathematical operator filters entities where the property's value is less than or equal to the provided value.

**Key Features:**
- Translates to standard SQL `<=` operator
- Includes records where property value equals the boundary value
- Ensures entire desired range is captured in results

**Use Cases:**
- Creating inclusive date range filters (including end date)
- Preventing "off-by-one" errors in data retrieval logic
- Financial and analytical applications requiring precise boundaries

---

##### `ge($property, $value)`

This inclusive mathematical operator filters entities where the property's value is greater than or equal to the provided value.

**Key Features:**
- Translates to standard SQL `>=` operator
- Includes all records from a specific starting point onwards
- Guarantees comprehensive data inclusion from specified starting point

**Use Cases:**
- Generating reports with data from a specific start date
- Filtering by minimum values or start dates
- Open-ended range queries for time-based reporting

---

#### String Matching & Pattern Operators

These operators are used for executing text-based searches against string metadata properties.

##### `like($property, $value)`

This pattern matching operator filters returned objects where the specified property's text value matches a user-provided wildcard pattern.

**Key Features:**
- Translates directly to standard SQL `LIKE` operator
- Supports `%` (any characters) and `_` (single character) wildcards
- Performance impact with leading wildcards (full table scan)

**Use Cases:**
- Partial-text search functionality in user interfaces
- Basic search bar implementations
- Flexible pattern matching with SQL wildcards

**Performance Considerations:**
- Leading wildcards (`%search`) cannot use standard indexes
- Recommended to index properties frequently queried with this operator
- May be restricted on large, un-indexed tables to prevent performance bottlenecks

---

##### `rlike($property, $value)`

This operator filters for objects where the specified property's string value matches a regular expression pattern. It is a computationally intensive operation.

**Key Features:**
- Provides high precision for string searching with complex patterns
- Bypasses standard B-tree database indexes (resource-intensive)
- Can validate formats like email addresses or phone numbers

**Use Cases:**
- Specific data mining queries requiring complex pattern matching
- Format validation (emails, phone numbers)
- Advanced pattern matching beyond simple wildcards

**Performance Considerations:**
- Evaluating regex across large datasets is resource-intensive
- Generally used in conjunction with other restrictive, index-utilizing operators
- Framework restricts standalone usage on large tables to prevent performance degradation

---

##### `contains($property, $value)`

This operator filters objects to find records where the target string field contains the specified substring value at any position within its content.

**Key Features:**
- Functions as a syntax wrapper that prepends and appends `%` wildcard
- Translates to `WHERE name LIKE '%value%'` internally
- Provides simplified interface for substring searches

**Use Cases:**
- Basic search functionality in user interfaces
- Finding terms regardless of position in text field
- User-friendly search for users unfamiliar with wildcard syntax

**Performance Considerations:**
- Similar to `like` with leading wildcard (full table scan)
- Framework restricts standalone usage on large datasets
- Should be combined with other restrictive operators for large tables

---

##### `startsWith($property, $pattern)`

This string matching operator filters for objects where the specified property's text value matches the provided search pattern at the beginning of the string.

**Key Features:**
- Efficient operation using standard B-tree indexes
- No full table scan required for prefix matching
- Allows standalone usage even on large-scale tables

**Use Cases:**
- Performant autocomplete drop-downs and type-ahead search fields
- Responsive UI implementations with predictable database performance
- Prefix-based searches on large volumes of data

---

#### Structural & Collection Operators

These operators interact with array structures, null states, and relational collections defined in the metadata.

##### `exists($property, $bool)`

This structural validation operator filters objects based on the presence or absence of a specified metadata property. It evaluates whether the property is defined and not null within the database record. This operation translates to a standard SQL `IS NOT NULL` or `IS NULL` clause, with the specific clause determined by the boolean parameter.

**Key Features:**
- Filters based on property existence/absence
- Translates to SQL `IS NOT NULL` or `IS NULL` clause
- Queries based on data structure rather than values

**Use Cases:**
- Sparse dataset queries where data elements may be missing
- Incomplete record identification for data entry or processing
- Structure-based queries independent of property values

---

##### `size($property, $size)`

This collection operator targets array-based metadata properties, filtering parent objects to return only those where the specified array contains a number of elements equal to the provided integer. It allows an API client to query an entity based on the relational count of its sub-collections without retrieving the full array content. The framework abstracts the underlying database complexity by generating the necessary SQL aggregate sub-queries (e.g., using `COUNT()`) automatically.

**Key Features:**
- Targets array-based metadata properties
- Queries based on relational count of sub-collections
- Generates SQL aggregate sub-queries automatically

**Use Cases:**
- Zero assigned tasks: Identify users with zero assigned tasks
- Blocking issues: Find project records with specific number of blocking issues
- Relational count queries for array properties

---

##### `in($property, $array-of-values)`

This inclusion operator filters objects, returning those where a specified property's value matches any one of the values provided in the input array. It translates directly to a standard SQL `IN (...)` clause, which allows for efficient querying of multiple distinct values within a single API request.

**Key Features:**
- Filters objects matching any value in input array
- Translates to standard SQL `IN (...)` clause
- Efficient querying of multiple distinct values

**Use Cases:**
- Batch record fetching by primary keys
- Status code filtering with multiple allowed values
- Network efficiency by minimizing round trips

---

##### `nin($property, $array-of-values)`

This exclusion operator filters objects, returning those where a specified property's value does not match any of the values provided in the input array. The operator translates directly to a standard SQL `NOT IN (...)` clause, allowing a client to exclude a list of specified values from a query result set.

**Key Features:**
- Filters objects excluding values in input array
- Translates to standard SQL `NOT IN (...)` clause
- Excludes list of specified values from results

**Use Cases:**
- Filter obsolete statuses from results
- Hide blacklisted user accounts
- Negative search by defining result sets by exclusion criteria

---

#### Logical Composition Operators

These operators are used to logically group multiple conditions, enabling the construction of complex query trees.

##### `and($query, $query, ...)`

The `and` operator functions as a logical grouping mechanism that applies an intersection operation across the set of results from all sub-queries provided as its arguments. This means that for a record to be included in the final result set, it must match the criteria specified in every sub-query. The framework ensures that each returned entity record satisfies every single individual condition enclosed within the `and` block. If any one of the nested conditions evaluates to false for a given record, that record is excluded from the result set. This guarantees that the final output is a precise subset of data matching all specified criteria.

**Key Features:**
- Applies intersection operation across sub-queries
- All conditions must be satisfied for inclusion
- Preserves correct logical precedence in complex queries

**Use Cases:**
- Multi-condition filtering into single precise database query
- Complex business rules within REST URLs
- Nested query trees with `or` operators

---

##### `or($query, $query, ...)`

This logical grouping operator applies a union operation across the result sets of its sub-queries. For a record to be included in the final result set, it must match the criteria of at least one of the sub-queries provided as arguments. The framework evaluates this operator by ensuring that any returned entity record satisfies at least one of the conditions defined within the `or` block. A record is included in the results if it matches the first condition, or the second condition, and so on; if a record does not match any of the nested conditions, it is excluded.

**Key Features:**
- Applies union operation across sub-queries
- At least one condition must be satisfied for inclusion
- Enables flexible search across multiple criteria

**Use Cases:**
- Flexible search across multiple fields (e.g., Title OR Description)
- Disjunctive criteria where any matching condition satisfies query
- Dynamic search forms with user-selected criteria

---

##### `not($rql)`

This logical operator applies a mathematical negation to its single RQL sub-query argument, inverting the outcome of the condition or group of conditions nested within it. Any record that would have been matched by the sub-query is excluded from the final result set, and conversely, any record that would have been excluded is included. The primary function of this operator is to reverse the boolean logic of its enclosed sub-query, effectively transforming an inclusion filter into an exclusion filter.

**Key Features:**
- Applies mathematical negation to sub-query
- Inverts inclusion/exclusion logic
- Transforms inclusion filter into exclusion filter

**Use Cases:**
- Inverse queries: Find records that do NOT match a condition
- Exclusion filters: Create exclusion-based search patterns
- Manual inversion of complex query strings

---

#### Projection, Sorting, and Pagination

These operators determine the structure, order, and size of the data payload before it is transmitted over the network.

##### `select($property, $property, ...)`

This payload optimization operator constrains the returned JSON object to include only the properties specified in its arguments.

**Key Features:**
- Reduces payload size by transmitting only necessary data
- Minimizes backend memory consumption by not loading unneeded fields
- Allows clients to specify precise data requirements
- Critical for mobile applications with limited bandwidth

**Use Cases:**
- Fetching user profiles with specific fields only
- Retrieving large records with subset of fields needed
- Optimizing API responses for different client types (web, mobile, IoT)

---

##### `limit($maxCount, $start)`

This pagination operator constrains the query to return a specific contiguous range of entity objects from the total result set.

**Parameters:**
- `$maxCount`: Maximum number of records to return (required)
- `$start`: Zero-based starting offset (optional, defaults to 0)

**Key Features:**
- Translates to SQL `LIMIT / OFFSET` for database-level execution
- Prevents loading entire result sets into server memory
- Enables incremental data loading for tables and infinite-scroll interfaces
- Scales efficiently with dataset size

**Use Cases:**
- Paginated API responses with page-based data loading
- Loading large datasets incrementally
- Infinite scroll UI patterns

---

##### `first()`

This convenience operator modifies a query to terminate after finding the first matching entity record and returns only that single record.

**Key Features:**
- Database can stop scanning as soon as first match is found
- Returns single JSON object instead of array
- Omits array brackets for smaller network payload
- Serves as efficient alternative to `count()` for existence checks

**Use Cases:**
- Retrieving most recent record (latest user, most recent order)
- Verifying existence without fetching full data
- "Find top" widgets for dashboard items

---

##### `one()`

This validation operator asserts that the query's result set must contain exactly one entity record. Returns an HTTP error if zero or more than one record is found.

**Key Features:**
- Proactively detects data corruption (duplicate records)
- Enforces business logic expectations at API layer
- Creates robust and predictable API contract
- Serves as safeguard against unexpected data conditions

**Use Cases:**
- Querying by unique identifiers (e.g., corporate tax ID)
- Validating data integrity for fields expected to be unique
- Checking uniqueness constraints at database level

---

##### `sort($+property, $-property, ...)`

This organizational operator sorts the result set based on the specified properties and their corresponding directional prefixes.

**Syntax:**
- `sort($+property, $-property, ...)` where `+` = ascending, `-` = descending
- No prefix defaults to ascending order

**Key Features:**
- Sorting performed at database level with indexes
- UI components can request pre-sorted data directly
- Database engines highly optimized for sorting operations

**Use Cases:**
- Ascending sort: `sort($+name)`
- Descending sort: `sort($-createdAt)`
- Multi-field sort: `sort($+lastName, $+firstName)`
- Mixed sort: `sort($+status, $-priority)`

---

#### Aggregation Operators

These operators perform aggregate calculations across the result set on the backend server.

##### `count($name)`

This aggregation operator returns the integer count of matching records in the query's result set. The operation omits the entity data payload from the response. This design reduces the size of the response payload by returning only the calculated total. The backend framework optimizes this operation by generating a SQL `SELECT COUNT(*)` query. This approach avoids the performance overhead associated with fetching and serializing a large number of rows from the database.

**Key Features:**
- Returns only integer count without entity data
- Generates SQL `SELECT COUNT(*)` query
- Optional `$name` argument for renaming JSON output key

**Use Cases:**
- Populating UI pagination controls
- Powering dashboard summary metrics
- Frontend parsing of count values

---

##### `sum($property, $name)`

This aggregation operator calculates and returns the mathematical sum of a numerical value within a specified property across the entire matching result set. The framework delegates the computation to the database engine, which executes a standard SQL `SUM()` function. This leverages the database's native optimization for aggregate functions. Executing the calculation on the database server reduces the amount of data that must be transferred to the client.

**Key Features:**
- Calculates mathematical sum across result set
- Delegates computation to database engine
- Reduces data transfer by computing server-side
- Optional `$name` parameter for result aliasing

**Use Cases:**
- Calculating total aggregated costs
- Determining total recorded project hours
- Aggregating numerical metrics without full dataset
- API reporting and analytical capabilities

---

##### `max($property, $name)`

This operator finds and returns the maximum numerical or chronological value within a specified property across the entire matching result set. The operation utilizes the native SQL `MAX()` aggregate function within the database engine. This determines the highest boundary value without transferring the full dataset over the network. This server-side execution minimizes network latency and client-side processing requirements.

**Key Features:**
- Finds maximum value across result set
- Utilizes native SQL `MAX()` aggregate function
- Minimizes network traffic for analytical results
- Server-side execution reduces client processing

**Use Cases:**
- Discovering latest transaction date
- Identifying highest recorded system temperature
- Locating most expensive inventory item
- Network-efficient analytical queries

---

##### `min($property, $name)`

This operator finds and returns the minimum numerical or chronological value within a specified property across the entire matching result set. Similar to the `max` operator, this operation utilizes the native SQL `MIN()` aggregate function within the relational database engine. This approach delegates the computation to the database, which is optimized for such calculations. The result is returned to the client without the need to transfer the full dataset.

**Key Features:**
- Finds minimum value across result set
- Utilizes native SQL `MIN()` aggregate function
- Delegates computation to optimized database engine
- Improves API response times for large datasets

**Use Cases:**
- Discovering oldest active system user
- Identifying lowest recorded daily stock price
- Locating earliest scheduled project task
- Improved API performance for large datasets

---

##### `elemMatch($property, $condition)`

This relational operator filters objects where a value within a nested array property matches a specified `$condition`. It provides the capability to execute queries against nested sub-documents or array items. The nested condition is defined using the RQL syntax. This allows for filtering based on the properties of elements within a collection that is itself a property of a parent document.

**Key Features:**
- Filters nested array properties
- Defines nested condition using RQL syntax
- Enables querying of nested document structures
- Works within relational query model

**Use Cases:**
- Querying nested sub-documents or array items
- Filtering based on properties of array elements
- Example: `elemMatch(documentReferences, eq(businessCode, BD75))` returns parent entities containing at least one document reference with `businessCode` equal to `BD75`
- Document-oriented databases within relational model

---

#### Framework Extension Functions

The GDF3 framework extends the standard RQL syntax with a set of custom backend functions. These functions are made available within the query execution context. The framework's query parser identifies these functions and processes them on the server-side before the query is executed against the data source. This allows for the inclusion of server-managed state and logic directly within an RQL query string. The primary purpose of these extensions is to provide dynamic, context-aware data that is not available on the client-side.

##### `currentUser()`

This extension function returns the system identifier of the authenticated user who is executing the current API request. This function provides a secure method for accessing the user's identity within a query. It is resolved on the server during query execution, ensuring the user ID is derived from a trusted session context. This mechanism prevents the need for the client to supply its own user identifier, which could be a potential security vulnerability. The function is designed to support the implementation of user-specific data retrieval and authorization rules.

**Key Features:**
- Resolved on server during query execution
- Server-resolved user ID prevents client-side manipulation
- Generic reusable queries work across different user contexts
- Data access policy enforcement at data source level
- Foundation for dynamic, user-centric features

**Use Cases:**
- Secure identity for user-specific queries
- Generic reusable queries (e.g., `eq(assigneeId, currentUser())`)
- Data access policy enforcement
- Dynamic personalization (personalized dashboards, data views)

---

##### `now()`

This temporal extension function provides the current system datetime at the moment of query execution. This function is resolved by the backend server, ensuring the timestamp is accurate and consistent. It returns a value with millisecond precision, reflecting the server's clock. The primary use case is for queries that require a time-based comparison against a reliable, server-authoritative clock. This avoids discrepancies that could arise from using client-side timestamps.

**Key Features:**
- Evaluated on backend server for consistency
- Server-authoritative time ensures chronological consistency
- Mitigates issues from incorrect client clock settings
- Eliminates need for client-side timestamp calculation

**Use Cases:**
- Accurate timestamps for time-sensitive queries
- Querying time-sensitive records (e.g., `lt(dueDate, now())` for overdue items)
- Client-side simplification by removing timestamp calculation
- Time-based filtering with reliable timestamps

---

##### `toDate(dateTimeValue, pattern)`

This function provides capabilities for datetime manipulation, including temporal arithmetic and value masking, directly within an RQL query. It allows for the construction of dynamic date-based query conditions without server-side pre-processing outside of the query itself. The function takes a baseline datetime value and a formatting pattern as input. It then returns a new datetime value modified according to the specified pattern. This enables the creation of complex, relative time-window queries.

**Key Features:**
- Pattern syntax control for dynamic chronological queries
- Predicate pushdown to database engine for efficiency
- Enables complex temporal boundaries within query itself
- Offloads time-window processing to database

**Use Cases:**
- Temporal arithmetic for relative time windows
- Finding records modified within last three months
- Dynamic reporting periods for analytics and auditing
- Complex date-based query conditions


