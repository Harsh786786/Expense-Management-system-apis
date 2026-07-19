# `repository/` folder — `UserRepository`, `CategoryRepository`, `ExpenseRepository`

## What this folder is for
This is the **only** layer allowed to talk to the database directly. Each repository handles all DB reads/writes for one entity type. The interesting part: **we never write the actual implementation** — Spring builds it for us.

## Files here
| File | Manages table |
|---|---|
| `UserRepository.java` | `users` |
| `CategoryRepository.java` | `categories` |
| `ExpenseRepository.java` | `expenses` |

```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
```

Notice: **this is just an interface** — no `class ... implements ...`, no method body at all. Yet we call `.save()`, `.findById()`, `.findByEmail()` on it elsewhere and it just works.

## Annotations / mechanism used

| Piece | Why it works |
|---|---|
| `extends JpaRepository<User, Long>` | Instantly gives us `.save()`, `.findById()`, `.findAll()`, `.delete()`, and ~15 other ready-made methods, for free, with zero code written |
| `findByEmail(String email)` — a "derived query method" | Spring Data JPA **reads the method name itself** ("find by Email") and auto-generates the correct SQL (`SELECT * FROM users WHERE email = ?`) — just from naming it correctly |
| `Optional<User>` return type | Forces callers to handle "maybe not found" safely instead of risking a `NullPointerException` |

## What Spring does automatically here

1. At startup, Spring Data JPA scans every interface extending `JpaRepository` and **auto-generates a real class behind the scenes** that implements it (using a technique called a dynamic proxy) — this generated class is registered as a bean.
2. When another class asks for `UserRepository` in its constructor, Spring hands over this auto-generated implementation — we never write it, never see it, never even know its real class name.
3. For custom methods like `findByEmail`, Spring parses the method name word-by-word (`findBy` + `Email`) and builds the matching SQL/JPQL automatically — this only works if the method name exactly matches a real field name in the `model/` entity.

**Simple analogy:** it's like ordering food by just naming the dish ("findByEmail") — you never see or write the recipe (SQL), the kitchen (Spring Data JPA) already knows how to cook it just from the name, as long as you name it correctly.

## How this folder connects to other folders
- Works directly with `model/` entities (`User`, `Category`, `Expense`) — these define the table shape.
- Injected into `service/` classes (`AuthService`, `ExpenseService`) via constructor — services call these repositories to save/fetch data, they never write SQL themselves.
- Used once by `dataLoader/CategoryDataLoader` at startup to seed default categories.
