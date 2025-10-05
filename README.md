# FoodExpress — Microservices Project

Overview
- FoodExpress is a Spring Boot microservices app (Service Registry + auth, user, restaurant, menu, order, payment, delivery, etc.).
- Each service is a standalone Spring Boot app with its own `application.properties` and port.

Services (example folders)
- Service_Registry
- auth-service
- user-service
- restaurant-service
- menu-service
- order-service
- payment-service
- delivery-service
- (frontend / static assets if present)

Prerequisites
- Java 17+ (set JAVA_HOME)
- Maven 3.6+
- MySQL (or use H2 for local testing)
- (Optional) Docker / Docker Compose
- Windows PowerShell (commands below assume PowerShell / CMD)

Build (per-service)
- Open a terminal in the service folder and run:
  ```
  mvn clean package -DskipTests
  ```
- JARs are created under each service `target/`.

Build all (root)
- From project root:
  ```
  for /d %s in (*) do @if exist "%s\pom.xml" (pushd "%s" && mvn clean package -DskipTests && popd)
  ```
  (or use a PowerShell script / CI to build modules)

Run (recommended order)
1. Start Service Registry first:
   ```
   cd Service_Registry
   java -jar target/Service_Registry-0.0.1-SNAPSHOT.jar
   ```
2. Start each service one-by-one (example):
   ```
   cd auth-service
   java -jar target/auth-service-0.0.1-SNAPSHOT.jar
   ```
   Repeat for user-service, restaurant-service, menu-service, payment-service, delivery-service, order-service.
3. Verify each service registers with the registry (default Eureka port; check `application.properties`).

Common configuration
- Edit each service `src/main/resources/application.properties`:
  - spring.application.name
  - server.port
  - spring.datasource.url/username/password
  - eureka.client.service-url.defaultZone (point to Service_Registry)
  - spring.jpa.hibernate.ddl-auto (validate/update/create)

If DB connection fails
- Ensure MySQL is running and credentials match.
- For quick local testing, switch to H2 by replacing datasource properties with:
  ```
  spring.datasource.url=jdbc:h2:mem:testdb
  spring.datasource.driver-class-name=org.h2.Driver
  spring.datasource.username=sa
  spring.datasource.password=
  spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
  ```
- Or set `spring.jpa.hibernate.ddl-auto=update` only for dev.

Start-all script
- If you want a single script, create/fix `start-all-services.ps1` to start registry, wait, then start the rest. Ensure proper try/catch and matching braces.

Troubleshooting
- Check logs under each service console for stack traces.
- Common failure: DB auth error (check user/password), port conflicts, Eureka not reachable.
- Use `netstat -ano | findstr :<port>` on Windows to detect port conflicts.

Tips
- Use Postman to call endpoints once services are up.
- Add `.env` or externalized config for credentials; do not commit secrets.

License
- MIT (edit as needed)
