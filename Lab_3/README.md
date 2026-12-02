# Lab 3

Tests:

1. **Add User** (`AddUserTest`)
2. **Search / Filter Users** (`SearchFilterUserTest`)
3. **Delete User** (`DeleteUserTest`)

## Requirements

- Java 17+
- Maven 3.8+
- Google Chrome installed

## How to run

```bash
mvn test
```
```bash
mvn test -Dselenium.headless=true
```

## Dependencies

```
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>

        <!-- Selenium WebDriver -->
        <dependency>
            <groupId>org.seleniumhq.selenium</groupId>
            <artifactId>selenium-java</artifactId>
            <version>${selenium.version}</version>
        </dependency>
        <dependency>
            <groupId>io.github.bonigarcia</groupId>
            <artifactId>webdrivermanager</artifactId>
            <version>${webdrivermanager.version}</version>
        </dependency>
    </dependencies>
```