# `exception/` folder — `GlobalExceptionHandler`, `ResourceNotFoundException`, `UnauthorizedActionException`

## What this folder is for
Instead of writing `try/catch` blocks in every single controller method, this folder has **one central place** that catches errors from anywhere in the app and turns them into clean JSON error responses.

## Files here
| File | Job |
|---|---|
| `ResourceNotFoundException.java` | Thrown when something (Expense/Category/User) isn't found by id |
| `UnauthorizedActionException.java` | Thrown when a user tries to touch someone else's data |
| `GlobalExceptionHandler.java` | Catches exceptions thrown ANYWHERE in the app and converts them to proper HTTP error responses |

## Annotations used

| Annotation | Why we use it |
|---|---|
| `@RestControllerAdvice` | Tells Spring: "This class watches over ALL controllers in the app — if any of them throws an exception, send it here instead of crashing" |
| `@ExceptionHandler(SomeException.class)` | Tells Spring: "If a `SomeException` shows up anywhere, run THIS specific method to build the response" |

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String,Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }
    // ...more handlers for other exception types
}
```

## What Spring does automatically here

1. Any custom exception (`ResourceNotFoundException`, `UnauthorizedActionException`) is just a plain Java class extending `RuntimeException` — nothing special about them on their own.
2. The magic is in `GlobalExceptionHandler`. Because it's marked `@RestControllerAdvice`, Spring **wraps every controller method call in an invisible safety net**.
3. When our `service/` code does `throw new ResourceNotFoundException("...")`, normally that would crash the request with an ugly generic error page.
4. Instead, Spring **automatically catches it mid-flight**, looks at the exception type, finds the matching `@ExceptionHandler` method here, and runs that instead — producing a clean JSON response with the right HTTP status code (404, 403, 400, 500).
5. We never write a single `try/catch` inside `ExpenseController` or `ExpenseService` for this — it's fully automatic once this class exists.

**Simple analogy:** This is like a building-wide fire alarm system. Any room (controller/service) can trigger it (`throw new ...Exception`), and no matter which room it came from, the same central alarm system (`GlobalExceptionHandler`) handles it consistently — instead of each room needing its own separate fire extinguisher plan.

## How this folder connects to other folders
- `service/ExpenseService` and `service/AuthService` `throw` these exceptions when something goes wrong (not found, unauthorized, invalid input).
- `controller/` classes don't need any error-handling code themselves — this folder handles it for the whole app automatically.
- Also handles framework-thrown exceptions like `MethodArgumentNotValidException` (from failed `@Valid` checks in `payload/` DTOs).
