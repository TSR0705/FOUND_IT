# FoundIt Backend

## Overview
The FoundIt Backend is a RESTful API built with Java and Javalin that provides the server-side functionality for the FoundIt Lost and Found application. It handles user authentication, item management, matching logic, and real-time notifications.

## Features Implemented

### Core Functionality
- User registration and authentication with JWT tokens
- Lost and found item reporting
- Item search with filters and pagination
- Automated matching algorithm
- Real-time notifications via WebSocket
- Admin panel for item management

### Security Features
- BCrypt password hashing
- JWT-based authentication
- Rate limiting for abuse prevention
- Input validation and sanitization

### Database & Persistence
- SQLite database with migrations
- DAO pattern for data access
- Transaction support for atomic operations
- Demo data seeding

### Developer Tools
- Docker containerization
- Health and metrics endpoints
- Comprehensive logging
- Unit and integration tests
- Build automation scripts

## API Endpoints

### Authentication
- `POST /auth/register` - User registration
- `POST /auth/login` - User login

### Items
- `POST /items` - Create new item
- `GET /items/search` - Search items with pagination
- `GET /items/matches/:userId` - Get matches for user
- `PUT /items/:id/status` - Update item status

### Admin
- `GET /admin/items` - Get all items
- `PUT /admin/items/:id/verify` - Verify item
- `DELETE /admin/items/:id` - Delete item

### Real-time
- `WS /ws/notifications` - WebSocket notifications

### Health & Monitoring
- `GET /health` - Service health check
- `GET /metrics` - Basic metrics

## Setup Instructions

### Prerequisites
- Java 11 or higher
- Maven 3.6 or higher
- Docker (optional, for containerization)

### Building the Application

#### Using Build Scripts
```bash
# Linux/Mac
./build.sh

# Windows
build.bat
```

#### Manual Build
```bash
mvn clean package
```

### Running the Application

#### Direct Execution
```bash
java -jar target/FoundItBackend-1.0-SNAPSHOT.jar
```

#### With Docker
```bash
docker-compose up --build
```

### Configuration
The application can be configured through `config.properties`:
- `jwt.secret` - JWT signing secret
- `server.port` - Server port (default: 7000)
- `log.level` - Logging level (DEBUG, INFO, WARN, ERROR)
- `debug.mode` - Enable debug features

### Demo Mode
To run in demo mode, create a `demo_config.properties` file in the parent directory. This will:
- Load demo data on startup
- Enable additional logging
- Simulate certain behaviors for testing

## Database Schema

The application uses SQLite with the following tables:

### Users
- `id` - Primary key
- `username` - Unique username
- `email` - Unique email (SRMIST domain only)
- `password` - BCrypt-hashed password
- `created_at` - Timestamp

### Items
- `id` - Primary key
- `name` - Item name
- `description` - Item description
- `category` - Item category
- `location` - Where item was lost/found
- `date` - Date of incident
- `type` - LOST or FOUND
- `status` - ACTIVE, MATCHED, or RESOLVED
- `owner_id` - Foreign key to users
- `contact_info` - Contact information
- `created_at` - Timestamp

### Matches
- `id` - Primary key
- `lost_item_id` - Foreign key to items
- `found_item_id` - Foreign key to items
- `confidence_score` - Match confidence (0.0-1.0)
- `status` - PENDING, ACCEPTED, or REJECTED
- `created_at` - Timestamp

## Testing

### Unit Tests
Run unit tests with:
```bash
mvn test
```

### Integration Tests
End-to-end tests are available in `EndToEndTest.java` to verify the complete workflow.

## Docker Support

The application includes Docker configuration for easy deployment:
- `Dockerfile` defines the application container
- `docker-compose.yml` orchestrates the service
- Volumes are mounted for database and image persistence

## Logging

The application provides comprehensive logging:
- Configurable log levels
- Separate files for application and SQL logs
- Debug mode for detailed information

## Rate Limiting

To prevent abuse, the following endpoints are rate-limited:
- `/auth/register` - 5 requests per minute
- `/auth/login` - 5 requests per minute
- `/items` - 5 requests per minute

Rate limit headers are included in responses:
- `X-RateLimit-Limit` - Maximum requests
- `X-RateLimit-Remaining` - Remaining requests
- `X-RateLimit-Reset` - Seconds until reset

## WebSocket Notifications

Real-time notifications are provided via WebSocket:
- Endpoint: `/ws/notifications`
- Users receive match notifications
- Admins receive system notifications

## Health Checks

Monitor application health with:
- `/health` - Basic health status
- `/metrics` - Performance metrics

## Development

### Project Structure
```
src/
├── main/
│   ├── java/
│   │   └── com/foundit/backend/
│   │       ├── controllers/  # HTTP request handlers
│   │       ├── db/           # Database access objects
│   │       ├── models/       # Data models
│   │       ├── services/     # Business logic
│   │       └── utils/        # Utility classes
│   └── resources/            # Configuration files
└── test/                     # Test files
```

### Adding New Features
1. Create new DAO methods in the appropriate DAO class
2. Add business logic in service classes
3. Implement HTTP handlers in controllers
4. Add unit tests for new functionality
5. Update API documentation

## Troubleshooting

### Common Issues
1. **Database Lock**: Ensure only one instance is running
2. **Port Conflicts**: Change port in config.properties
3. **JWT Issues**: Verify secret key configuration
4. **Docker Issues**: Check volume permissions

### Logs
Check logs in the `logs/` directory for detailed error information.

## Contributing
1. Fork the repository
2. Create a feature branch
3. Implement changes
4. Add tests
5. Submit a pull request

## License
This project is licensed under the MIT License - see the LICENSE file for details.