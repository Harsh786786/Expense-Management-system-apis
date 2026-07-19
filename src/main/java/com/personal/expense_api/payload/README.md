# `payload/` folder — Request/Response DTOs

## What this folder is for
This folder defines the **exact shape of JSON** that comes in from the client and goes back out — completely separate from the `model/` entities. This keeps the database structure private and lets us control exactly what a client can send/see.

## Files here
| File | Direction | Used by |
|---|---|---|
| `SignupRequest.java` | In (JSON → object) | `AuthController.signup()` |
| `LoginRequest.java` | In | `AuthController.login()` |
| `JwtResponse.java` | Out (object → JSON) | `AuthController.login()` response |
| `ExpenseRequest.java` | In | Create/update expense |
| `ExpenseResponse.java` | Out | All expense endpoints' response |

## Annotations used (Bean Validation)

| Annotation | Why we use it |
|---|---|
| `@NotBlank` | Field must not be null AND not just empty/whitespace |
| `@NotNull` | Field must not be null (used for numbers/dates where blank doesn't apply) |
| `@Email` | Must look like a valid email format |
| `@Size(min=, max=)` | String length must be within range |
| `@DecimalMin("0.01")` | Number must be at least this value |

These do nothing by themselves — they only activate when the controller method also has `@Valid` on the parameter.

## What Spring does automatically here

1. When a request hits a controller method with `@RequestBody SignupRequest req`, **Jackson** (a JSON library bundled with Spring Boot) automatically reads the raw JSON text and creates a `SignupRequest` object, matching JSON keys to field names.
2. If the method parameter is also marked `@Valid`, Spring then automatically checks every annotation on that object (`@NotBlank`, `@Email`...). If ANY rule fails, Spring stops immediately and throws `MethodArgumentNotValidException` — **our controller/service code never even runs**. This gets caught by `exception/GlobalExceptionHandler` and turned into a clean `400 Bad Request`.
3. On the way out, when a controller returns something like `ExpenseResponse`, Jackson automatically turns that Java object back into JSON text for the HTTP response — we never manually build JSON strings.

**Why we don't just reuse `model/` entities as request/response bodies:**
- A client should never be able to set `id`, `createdAt`, or someone else's `userId` directly — DTOs only expose the fields we choose.
- A response DTO can safely hide sensitive fields (like a hashed password) that the entity has.

**Simple analogy:** think of DTOs as a form at a bank counter — the form only has fields you're allowed to fill in (Request), and the receipt they hand back only shows the info you're allowed to see (Response). The bank's real internal ledger (`model/` entity) is never handed to you directly.

## How this folder connects to other folders
- `controller/` methods use these classes as `@RequestBody`/return types.
- `service/` classes read data out of Request DTOs to build `model/` entities, and build Response DTOs from `model/` entities before returning (e.g. `new ExpenseResponse(savedExpense)`).
- Validation failures are caught by `exception/GlobalExceptionHandler`.
