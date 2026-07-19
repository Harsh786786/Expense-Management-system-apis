# `security/` folder — `AuthTokenFilter.java`

## What this folder is for
This is the piece that runs on **every single incoming request** and checks: "does this request have a valid JWT token? If yes, who is it?" It's what makes the app know "who's logged in" without using traditional sessions/cookies.

## File here
| File | Job |
|---|---|
| `AuthTokenFilter.java` | Reads the `Authorization` header, validates the JWT, and marks the user as "logged in" for this one request |

## Annotations / class used

| Piece | Why we use it |
|---|---|
| `@Component` | Registers this as a Spring bean so it can be injected into `config/SecurityConfig` and receive its own dependency (`JwtUtils`) |
| `extends OncePerRequestFilter` | A Spring Security base class that guarantees this filter's logic runs **exactly once per incoming request**, automatically, before it reaches any controller |
| `SecurityContextHolder` | A special "sticky note holder" Spring Security provides — whatever we put in it during this request is available to controllers/services for the rest of that same request only |

```java
@Component
public class AuthTokenFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) {
        // read header, validate token, set SecurityContextHolder
        filterChain.doFilter(request, response); // pass request onward
    }
}
```

## What Spring does automatically here

1. This filter was registered in `config/SecurityConfig` via `.addFilterBefore(authTokenFilter, ...)`.
2. Because of that, **Spring Security automatically runs `doFilterInternal()` on every incoming HTTP request** — we never call this method ourselves anywhere.
3. Inside, we manually read the `Authorization: Bearer <token>` header, use `util/JwtUtils` to validate + decode it, and if valid, build an `Authentication` object with just the user's email and store it in `SecurityContextHolder`.
4. `filterChain.doFilter(request, response)` tells Spring: "I'm done, let the request continue to the next filter, and eventually the controller."
5. Later, in `controller/`, calling `SecurityContextHolder.getContext().getAuthentication().getName()` reads back the email we stored here — **this only works because this filter already ran automatically before the controller was reached**.

**Simple analogy:** this filter is like a security guard checking ID badges at the entrance of every single room in a building, every single time someone walks through a door — instead of checking once at the building's main entrance (like traditional login sessions do). The badge (JWT) itself is what proves identity, not a stored guest list.

## How this folder connects to other folders
- Registered inside `config/SecurityConfig`.
- Uses `util/JwtUtils` to validate/decode the token.
- The identity it sets in `SecurityContextHolder` is later read by `controller/` classes and passed down into `service/` classes.
