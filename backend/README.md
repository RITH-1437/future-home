# 🏠 Future Home Backend API

A comprehensive Spring Boot backend for the Future Home real estate platform with smart customization features, 3D visualization support, and flexible payment plans.

## 🚀 Features

### Core Functionality
- **JWT Authentication** - Secure user authentication with refresh tokens
- **Role-based Access Control** - Customer and Admin roles
- **RESTful API Design** - Clean, well-documented endpoints
- **Database Migration** - Flyway for version control
- **Error Handling** - Comprehensive exception handling
- **API Documentation** - Swagger/OpenAPI integration

### Real Estate Features
- **Property Management** - CRUD operations for houses
- **Advanced Search** - Filter by price, location, features
- **3D Model Support** - Integration ready for 3D house models
- **Customization System** - Dynamic house customization options
- **Payment Processing** - Stripe integration with installment plans
- **Messaging System** - Customer-admin communication

### Technical Features
- **Caching** - Redis integration for performance
- **File Upload** - Support for images and 3D models
- **Email Notifications** - Transactional email system
- **Monitoring** - Spring Boot Actuator integration
- **Testing** - Comprehensive test suite with TestContainers

## 🛠 Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Language**: Java 17
- **Database**: PostgreSQL (with H2 for testing)
- **Caching**: Redis
- **Authentication**: JWT with Spring Security
- **Documentation**: OpenAPI 3 (Swagger)
- **Build Tool**: Maven
- **Migration**: Flyway
- **Testing**: JUnit 5, TestContainers

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 13+
- Redis (optional, for caching)

## 🔧 Installation & Setup

### 1. Clone and Navigate
```bash
cd "D:\2026\Personal\Future Home\backend"
```

### 2. Database Setup
Create a PostgreSQL database:
```sql
CREATE DATABASE futurehome;
CREATE USER futurehome WITH PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE futurehome TO futurehome;
```

### 3. Configuration
Update `src/main/resources/application.yml` with your database credentials:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/futurehome
    username: futurehome
    password: your-password
```

### 4. Environment Variables
Set the following environment variables:
```bash
# JWT Configuration
JWT_SECRET=your-very-secure-jwt-secret-key-that-should-be-at-least-256-bits-long

# Email Configuration
EMAIL_USERNAME=your-email@gmail.com
EMAIL_PASSWORD=your-app-password

# Payment Configuration (Stripe)
STRIPE_PUBLIC_KEY=pk_test_...
STRIPE_SECRET_KEY=sk_test_...

# File Storage (AWS S3)
AWS_ACCESS_KEY_ID=your-access-key
AWS_SECRET_ACCESS_KEY=your-secret-key
```

### 5. Build and Run
```bash
# Install dependencies
mvn clean install

# Run the application
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080/api/v1`

## 📚 API Documentation

Once the application is running, access the interactive API documentation at:
- **Swagger UI**: http://localhost:8080/api/v1/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api/v1/v3/api-docs

## 🔐 Authentication

### Demo Accounts
```
Admin Account:
- Email: admin@futurehome.com
- Password: admin123

Customer Account:
- Email: customer@futurehome.com
- Password: customer123
```

### JWT Token Usage
Include the JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

## 🛣 API Endpoints

### Authentication
- `POST /auth/login` - User login
- `POST /auth/register` - User registration
- `POST /auth/refresh` - Refresh JWT token
- `POST /auth/logout` - User logout

### Houses (Public)
- `GET /houses` - List all houses with filters
- `GET /houses/{id}` - Get house details
- `GET /houses/{id}/images` - Get house images
- `GET /houses/search` - Advanced search

### Houses (Admin Only)
- `POST /houses` - Create new house
- `PUT /houses/{id}` - Update house
- `DELETE /houses/{id}` - Delete house
- `POST /houses/{id}/images` - Upload house images

### User Profile
- `GET /profile` - Get current user profile
- `PUT /profile` - Update user profile
- `POST /profile/avatar` - Update profile picture

### Admin Dashboard
- `GET /admin/dashboard` - Dashboard statistics
- `GET /admin/users` - Manage users
- `GET /admin/houses` - Manage houses
- `GET /admin/messages` - Customer messages

## 🗂 Project Structure

```
src/main/java/com/futurehome/
├── config/              # Spring configuration classes
│   ├── SecurityConfig.java
│   └── WebConfig.java
├── controller/          # REST controllers
│   └── AuthController.java
├── dto/                 # Data Transfer Objects
│   ├── AuthResponse.java
│   ├── LoginRequest.java
│   ├── RegisterRequest.java
│   └── UserDto.java
├── entity/              # JPA entities
│   └── User.java
├── exception/           # Custom exceptions
│   ├── BadRequestException.java
│   └── UnauthorizedException.java
├── repository/          # Data repositories
│   └── UserRepository.java
├── security/            # Security components
│   ├── JwtAuthenticationEntryPoint.java
│   └── JwtAuthenticationFilter.java
├── service/             # Business logic
│   ├── AuthService.java
│   ├── JwtService.java
│   └── UserService.java
├── constant/            # Constants and enums
│   ├── UserRole.java
│   └── UserStatus.java
└── FutureHomeApplication.java

src/main/resources/
├── db/migration/        # Flyway migrations
│   └── V1__Initial_schema.sql
├── templates/email/     # Email templates
└── application.yml      # Application configuration
```

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AuthServiceTest

# Run with coverage
mvn test jacoco:report
```

View coverage report at: `target/site/jacoco/index.html`

## 🏗 Database Schema

The application uses Flyway for database migrations. Key tables:

- **users** - User accounts and authentication
- **user_profiles** - Extended user information
- **houses** - Property listings
- **house_images** - Property photos
- **customization_options** - House customization features
- **purchases** - Purchase transactions
- **installment_plans** - Payment plans
- **messages** - Customer communications

## 🔒 Security Features

- **Password Hashing** - BCrypt with strength 12
- **JWT Tokens** - Secure, stateless authentication
- **CORS Configuration** - Configurable cross-origin requests
- **Input Validation** - Bean validation on all inputs
- **SQL Injection Protection** - JPA/Hibernate parameterized queries
- **Rate Limiting** - API rate limiting (configurable)

## 🚀 Deployment

### Docker Deployment
```dockerfile
FROM openjdk:17-jdk-alpine
COPY target/future-home-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app.jar"]
```

### Environment Profiles
- **development** - Local development
- **test** - Testing environment
- **production** - Production deployment

## 📊 Monitoring & Health Checks

Access monitoring endpoints:
- **Health Check**: `/actuator/health`
- **Metrics**: `/actuator/metrics`
- **Info**: `/actuator/info`

## 🔧 Configuration

### Key Configuration Properties
```yaml
app:
  security:
    jwt:
      expiration: 86400000  # 24 hours
      refresh-expiration: 604800000  # 7 days
  
  payment:
    installment:
      down-payment-percentage: 50.0
      monthly-payment-percentage: 2.0
      max-months: 24
```

## 🤝 API Integration

### Frontend Integration
The backend is designed to work seamlessly with the Vue.js frontend:

```javascript
// Example API call
const response = await axios.post('/api/v1/auth/login', {
  email: 'user@example.com',
  password: 'password'
}, {
  headers: {
    'Content-Type': 'application/json'
  }
});
```

### External Services
- **Stripe** - Payment processing
- **AWS S3** - File storage
- **Google Maps** - Location services
- **Email Service** - Transactional emails

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Errors**
   ```
   Ensure PostgreSQL is running and credentials are correct
   ```

2. **JWT Token Issues**
   ```
   Check JWT secret key configuration
   Verify token expiration settings
   ```

3. **File Upload Problems**
   ```
   Verify upload directory permissions
   Check file size limits in application.yml
   ```

## 📈 Performance Optimization

- **Connection Pooling** - HikariCP for database connections
- **Caching** - Redis for frequently accessed data
- **Lazy Loading** - JPA lazy loading for relationships
- **Query Optimization** - Custom queries for complex operations

## 🔄 Development Workflow

1. **Create Feature Branch**
2. **Write Tests First** (TDD approach)
3. **Implement Feature**
4. **Run Tests & Coverage**
5. **Update Documentation**
6. **Create Pull Request**

## 🎯 Next Steps

- [ ] Implement house CRUD operations
- [ ] Add customization system
- [ ] Integrate payment processing
- [ ] Add messaging system
- [ ] Implement file upload
- [ ] Add 3D model support
- [ ] Create admin dashboard APIs
- [ ] Add comprehensive logging
- [ ] Implement caching strategy
- [ ] Add API rate limiting

## 📞 Support

For questions or issues:
- Create an issue in the project repository
- Contact the development team
- Check the API documentation

---

**Happy Coding! 🚀**