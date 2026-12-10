# MathPath: Dino Math Adventure

A browser-based adaptive arithmetic practice application for CS5004. The local Java backend uses the JDK's HTTP server; no database, Spring, Node, or web hosting is needed. The browser presents a responsive dinosaur-themed interface with original vector illustrations.

## Run in IntelliJ IDEA (Windows)
1. Extract the ZIP into your CS5004 folder. Keep the previous Swing MathPath project separately.
2. In IntelliJ, select File > Open, then choose the **MathPath-Dino** folder containing `pom.xml`. Open it as a new project and trust it. If IntelliJ asks whether to import Maven, choose Maven.
3. In File > Project Structure > Project, choose a **JDK 17 or 21**. If the Maven tool window shows a refresh icon, reload the Maven project.
4. Open `src/main/java/MathPathApp.java`. Click the green triangle beside `main`, then Run. In the Run window you should see `http://localhost:8080`.
5. Open Chrome and enter `http://localhost:8080`. Keep the IntelliJ program running while using the website. Stop it using the red stop button when done. If port 8080 is in use, add program argument `8081` in the IntelliJ Run Configuration and use `http://localhost:8081`.
6. To run JUnit tests, open the Maven tool window > Lifecycle > test, or right-click `src/test/java` and choose Run All Tests. Maven downloads JUnit on the first run (internet required for dependencies). Running the application itself only needs the JDK.

## Features and design
- Five difficulty levels: Brachiosaurus, Stegosaurus, Triceratops, Velociraptor, T. rex. All five are available to choose; correct answers never increase a level automatically.
- A quiz consists of ten whole-number questions. The available operations depend on the level. If a downgrade makes a chosen topic unavailable, the next question uses an allowed operation.
- First incorrect answer gives a hint (without revealing the answer) and a retry. Second incorrect answer gives a worked explanation and the answer. A correct retry is tracked separately.
- Difficulty decreases one level after three consecutive questions answered incorrectly on their first attempt. A first-attempt correct response resets the streak. A retry does not count as a new question and cannot undo a first-attempt miss. The change applies to the next question, with Level 1 as the floor. The final level is suggested as the next expedition starting point, but the learner can freely choose another level.
- After starting, every submitted answer and move to the next question is saved automatically. On this computer, enter the same explorer name and choose **Continue expedition** to resume the same question, hint or feedback, and difficulty streak. **Save & leave** returns to the start screen. One unfinished expedition per name is stored in `data/progress/` under the working directory. Completed quizzes are automatically saved to `data/student_results.csv` in the working directory. The exact absolute path is printed by IntelliJ and displayed in the Results and My journal screens. The file is created when the first quiz finishes. Students use names to retrieve local history (not authenticated accounts). The history shows first-attempt accuracy, number of completed quizzes, results and a chart. Unfinished expeditions appear on the start screen and enter the results history only after completion.

## MVC and Java concepts
- Model: `Level`, `Operation`, `MathQuestion`, `QuestionGenerator`, `DifficultyManager`, `Quiz`, `QuizResult`, `Student`, `StudentRepository`, `ProgressRepository`.
- View: `WebView` serves the HTML/CSS/JavaScript in `src/main/resources/web` and formats HTTP responses. The front end handles interactions and presentation only; answers, scoring, difficulty and storage are calculated in Java.
- Controller: `MathPathController` routes requests, manages sessions, updates the models and invokes the repository.
- Entry point: `MathPathApp` starts a loopback-only HTTP server. OOP, enums, encapsulation, collections, exceptions, file I/O, HTTP and unit testing.

## Demonstration checklist
1. Start a Level 3 quiz. Enter a wrong answer and confirm that the hint does not reveal the answer. Answer correctly on retry. Repeat for three consecutive questions and show the Level 2 notification and next question.
2. Answer multiple questions correctly and confirm the level stays fixed. Finish all ten. Show the saved status, first-try accuracy, retry count, and CSV location.
3. Open My journal, confirm the result, restart the app, re-enter the same name, and confirm the result persists.

This version is a standalone replacement web project, not a modification of the earlier Swing source. It runs locally, not as a publicly hosted website.
