# MathPath: Dino Math Adventure — Design Notes

CS5004 Object-Oriented Design | Mengqi Yang  
Source reviewed: [public repository, main branch](https://github.com/maggiey77/CS5004-FinalProject), 2026-12-10. This is a design-review draft; verify against the final submission and add your own design rationale and original-work disclosure.

## 1. Scope and motivation
MathPath provides short, adaptive whole-number arithmetic practice for elementary learners. The dinosaur worlds represent five learner-selected difficulty levels. Each expedition contains ten questions, with a hint and a second attempt before a worked solution. The focus is Java domain logic and maintainability, not the browser artwork.

## 2. Architecture and responsibilities
- **Entry point:** `MathPathApp` creates a local JDK `HttpServer`, constructs the results repository and controller, and registers the request handler. The server binds to loopback (`127.0.0.1`).
- **Model:** `Quiz` manages question/attempt state and scoring; `DifficultyManager` encapsulates the downgrade rule; `QuestionGenerator` creates appropriate whole-number questions; `MathQuestion` computes answers, hints, and explanations. `Level` and `Operation` are enums; `Student` and `QuizResult` are records.
- **Controller:** `MathPathController` routes HTTP requests, coordinates sessions and model actions, and invokes persistence. It stores active sessions in a `Map<String, Session>` backed by a `HashMap`.
- **View:** `WebView` serves static HTML/CSS/JavaScript, provides HTTP response helpers, and escapes JSON strings. The browser renders the returned state; Java evaluates answers and scores. The controller also assembles JSON state, so the view separation is pragmatic, not absolute.
- **Persistence:** `StudentRepository` stores completed results in CSV; `ProgressRepository` saves unfinished quiz checkpoints in a versioned binary format. See `UML_Class_Diagram.png` for selected members and relationships. The diagram omits external JDK classes and some members for readability. Filled diamonds indicate owned collaborators; solid arrows indicate references; dashed arrows indicate dependencies.

## 3. Adaptive policy and feedback
Only a first attempt on each question changes the miss streak. Correct first attempts reset the streak; three consecutive first-attempt misses trigger a one-level reduction, then reset the streak. `Level.lower()` enforces the floor. A retry affects the feedback and rescued count, not the streak. `Quiz.newQuestion()` uses the adjusted difficulty for the next question. There is no automatic promotion. This is a deterministic rule, not machine learning.

Question generation uses seeded/injected `Random`, enum values, and level-specific limits. Addition stays within the level maximum, subtraction remains nonnegative, and division uses a product of integer factors to produce an exact quotient. If a topic becomes unavailable after a downgrade, `QuestionGenerator.next` selects an allowed operation.

## 4. OOD evidence (candidate inline annotations)
These are design concepts or similar principles under the rubric, not a claim that they match the exact numbering of the course's 22 rules. Use only comments you have verified and can explain. Add an appropriate Javadoc above the declaration rather than placing a line comment between existing Javadoc and that declaration.

| Principle | Java file / anchor | Evidence |
|---|---|---|
| Encapsulation | `model/DifficultyManager.java` — `private Level level;` | Private fields limit direct mutation. |
| Single responsibility | `model/DifficultyManager.java` — `public final class DifficultyManager` | A focused class implements the difficulty policy. |
| Composition | `model/Quiz.java` — `private final DifficultyManager difficulty;` | Quiz owns a generator and a difficulty manager. |
| Delegation | `model/Quiz.java` — `downgraded = difficulty.recordFirstAttempt(correct);` | Quiz calls the collaborator rather than reimplementing its policy. |
| Defensive programming | `model/Quiz.java` — `if (resolved \|\| finished())` | A resolved or finished quiz rejects additional answers. |
| Immutability | `model/MathQuestion.java` — `public record MathQuestion` | A record models immutable operands and operation. |
| Avoid duplication (DRY) | `model/MathQuestion.java` — `private String placeValueExplanation` | The shared helper handles both place-value explanations. |
| Appropriate data types | `model/Level.java` — `public enum Level` | Enums constrain the set of legal level values. |
| Input validation | `model/StudentRepository.java` — `public static String validateName` | Name normalization and validation are centralized before persistence. |
| Resource management | `model/ProgressRepository.java` — `try (var in = new DataInputStream` | Try-with-resources closes the input stream even on failure. |
| Constructor injection | `controller/MathPathController.java` — `public MathPathController(StudentRepository repository)` | A concrete repository is passed into the constructor. |
| Testability | `model/QuestionGenerator.java` — `public QuestionGenerator(Random random)` | Injected random input supports repeatable tests. |
| Separation of concerns | `controller/MathPathController.java` — `private final WebView view` | WebView is responsible for serving resources and sending HTTP responses. |
| Exception handling | `controller/MathPathController.java` — `catch (IllegalArgumentException \| IllegalStateException e)` | Input/state errors and I/O errors produce different HTTP status responses. |

## 5. SOLID review and trade-offs
- **SRP:** difficulty, question generation, and persistence are separated. The controller handles several HTTP/session/presentation tasks; extracting routing or response DTOs could reduce its responsibilities.
- **OCP:** new operations can be added through the enums and switches, but several existing methods must be updated; the current version is not fully open for extension. A question strategy interface would be a possible future improvement.
- **LSP/ISP:** no custom inheritance hierarchy or broad interface is needed by this small implementation. Do not claim an example of either principle without an actual subtype/interface contract.
- **DIP:** the results repository and Random are constructor supplied, but the controller depends on concrete classes and constructs its progress repository and view. This is partial decoupling, not full dependency inversion.

## 6. Data structures and persistence
- `Map<String, Session>`/`HashMap` associates a random session identifier with a current session; a map supports keyed lookup.
- `List<QuizResult>`/`ArrayList` represents the sequential history returned from the CSV repository.
- Enums constrain allowed operations and difficulty; records represent compact value objects. `StringBuilder` builds explanation text and escaped JSON.
- Completed results: `data/student_results.csv`. `StudentRepository.save` checks for an existing equal result before appending, so repeated save attempts can be idempotent for the same value.
- Checkpoints: `data/progress/`. The name is validated, normalized to lowercase, then hashed to a filename. The stored fields include quiz counters, difficulty streak, current question, retry/feedback state and completed-result date. The repository writes to a temporary file and attempts atomic replacement; it falls back to regular replacement if the file system does not support atomic moves.
- `MathPathController.finish` archives the result before clearing the progress record; failure is surfaced to the user and the checkpoint can be reopened.

## 7. Testing and code quality
Four public test files were verified in the repository: `DifficultyManagerTest` (3 test methods), `QuestionGeneratorTest` (1), `QuizTest` (2), and `StudentRepositoryTest` (2). This is eight visible test methods, not an assertion count or a coverage measurement. The learner reported the tests pass locally. No independent JUnit run was performed during this review. Existing tests exercise the downgrade threshold, no promotion, minimum level, reset, generated questions, hint/retry flow, scoring, result storage, and invalid names.

Remaining verification: run with coverage; add student-authored tests for checkpoint round trips, restart/resume, duplicate archive attempts, malformed checkpoint data, and HTTP errors, as appropriate. The standalone `ProgressRepositoryTest.java` was not retrievable in the inspected public source, so do not claim checkpoint unit coverage. Class-level Javadocs exist, but several public constructors and methods lack individual Javadoc; complete these and inspect the rubric's approximate two assertions per method guideline.

## 8. Limitations and future directions
Local explorer names are not authenticated accounts. CSV reads scan the file, so scaling to large histories is not a goal. The application uses a rule-based adaptation rather than a validated learner model. A future version could introduce repository interfaces, operation strategies, richer diagnostics, and authentication or a database if needed.

## 9. References and authorship
See `References.md`. Verify which sources were actually used in your own work. Add an accurate AI-use record (tool, version, dates, exact prompts) as required by the assignment, and resolve any code-line limit with the instructor before submission. Do not describe generated work as independently authored.
