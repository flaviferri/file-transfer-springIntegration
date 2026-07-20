# File Transfer Pipeline using Spring Integration

## Overview

This application implements a file-processing pipeline using Spring Integration.

The system monitors an input directory, enriches messages with metadata, validates file size, routes files according to their extension, transforms file names, and processes them through dedicated integration flows.

---

## Features

* File polling using Spring Integration inbound adapter
* Message enrichment with metadata
* File size validation through filters
* Routing based on file extension
* File renaming through message transformation
* TXT processing flow
* CSV transformation into Java DTO objects
* Structured logging and audit flow
* XML configuration example and migration strategy

---

## Architecture

```text
Input Folder
    ↓
Inbound Adapter + Poller
    ↓
Header Enricher
    ↓
Filter
 ↙         ↘
Reject      Valid
               ↓
            Router
         ↙      ↓
       TXT     CSV
```

---

## Project Structure

```text
src/
├── main/
│   ├── java/
│   │   └── com/flavia/filetransfer/
│   │       ├── config/
│   │       │   └── FileIntegrationConfig.java
│   │       │
│   │       ├── dto/
│   │       │   └── UserDto.java
│   │       │
│   │       └── FileTransferApplication.java
│   │
│   └── resources/
│       └── integration-flow.xml
```

---

## Technologies

* Java 17
* Spring Boot
* Spring Integration
* Maven

---

## Running the application

Clone the repository:

```bash
git clone <repository-url>
```

Run the application:

```bash
mvn spring-boot:run
```

Input files should be placed in:

```text
data/input
```

Processed TXT files will be written to:

```text
data/output/txt
```

---

## Assumptions and limitations

* CSV parsing assumes the format:

```text
name,age,city
```

* Files remaining in the input folder may be processed again after restart.

* Audit currently uses application logging.