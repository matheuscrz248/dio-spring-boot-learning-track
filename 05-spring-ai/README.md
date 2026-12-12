# Budgeting API with Spring AI (DIO Challenge)

This is my version of the **Spring AI** challenge from DIO.
It is based on module `05-spring-ai` of
[dio-spring-boot-learning-track](https://github.com/digitalinnovationone/dio-spring-boot-learning-track).

**My improvement:** validation of the data before a transaction is created.

---

## What the project does

A budgeting API that can create and list financial transactions.
It can be used in two ways:

1. **REST endpoints** to create and list transactions.
2. **Voice commands** that use AI:
   1. The client uploads an audio file.
   2. The audio is transcribed into text.
   3. The AI model chooses an application tool (a use case) with *Tool Calling*.
   4. The use case saves or lists transactions.
   5. The final answer is converted back to audio (MP3).

The most important idea of the project: the AI does not bypass the code.
It calls the **same use cases** that the REST endpoints call.

## Project structure

```
src/main/java/dio/budgeting
├── domain           # Transaction, Category, repository contract (business rules)
├── application      # Use cases (used by REST and by AI tool calling)
└── infrastructure   # HTTP controller, JPA entity and repository
```

---

## The improvement I implemented

### Validation when a transaction is created

Before my change, the API accepted anything. For example, a transaction with an
empty description or a negative amount could be saved.

Now the `Transaction` class checks the data when a **new** transaction is created:

| Field         | Rule                       | Error message                          |
|---------------|----------------------------|----------------------------------------|
| `description` | cannot be `null` or blank  | `Description is required`              |
| `amount`      | must be greater than zero  | `Amount must be greater than zero`     |
| `category`    | cannot be `null`           | `Category is required`                 |

If a rule is broken, an `IllegalArgumentException` is thrown and nothing is saved.

### Why I put it in the domain layer

- Business rules belong to the **domain**, not to the controller.
- Both the REST endpoint and the AI tool go through `PersistTransactionUseCase`,
  which creates the `Transaction`. So **one validation protects both paths**.

### Why only in one constructor

`Transaction` has two constructors:

- `Transaction(description, amount, category)`: used to **create** a new transaction.
  The validation is here.
- The Lombok `@AllArgsConstructor` (with `id`): used by `TransactionEntity.toDomain()`
  to **rebuild** a transaction that already exists in the database.
  It has no validation, so old data in the database can still be loaded.

> The `amount` is stored in **cents**, and all categories are expenses
> (`GROCERIES`, `PHARMA`, `AUTO`). That is why zero and negative values are invalid.

---

## Technologies

- Java 25
- Spring Boot 4.0.5
- Spring AI 2.0.0-M4 (ChatClient, Tool Calling, transcription and text-to-speech)
- Spring Data JPA + MySQL (started with Docker Compose)
- Gradle
- Lombok
- JUnit 5
- OpenAI models: `gpt-4o-mini`, `whisper-1`, `gpt-4o-mini-tts`

---

## How to test the improvement

You **do not need** an OpenAI key, Docker or a database for this.
The test is a plain JUnit test (no Spring context).

Requirement: **JDK 25** installed.

Linux / Mac:

```bash
./gradlew test --tests "dio.budgeting.domain.TransactionTest"
```

Windows (PowerShell):

```powershell
.\gradlew test --tests "dio.budgeting.domain.TransactionTest"
```

The test class is `src/test/java/dio/budgeting/domain/TransactionTest.java`
and has 6 tests:

| Test                           | What it checks                          |
|--------------------------------|-----------------------------------------|
| `shouldRejectBlankDescription` | description `"   "` is rejected         |
| `shouldRejectNullDescription`  | description `null` is rejected          |
| `shouldRejectZeroAmount`       | amount `0` is rejected                  |
| `shouldRejectNegativeAmount`   | amount `-5` is rejected                 |
| `shouldRejectNullCategory`     | category `null` is rejected             |
| `shouldAcceptValidTransaction` | a valid transaction is created          |

Result: **all 6 tests pass.**

### About `./gradlew test` (all tests)

I run only my test class on purpose. The full test suite also has
`BudgetingApplicationTests`, which starts the whole application. The application
expects `OPENAI_API_KEY` and the MySQL database from `compose.yml`.
The OpenAI integration tests (`*IT`) are skipped when the key is not set.

---

## How to run the full application

This part needs an OpenAI API key (paid) and Docker (for MySQL).

Linux / Mac:

```bash
export OPENAI_API_KEY="your_api_key_here"
./gradlew bootRun
```

Windows (PowerShell):

```powershell
$env:OPENAI_API_KEY="your_api_key_here"
.\gradlew bootRun
```

> Never commit your API key. Use an environment variable.

### Endpoints

| Method | Path                    | Description                                              |
|--------|-------------------------|----------------------------------------------------------|
| POST   | `/transactions`         | Create a transaction (JSON body)                         |
| GET    | `/transactions/{category}` | List transactions by category                         |
| POST   | `/transactions/ai`      | Send an audio file (`file`), receive an MP3 as answer    |

Example body for `POST /transactions` (the `amount` is in cents):

```json
{
  "description": "Supermarket",
  "category": "GROCERIES",
  "amount": 5000
}
```

---

## What I did not test

I want to be clear about the limits of my delivery:

- I did **not** run the full application (`bootRun`) and did **not** test the voice flow,
  because it needs a paid OpenAI key.
- I did **not** call the REST endpoints manually.
- I tested the validation with unit tests only.

## Next steps

- Return `400 Bad Request` for invalid input. The controller has no exception handler yet,
  so I expect Spring to answer with its default error (`500`). A `@RestControllerAdvice`
  handling `IllegalArgumentException` would fix this.
- Add unit tests for the use cases, using a fake repository.
- Add a new query, such as the total spent in a month.

---

## What I learned

- How the DDD layers work in practice: the **domain** holds the business rules,
  the **application** layer coordinates the use cases, and the **infrastructure**
  layer holds the technical details.
- That the AI calls the same use cases as the REST API, so a rule written once in the
  domain protects every entry point.
- Why a class can have two constructors: one to create new objects (with validation)
  and one to rebuild objects from the database.
- How to test a domain rule with a plain JUnit test, without starting Spring,
  a database or any paid service.
- How Gradle toolchains work: the project requires JDK 25, and I had to install it
  before the project could sync.

## Credits

Original project and course content by
[DIO](https://github.com/digitalinnovationone/dio-spring-boot-learning-track).