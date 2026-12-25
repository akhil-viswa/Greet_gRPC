# Greet gRPC

A Java gRPC example demonstrating unary, server streaming, client streaming, and bidirectional streaming RPC patterns.

The project uses Protocol Buffers for the service contract and Java gRPC for client/server communication.

## Features

- Unary RPC: one request, one response
- Server streaming: one request, multiple responses
- Client streaming: multiple requests, one response
- Bidirectional streaming: multiple requests and responses
- Maven Wrapper for dependency and build management
- Java 21 support

## RPC Methods

The service is defined in [`src/main/proto/Greeting.proto`](src/main/proto/Greeting.proto).

| Method | Type | Behavior |
| --- | --- | --- |
| `greet` | Unary | Returns `Hello <name>` |
| `greetMany` | Server streaming | Sends 10 `Hello <name>` responses |
| `greetLong` | Client streaming | Aggregates all submitted names into one response |
| `greetStream` | Bidirectional streaming | Returns a greeting as each request arrives |

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/account/
│   │   ├── AccountApplication.java
│   │   ├── client/GreetingClient.java
│   │   └── server/
│   │       ├── GreetingServer.java
│   │       └── service/GreetingServiceImpl.java
│   ├── proto/Greeting.proto
│   └── resources/application.yaml
└── test/java/com/example/account/AccountApplicationTests.java
```

## Prerequisites

- Java 21 or newer
- Maven-compatible build environment (the Maven Wrapper is included)
- Ports: `5051` must be available locally

## Getting Started

Clone the repository:

```bash
git clone https://github.com/akhil-viswa/Greet_gRPC.git
cd Greet_gRPC
```

Build the project:

```bash
./mvnw clean package
```

On Windows:

```powershell
./mvnw.cmd clean package
```

## Running the Server

Start `GreetingServer` from your IDE, or run it through Maven:

```bash
./mvnw compile exec:java \
  -Dexec.mainClass=com.example.account.server.GreetingServer
```

The server listens on `localhost:5051` using plaintext gRPC.

## Running the Client

With the server running, start `GreetingClient` with one of the supported operations:

```bash
# Unary RPC
./mvnw compile exec:java \
  -Dexec.mainClass=com.example.account.client.GreetingClient \
  -Dexec.args=greet

# Server streaming RPC
./mvnw compile exec:java \
  -Dexec.mainClass=com.example.account.client.GreetingClient \
  -Dexec.args=greetMany

# Client streaming RPC
./mvnw compile exec:java \
  -Dexec.mainClass=com.example.account.client.GreetingClient \
  -Dexec.args=longGreet

# Bidirectional streaming RPC
./mvnw compile exec:java \
  -Dexec.mainClass=com.example.account.client.GreetingClient \
  -Dexec.args=greatAll
```

The examples currently use fixed names in `GreetingClient`; edit the name lists in that class to customize the requests.

## Tests

Run the test suite with:

```bash
./mvnw test
```

## Technology Stack

- Java 21
- Spring Boot 4.2.1
- gRPC Java 1.86.0
- Protocol Buffers 3
- Maven
