 ### 1. How to run the project

 
 **Configure PostgreSQL credentials**
   - Open `src/main/resources/application.properties` and update the datasource URL, username, and password to match your local PostgreSQL setup:
     ```properties
     spring.application.name=linkvault

     # PostgreSQL Configuration
     spring.datasource.url=jdbc:postgresql://localhost:5432/linkvault
     spring.datasource.username=postgres
     spring.datasource.password=postgres

     # JPA / Hibernate Configuration
     spring.jpa.hibernate.ddl-auto=update
     spring.jpa.show-sql=true
     ```

---

### 2. How to run the project

### Using the terminal

Run the following commands from the `linkvault-starter` root directory:

```bash
# Check Java version
java -version

# Check Maven version
mvn -version

# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

> **Note (Windows):** Use `mvnw.cmd` instead of `./mvnw`.


