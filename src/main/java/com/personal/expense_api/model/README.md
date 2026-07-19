# `model/` folder — `User.java`, `Category.java`, `Expense.java`

## What this folder is for
These classes are the **direct mirror of database tables**. Every field here = a column in Postgres. This is what Hibernate (the ORM) uses to read/write real rows in the DB.

## Files here
| File | Maps to table |
|---|---|
| `User.java` | `users` |
| `Category.java` | `categories` |
| `Expense.java` | `expenses` |

## Annotations used

| Annotation | Why we use it |
|---|---|
| `@Entity` | Tells Hibernate: "This class represents a database table, manage it" |
| `@Table(name = "expenses")` | Tells Hibernate the exact table name to use |
| `@Id` | Marks which field is the primary key |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Tells Postgres to auto-generate this id (auto-increment) — we never set it manually |
| `@Column(nullable = false, unique = true, ...)` | Fine-tunes a column's rules (required, unique, max length, custom column name) |
| `@ManyToOne` | Tells Hibernate: "Many rows of this entity can point to ONE row of another entity" (many expenses → one user, many expenses → one category) |
| `@JoinColumn(name = "user_id")` | Tells Hibernate what to name the actual foreign-key column in the DB table |
| `@PrePersist` | Marks a method that should run automatically **right before a new row is inserted** |
| `@PreUpdate` | Marks a method that should run automatically **right before an existing row is updated** |

## What Spring/Hibernate does automatically here

- At startup, Hibernate scans every `@Entity` class and builds an internal map of "Java class ↔ DB table" and "Java field ↔ DB column".
- Because `spring.jpa.hibernate.ddl-auto=update`, Hibernate **automatically creates/updates the actual Postgres tables and columns** to match these classes — we never wrote a single `CREATE TABLE` SQL statement ourselves.
- When we call `.save(entity)` anywhere, Hibernate automatically builds the `INSERT`/`UPDATE` SQL.
- When we call `.findById(id)`, Hibernate automatically builds the `SELECT` (and `JOIN`s for `@ManyToOne` fields) and reconstructs a full Java object from the row(s).
- `@PrePersist`/`@PreUpdate` methods run **automatically** — we never call `onCreate()` or `onUpdate()` ourselves; Hibernate calls them right before the SQL runs.

**Foreign key note (important):** in Java, `Expense.user` is a full `User` object (for coding convenience). In the actual DB, the `expenses` table only has a plain number column `user_id` (the foreign key). Hibernate converts between these two forms automatically:
- **Saving:** Full `User` object → Hibernate takes just `.getId()` → stores that number in `user_id`.
- **Loading:** `user_id` number in DB → Hibernate runs a `JOIN` → rebuilds a full `User` object → attaches it back to `expense.user`.

**Simple analogy:** think of `@Entity` classes as blueprints, and Hibernate as the construction crew that reads the blueprint and builds/maintains the actual physical table in Postgres — we just design the blueprint, Hibernate does the building and the day-to-day paperwork (SQL).

## How this folder connects to other folders
- Used by `repository/` interfaces (`JpaRepository<Expense, Long>` etc.) as the type being stored/fetched.
- Used by `service/` classes to build new rows and read fields (`.getId()`, `.getUser()`...).
- Converted from/to `payload/` DTOs at the boundary — entities never go directly to/from the client as JSON.
