# XML to Java DSL Migration Strategy

## Overview

The XML configuration and Java DSL implementation represent the same integration concepts but using different approaches. XML provides a declarative configuration style, while Java DSL offers a fluent and type-safe API.

The migration approach focuses on preserving the behavior of the integration flow while translating each XML component into its Java DSL equivalent.

## Key Mapping Decisions

### Inbound Adapter

XML:

```xml
<int-file:inbound-channel-adapter
    directory="data/input"
    channel="fileInputChannel">
    <int:poller fixed-delay="3000"/>
</int-file:inbound-channel-adapter>
```

Java DSL:

```java
IntegrationFlow.from(
    Files.inboundAdapter(new File("data/input")),
    e -> e.poller(Pollers.fixedDelay(3000))
)
```

Decision:
The inbound adapter remains responsible for monitoring the input directory and generating messages.

---

### Filter

XML:

```xml
<int:filter
    input-channel="fileInputChannel"
    output-channel="validFileChannel"/>
```

Java DSL:

```java
.filter(file -> file.length() <= maxSize)
```

Decision:
The filtering logic remains unchanged; only the syntax changes.

---

### Router

XML:

```xml
<int:router/>
```

Java DSL:

```java
.route(...)
```

Decision:
Routing behavior is preserved by keeping the same extension-based logic.

---

## Behavioral Differences

XML:

* Explicit channel wiring between components.
* Configuration is separated from application code.
* Common in legacy enterprise systems.

Java DSL:

* Type-safe configuration.
* Easier refactoring and maintenance.
* More readable and compact.

---

## Migration Steps

1. Identify all XML integration components.
2. Map each XML element to its Java DSL equivalent.
3. Preserve channel connections and message flow behavior.
4. Maintain existing routing and filtering logic.
5. Verify message headers and payload transformations.
6. Validate that application behavior remains unchanged after migration.
