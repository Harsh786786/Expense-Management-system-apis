# Root folder — `ExpenseApiApplication.java` + `HealthController.java`

This is the **starting point** of the whole project. Everything else gets triggered because of this one file.

## Files here
| File | Job |
|---|---|
| `ExpenseApiApplication.java` | The "power button" — starting this class boots the entire app |
| `HealthController.java` | A tiny endpoint (`/health`) to check "is the server alive?" |

## Annotation used: `@SpringBootApplication`

```java
@SpringBootApplication
public class ExpenseApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExpenseApiApplication.class, args);
    }
}
```

`@SpringBootApplication` is actually **3 annotations combined into 1**:
| Real annotation | What it does |
|---|---|
| `@Configuration` | "This class can define beans/settings" |
| `@EnableAutoConfiguration` | "Spring, look at what libraries I added (Postgres driver, Security, Web...) and auto-setup the matching features for me" |
| `@ComponentScan` | "Scan this package and every folder inside it, and register any class marked `@Component`, `@Service`, `@Repository`, `@RestController`, `@Configuration`" |

## What Spring does automatically — BEFORE anything else runs

When you run this class, Spring does all this **before your code touches a single request**:

1. **Component Scan** — walks through `config/`, `controller/`, `dataLoader/`, `exception/`, `model/`... folders looking for special annotations.
2. **Bean creation** — every class marked `@Service`, `@Repository`, `@Component`, `@RestController`, `@Configuration` gets turned into an **object Spring manages** (called a "Bean"), and stored in a big internal box called the **ApplicationContext**.
3. **Dependency wiring (auto-injection)** — if a class's constructor needs another bean (e.g. `ExpenseService` needs `ExpenseRepository`), Spring automatically finds the matching bean in that box and hands it over. This is why we never write `new ExpenseRepository()` anywhere — Spring already built it and injects it.
4. **Auto-configuration** — because `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, and `spring-boot-starter-security` are in the project, Spring automatically:
   - Starts an embedded Tomcat server (so we never wrote server code ourselves)
   - Connects to Postgres using `application.properties`
   - Builds Hibernate's ORM engine
   - Wires up Spring Security's filter chain
5. **`CommandLineRunner` beans run** — any bean implementing `CommandLineRunner` (our `CategoryDataLoader`) runs its `run()` method right after the app context is fully ready, but before it starts accepting real traffic.
6. Only **after all of this**, the embedded server starts listening on port 8080 and can accept real requests.

**Simple way to think about it:** Starting `ExpenseApiApplication` is like turning on a factory — Spring first walks every room (folder), builds every machine (bean), connects every machine to the machines it needs (dependency injection), and only then opens the factory gate for customers (HTTP requests).

## How this connects to other folders
- Triggers `@ComponentScan` → discovers every bean in `controller/`, `service/`, `repository/`, `config/`, `security/`, `dataLoader/`, `exception/`, `util/`.
- `config/SecurityConfig` beans are built during this startup, wiring in `security/AuthTokenFilter`.
- `dataLoader/CategoryDataLoader` runs automatically right after startup completes.
