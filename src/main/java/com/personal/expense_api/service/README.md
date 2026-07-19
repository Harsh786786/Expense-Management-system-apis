# `service/` folder — `AuthService.java`, `ExpenseService.java`

## What this folder is for
This is where the **real business logic** lives — checking rules, deciding what's allowed, coordinating between repositories. Controllers just forward requests here; this layer does the actual thinking.

## Files here
| File | Job |
|---|---|
| `AuthService.java` | Registers new users (with hashed password), authenticates login attempts |
| `ExpenseService.java` | Create/read/update/delete expenses, and enforces "you can only touch your own expenses" |

## Annotations used

| Annotation | Why we use it |
|---|---|
| `@Service` | Tells Spring: "This is a business-logic bean, register it" — functionally similar to `@Component`, but the name makes the role clear to other developers |
| Constructor injection (no annotation needed) | Spring automatically supplies whatever beans the constructor asks for |

```java
@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ExpenseService(ExpenseRepository e, CategoryRepository c, UserRepository u) {
        this.expenseRepository = e;
        this.categoryRepository = c;
        this.userRepository = u;
    }
}
```

## What Spring does automatically here

1. At startup, Spring sees `@Service`, creates one instance of `ExpenseService`, and looks at its constructor's parameters (`ExpenseRepository`, `CategoryRepository`, `UserRepository`).
2. Spring finds the already-built repository beans (auto-generated behind the scenes, see `07-repository.md`) and **automatically passes them in** — this is called **Dependency Injection**. We never write `new ExpenseRepository()` ourselves.
3. When a controller calls `expenseService.createExpense(...)`, this is a completely normal Java method call — nothing magic happens here, all the "automatic" work already happened at startup (the wiring). The logic inside (checks, throws, mapping) is regular code we wrote by hand.
4. If this code does `throw new ResourceNotFoundException(...)`, Spring automatically routes that to `exception/GlobalExceptionHandler` (see `04-exception.md`) — the service method doesn't need a `try/catch`.

**Why business logic lives here and not in the controller:** keeps controllers thin (just handling HTTP), and lets the same business logic be reused/tested independently of any HTTP request.

**Simple analogy:** if the controller is the receptionist, the service layer is the actual doctor — it makes the real decisions (Is this allowed? Does this exist? Is this yours?) using tools handed to it (repositories) that were already prepared before the doctor even started their shift.

## How this folder connects to other folders
- Injected with `repository/` interfaces to read/write the DB.
- Receives `payload/` Request DTOs from controllers, and builds `payload/` Response DTOs to hand back.
- Builds/updates `model/` entities.
- Throws `exception/` custom exceptions when something is wrong.
- `AuthService` uses the `PasswordEncoder` bean built in `config/SecurityConfig`.
