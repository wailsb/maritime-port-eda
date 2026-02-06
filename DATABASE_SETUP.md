# Maritime Port Auth Service - Database Setup Guide

## Quick Start

### 1. Start Docker Compose Infrastructure
```bash
cd /home/pengux8/maritime-port-eda/docker
docker-compose -f compose.yml up -d
```

**What starts:**
- PostgreSQL on `localhost:5432`
  - Database: `logistics_db`
  - User: `admin`
  - Password: `portpassword123`
- Kafka on `localhost:9092` (KRaft mode, no Zookeeper)

### 2. Verify Containers are Running
```bash
docker ps
# You should see: port-db (PostgreSQL) and port-kafka (Kafka)
```

### 3. Run Spring Boot Application
```bash
mvn spring-boot:run
# or
java -jar target/auth-service-1.0.0-SNAPSHOT.jar
```

### 4. Verify Connection
```bash
# Check logs for:
# ✅ "Database connection successful"
# ✅ "HikariPool-1 - Connection is alive"

# Or access API
curl http://localhost:8080/api/v1/auth/admin/verify \
  -H "Authorization: Bearer token_here"
```

---

## Database Configuration Details

### application.yaml Settings

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/logistics_db
    driver-class-name: org.postgresql.Driver
    username: admin
    password: portpassword123
    hikari:
      maximum-pool-size: 20      # Max connections
      minimum-idle: 5             # Min idle connections
      connection-timeout: 20000   # Timeout in ms
      idle-timeout: 300000        # Close idle after 5 min
      max-lifetime: 1200000       # Max connection lifetime 20 min

  jpa:
    database-platform: org.hibernate.dialect.PostgreSQL15Dialect
    hibernate:
      ddl-auto: update            # Auto-create/update schema
      # Tables auto-created:
      # - user (base table with discriminator_column)
      # - manager (extends user)
      # - admin (extends user)
      # - role
      # - terminal
      # - booking_status
```

### Connection Pool (HikariCP)

Your application uses **HikariCP** (default in Spring Boot 3+):
- **Maximum Pool Size (20)**: Max concurrent connections
- **Minimum Idle (5)**: Keep 5 connections open minimum
- **Connection Timeout (20s)**: Wait max 20s for a connection
- **Idle Timeout (5 min)**: Close connections idle > 5 minutes
- **Max Lifetime (20 min)**: Force reconnection every 20 minutes

This balances:
✅ Performance (fast connection retrieval)
✅ Resource efficiency (doesn't hold unused connections)
✅ Stability (prevents stale connections)

### Kafka Integration

```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: StringSerializer
      value-serializer: JsonSerializer
      acks: all  # Wait for all replicas
    consumer:
      group-id: maritime-auth-service
```

Topics used in the system:
- `user-events` - User registration/deletion events
- `manager-events` - Manager assignment/permissions changes
- `admin-events` - Admin audit logs
- `booking-events` - Booking status changes (from booking service)

---

## Database Tables Created Automatically

With `ddl-auto: update`, Hibernate creates these tables:

```sql
-- Base user table with discriminator column
user (
  id BIGSERIAL PRIMARY KEY,
  username VARCHAR(255) UNIQUE,
  email VARCHAR(255),
  password VARCHAR(255),
  role VARCHAR(50),
  dtype VARCHAR(50),  -- Discriminator: CARRIER, TERMINAL_OPERATOR, PORT_ADMIN
  -- Carrier-specific
  company_name VARCHAR(255),
  fleet_size INTEGER,
  -- Manager-specific
  assigned_terminal_id BIGINT,
  employee_id VARCHAR(255),
  -- Admin-specific
  super_admin BOOLEAN,
  -- Common
  enabled BOOLEAN,
  created_at TIMESTAMP,
  updated_at TIMESTAMP,
  last_login TIMESTAMP
)

-- Manager extends User
manager (
  id BIGINT PRIMARY KEY,
  can_validate_bookings BOOLEAN,
  can_reject_bookings BOOLEAN,
  can_modify_capacity BOOLEAN,
  can_view_all_terminals BOOLEAN,
  FOREIGN KEY (id) REFERENCES user(id)
)

-- Admin extends User
admin (
  id BIGINT PRIMARY KEY,
  can_manage_users BOOLEAN,
  can_manage_terminals BOOLEAN,
  can_manage_operators BOOLEAN,
  can_view_audit_logs BOOLEAN,
  can_configure_system BOOLEAN,
  can_manage_ai_settings BOOLEAN,
  FOREIGN KEY (id) REFERENCES user(id)
)

-- Terminal/Port
terminal (
  id BIGSERIAL PRIMARY KEY,
  code VARCHAR(50) UNIQUE,
  name VARCHAR(255),
  max_trucks_per_hour INTEGER,
  max_trucks_per_day INTEGER,
  slot_duration_minutes INTEGER,
  operating_start TIME,
  operating_end TIME,
  active BOOLEAN,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)

-- Lookup tables
role (...)
booking_status (...)
```

---

## Testing Database Connection

### Method 1: Run Unit Test
```bash
mvn test -Dtest=DatabaseConnectionTest
# Output:
# ✅ Database connection successful!
# Database: PostgreSQL
# Version: 15.x
```

### Method 2: Via Spring Boot CLI
```bash
# Start app with debug logging
java -jar target/auth-service-1.0.0-SNAPSHOT.jar \
  --logging.level.org.hibernate.SQL=DEBUG
```

### Method 3: Direct SQL Test
```bash
# Connect to PostgreSQL directly
psql -h localhost -U admin -d logistics_db -p 5432
# Password: portpassword123

# In psql:
\dt  # List all tables
SELECT * FROM "user";
```

---

## Environment Variables (for Production)

For security, use environment variables instead of hardcoding:

```bash
# Create .env file
export SPRING_DATASOURCE_URL=jdbc:postgresql://db-server:5432/logistics_db
export SPRING_DATASOURCE_USERNAME=admin
export SPRING_DATASOURCE_PASSWORD=your_secure_password
export SPRING_JPA_HIBERNATE_DDL_AUTO=validate
export JWT_SECRET=your-256-bit-secret-key
```

Then in `application.yaml`:
```yaml
spring:
  datasource:
    url: ${SPRING_DATASOURCE_URL}
    username: ${SPRING_DATASOURCE_USERNAME}
    password: ${SPRING_DATASOURCE_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: ${SPRING_JPA_HIBERNATE_DDL_AUTO:update}
```

---

## Troubleshooting

### Issue: "Connection refused"
```
Caused by: java.net.ConnectException: Connection refused
```
**Solution:**
```bash
docker ps  # Check if port-db is running
docker logs port-db  # Check PostgreSQL logs
docker-compose -f compose.yml up -d db-postgres  # Restart
```

### Issue: "FATAL: password authentication failed"
```
Caused by: org.postgresql.util.PSQLException: FATAL: password authentication failed
```
**Solution:**
- Check username: `admin`
- Check password: `portpassword123`
- Verify in `compose.yml` POSTGRES_PASSWORD matches

### Issue: "database 'logistics_db' does not exist"
**Solution:**
```bash
docker logs port-db  # Check if DB was created
docker-compose -f compose.yml down -v  # Remove and restart
docker-compose -f compose.yml up -d
```

### Issue: "connection pool exhausted"
```
HikariPool-1 - Connection is not available
```
**Solution:**
- Increase `maximum-pool-size` in application.yaml
- Check for connection leaks (unused connections not closed)
- Verify queries are completing

### Issue: "Kafka connection timeout"
```
org.apache.kafka.clients.NetworkClient: [Consumer clientId=...] Connection to node -1 could not be established
```
**Solution:**
```bash
docker ps  # Check if port-kafka is running
docker logs port-kafka  # Check Kafka logs
docker-compose -f compose.yml up -d kafka-broker  # Restart
```

---

## Useful Docker Commands

```bash
# View all containers
docker-compose -f compose.yml ps

# View container logs
docker logs port-db          # PostgreSQL logs
docker logs port-kafka       # Kafka logs

# Access PostgreSQL
docker exec -it port-db psql -U admin -d logistics_db

# View data volumes
docker volume ls

# Stop all services
docker-compose -f compose.yml down

# Remove everything (fresh start)
docker-compose -f compose.yml down -v

# View network
docker network ls
docker network inspect maritime-port-infra
```

---

## Next Steps

1. ✅ Start Docker Compose
2. ✅ Verify database connection
3. Create Security Configuration (SecurityConfig.java, JwtAuthenticationFilter.java)
4. Add Exception handling filters
5. Create Kafka event producers/consumers
6. Add database migration scripts (Flyway)
7. Set up monitoring with Prometheus/Grafana
