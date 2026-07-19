# `config/` folder — `SecurityConfig.java`

## What this folder is for
This is where we **set up the rules** for the whole app — right now, just security rules (who can access what, how passwords are hashed, how login works). Think of it as the "settings menu" of the app.

## File here
| File | Job |
|---|---|
| `SecurityConfig.java` | Defines password hashing rule + which URLs are public/private + plugs in our JWT filter |

## Annotations & pieces used

| Annotation / Method | Why we use it |
|---|---|
| `@Configuration` | Tells Spring: "This class defines beans/settings, scan it and run its `@Bean` methods at startup" |
| `@Bean` | Tells Spring: "Run this method once, and store whatever it returns as a managed object (Bean) that other classes can request" |
| `PasswordEncoder passwordEncoder()` | Returns a `BCryptPasswordEncoder` — a Bean any class can now ask for (e.g. `AuthService` uses it to hash/check passwords) |
| `SecurityFilterChain securityFilterChain(...)` | Builds the actual security rulebook Spring Security will use on every request |
| `.csrf(csrf -> csrf.disable())` | Turns off CSRF protection (only needed for browser cookie-based apps, not JWT APIs) |
| `.authorizeHttpRequests(...)` | Defines which URLs are open to everyone (`/api/auth/signup`, `/api/auth/login`, `/health`) vs which need a valid token (`anyRequest().authenticated()`) |
| `.sessionManagement(... STATELESS)` | Tells Spring: "Don't remember users between requests using sessions — every request must prove itself with a JWT" |
| `.addFilterBefore(authTokenFilter, ...)` | Plugs our custom `AuthTokenFilter` (from `security/` folder) into Spring's security pipeline, running it before the built-in login filter |

## What Spring does automatically here

- As soon as the app starts, Spring sees `@Configuration` and runs every `@Bean` method **immediately**, before any request comes in.
- The returned `PasswordEncoder` and `SecurityFilterChain` are stored in Spring's bean box (ApplicationContext) — from now on, **every single incoming HTTP request automatically passes through this `SecurityFilterChain` first**, without us writing that plumbing anywhere else.
- We never manually call this class — Spring Security's engine calls it behind the scenes for every request.

**Simple analogy:** `SecurityConfig` is like the rulebook posted at a building's entrance — the security guard (Spring Security engine) reads it once, then applies it automatically to every visitor (request) that walks in, forever, without you standing there repeating the rules each time.

## How this folder connects to other folders
- Uses `security/AuthTokenFilter` (plugs it into the chain).
- The `PasswordEncoder` bean defined here is injected into `service/AuthService` (used for hashing signup passwords + checking login passwords).
- The URL rules here decide whether `controller/` endpoints need a valid JWT or not.
