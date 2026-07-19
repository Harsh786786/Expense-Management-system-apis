# `controller/` folder — `AuthController.java`, `ExpenseController.java`

## What this folder is for
This is the **front door** of the app. Every HTTP request from Postman/frontend first lands here. Controllers don't do the "real work" (no business logic, no DB code) — they just receive requests, hand them to the `service/` layer, and send back the response.

## Files here
| File | Job |
|---|---|
| `AuthController.java` | Handles signup, login, "who am I" endpoints |
| `ExpenseController.java` | Handles create/read/update/delete for expenses |

## Annotations used

| Annotation | Why we use it |
|---|---|
| `@RestController` | Tells Spring: "This class handles HTTP requests, and whatever a method returns should be auto-converted to JSON" (combines `@Controller` + `@ResponseBody`) |
| `@RequestMapping("/api/auth")` | Sets a shared URL prefix for every method in this class |
| `@PostMapping("/signup")` | Maps `POST /api/auth/signup` → this method |
| `@GetMapping`, `@PutMapping`, `@DeleteMapping` | Same idea for GET/PUT/DELETE HTTP verbs |
| `@RequestBody` | Tells Spring: "Take the raw JSON text from the request → auto-convert it into a Java object (`SignupRequest`, `ExpenseRequest`, etc.)" — this conversion is done automatically by a library called Jackson |
| `@Valid` | Tells Spring: "Before running my method body, check this object against its validation rules (`@NotBlank`, `@Email`...) — if anything fails, stop and throw an error automatically" |
| `@PathVariable` | Reads a value straight out of the URL, e.g. `{id}` in `/api/expenses/{id}` → auto-converted to `Long id` |

## What Spring does automatically here

1. At startup, `@ComponentScan` finds these classes (because of `@RestController`) and creates one instance (bean) of each.
2. Spring auto-injects whatever the constructor asks for — e.g. `AuthController(AuthService authService, JwtUtils jwtUtils)` — Spring already built `AuthService` and `JwtUtils` beans elsewhere and hands them over. **We never write `new AuthService()` ourselves.**
3. When a real HTTP request comes in, Spring's web engine (DispatcherServlet) automatically matches the URL + HTTP verb to the right method using `@RequestMapping`/`@PostMapping`/etc — we never write manual "if url == ... " routing code.
4. Before the method body runs, Spring auto-converts JSON → Java object (`@RequestBody`) and auto-validates it (`@Valid`). If validation fails, our method **never even runs** — Spring throws the error itself.
5. Whatever object the method returns gets auto-converted back into JSON for the response.

**Simple analogy:** Controllers are like receptionists at a hospital — they don't do surgery (business logic) themselves. They just take your form (request), check it's filled correctly (`@Valid`), and pass it to the right doctor (`service/`), then hand you back the doctor's report (response).

## How this folder connects to other folders
- Calls methods on `service/AuthService` and `service/ExpenseService` — controllers never touch `repository/` or the database directly.
- Uses DTOs from `payload/` (`SignupRequest`, `LoginRequest`, `ExpenseRequest`, `ExpenseResponse`, `JwtResponse`) as the shape of data coming in/going out.
- Reads the logged-in user's identity via `SecurityContextHolder`, which was populated earlier by `security/AuthTokenFilter`.
- If a `service/` method throws an exception (like `ResourceNotFoundException`), the controller doesn't handle it — `exception/GlobalExceptionHandler` catches it automatically.
