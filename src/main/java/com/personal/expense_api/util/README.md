# `util/` folder — `JwtUtils.java`

## What this folder is for
A small toolbox of helper logic that doesn't fit neatly into controller/service/repository — here specifically, everything about **creating and reading JWT tokens**.

## File here
| File | Job |
|---|---|
| `JwtUtils.java` | Generates a JWT on login, validates a JWT on every request, extracts the email from a JWT |

## Annotations used

| Annotation | Why we use it |
|---|---|
| `@Component` | Registers this as a Spring bean so it can be injected wherever needed (`AuthController`, `AuthTokenFilter`) |
| `@Value("${jwt.secret}")` | Tells Spring: "Don't hardcode this value — pull it from `application.properties` at startup and inject it into this field automatically" |
| `@Value("${jwt.expirationMs}")` | Same idea, for how long a token stays valid |

```java
@Component
public class JwtUtils {
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expirationMs}")
    private long jwtExpirationMs;
}
```

## What Spring does automatically here

1. At startup, Spring reads `application.properties`, finds the keys `jwt.secret` and `jwt.expirationMs`, and **automatically fills in these two fields** the moment the bean is created — we never manually load the properties file ourselves.
2. Because it's `@Component`, this bean is ready to be injected into any constructor that asks for `JwtUtils` — used in `AuthController` (to generate a token after login) and `AuthTokenFilter` (to validate/decode a token on every request).
3. The actual token generation/validation logic (`Jwts.builder()...`, `Jwts.parserBuilder()...`) is regular code we wrote using the `jjwt` library — not automatic, just a normal helper method.

**Why keep the secret in `application.properties` instead of hardcoding it in this class:** so it can be swapped per environment (dev/test/prod) without touching Java code — though note this project currently has the actual secret committed in plain text (a known security gap to fix later).

**Simple analogy:** `@Value` is like Spring handing you a filled-in form before you even start work — instead of you having to go read a settings file yourself every time you need a value.

## How this folder connects to other folders
- Used by `controller/AuthController` to generate a token right after a successful login.
- Used by `security/AuthTokenFilter` to validate tokens and pull out the user's email on every incoming request.
- Reads its secret/expiry values from `application.properties` (configuration, not a Java folder, but worth knowing).
