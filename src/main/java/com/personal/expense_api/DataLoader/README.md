# `dataLoader/` folder — `CategoryDataLoader.java`

## What this folder is for
This folder makes sure some **default data already exists** in the database the moment the app starts — so we don't have to manually insert starter categories (Food, Health, Travel, Shopping, Bills) every time.

## File here
| File | Job |
|---|---|
| `CategoryDataLoader.java` | Runs once at startup, checks if default categories exist, and creates any that are missing |

## Annotations & interface used

| Annotation / Interface | Why we use it |
|---|---|
| `@Component` | Tells Spring: "Treat this as a managed bean too, even though it's not a Controller/Service/Repository" — generic catch-all annotation |
| `implements CommandLineRunner` | A special Spring Boot interface — **any bean that implements this gets its `run()` method executed automatically, exactly once, right after the app finishes starting up** |

```java
@Component
public class CategoryDataLoader implements CommandLineRunner {
    @Override
    public void run(String... args) {
        // this runs automatically at startup
    }
}
```

## What Spring does automatically here

- Because of `@Component`, Spring builds this class as a bean at startup and auto-injects `CategoryRepository` into its constructor (again, no `new CategoryRepository()` written anywhere).
- Because of `implements CommandLineRunner`, Spring Boot **automatically calls `run()` for us** immediately after the ApplicationContext is fully built — we never call this method ourselves anywhere in the code.
- Inside, `categoryRepository.findByName(name).orElseGet(() -> categoryRepository.save(new Category(name, true)))` — checks the DB for each name; if not found (`Optional` is empty), it creates and saves a new one. This means it's **safe to restart the app many times** — it won't create duplicate categories.

**Simple analogy:** This is like a shop assistant who arrives before the store opens every morning and checks the shelves — if "Food" or "Travel" labels are missing, they put a new one up. Customers (other parts of the app) never see this happening, it's done before anyone walks in.

## How this folder connects to other folders
- Uses `repository/CategoryRepository` to check/save data.
- Uses `model/Category` entity to build new category rows.
- Runs automatically as part of the startup sequence described in `00-app-startup.md`.
