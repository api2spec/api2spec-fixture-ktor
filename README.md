# api2spec-fixture-ktor

A Ktor (Kotlin) API fixture for testing api2spec framework detection and route extraction.

## Requirements

- Docker and Docker Compose
- OR JDK 21+ with Gradle

## Docker Development

### Production Build

Build and run the production container:

```bash
docker compose up app --build
```

The API will be available at http://localhost:8080

### Development Environment

Start an interactive development shell:

```bash
docker compose run --rm --service-ports dev
```

Inside the container, run the application:

```bash
gradle run
```

Or build the shadow JAR:

```bash
gradle shadowJar
```

## Local Development (without Docker)

If you have JDK 21+ and Gradle installed locally:

```bash
# Run the application
gradle run

# Build shadow JAR
gradle shadowJar

# Run the JAR
java -jar build/libs/api2spec-fixture-ktor-0.1.0-all.jar
```

## API Endpoints

### Health

- `GET /health` - Health check
- `GET /health/ready` - Readiness check

### Users

- `GET /users` - List all users
- `GET /users/{id}` - Get user by ID
- `POST /users` - Create a new user
- `PUT /users/{id}` - Update a user
- `DELETE /users/{id}` - Delete a user
- `GET /users/{userId}/posts` - Get posts by user

### Posts

- `GET /posts` - List all posts
- `GET /posts/{id}` - Get post by ID
- `POST /posts` - Create a new post

## Example Requests

```bash
# Health check
curl http://localhost:8080/health

# List users
curl http://localhost:8080/users

# Get user by ID
curl http://localhost:8080/users/1

# Create user
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"id": 0, "name": "Charlie", "email": "charlie@example.com"}'

# List posts
curl http://localhost:8080/posts

# Get user's posts
curl http://localhost:8080/users/1/posts
```
