# Lab 5E: Elevator Pitch for Final Project

**Student:** Mengqi Yang  
**Course:** CS 5004 - Object-Oriented Design  
**Team:** Mengqi Yang (solo project)  
**Status:** MathPath selected as the main project idea; awaiting instructor approval

## Files in this folder

1. `Main_Pitch_MathPath.pptx` - One-slide pitch for the selected main idea.
2. `Alternate_Pitch_StudyTrack.pptx` - One-slide pitch for the required backup idea.
3. `README.md` - First class lists, pros and cons, and an early class diagram.

---

## Main Idea: MathPath - Adaptive Math Quiz

**One-sentence pitch:** MathPath is a Java quiz app that helps elementary students practice math at a level that fits their answers.

**Who will use it?** Elementary students who want short math practice.

### Main features

- Students choose addition, subtraction, or multiplication.
- The app gives one question at a time and checks the answer.
- The app moves to a harder level after three correct answers in a row.
- The app moves to an easier level after two wrong answers in a row.
- At the end, the app shows the score and the final level.

### First version and scope

- A **Java console application** for one student at a time.
- Three question types and three levels: Easy, Medium, Hard.
- Ten questions in one quiz.
- A simple rule changes difficulty. It does not use AI or an outside API.
- Use **JUnit 5** to test answer checking, scores, and difficulty changes.
- A graphical screen and saved progress across sessions are possible future features, not part of the first version.

### First-pass Java class list

| Class | Main job |
| --- | --- |
| `MathQuestion` (abstract) | Store the numbers and define how a math question works. |
| `AdditionQuestion` | Make and check addition questions. |
| `SubtractionQuestion` | Make and check subtraction questions. |
| `MultiplicationQuestion` | Make and check multiplication questions. |
| `Quiz` | Give questions and count correct answers. |
| `QuizResult` | Store the score and final level. |
| `DifficultyManager` | Choose Easy, Medium, or Hard based on recent answers. |
| `Student` | Store the student's name and quiz results for the current run. |
| `MathPathApp` | Start the program and handle console input and output. |

### Object-Oriented Design

- **Abstraction:** `MathQuestion` defines common question behavior.
- **Inheritance:** The three question types extend `MathQuestion`.
- **Polymorphism:** `Quiz` can use any kind of `MathQuestion`.
- **Encapsulation:** Each class keeps its data private and provides methods to use it.
- **Composition:** `Quiz` works with question objects and a `DifficultyManager`.

### Pros and Cons

| Pros | Cons / Challenges |
| --- | --- |
| Useful for math practice. | The difficulty rule must be clear and correct. |
| Shows several key OOP ideas. | Random questions need good number ranges. |
| Easy to test with JUnit. | The program must handle invalid user input. |
| A small first version is possible. | A full graphical app would take more time. |

### First-pass Class Diagram (optional)

This is an early design. Class names and relationships may change after feedback.

```mermaid
classDiagram
    class MathQuestion {
        <<abstract>>
        -int firstNumber
        -int secondNumber
        +getPrompt() String
        +isCorrect(int answer) boolean
    }
    class AdditionQuestion
    class SubtractionQuestion
    class MultiplicationQuestion
    class Quiz {
        -List~MathQuestion~ questions
        +run() QuizResult
    }
    class QuizResult {
        -int score
        -String finalLevel
    }
    class DifficultyManager {
        -String level
        +recordAnswer(boolean correct)
        +getLevel() String
    }
    class Student {
        -String name
    }

    MathQuestion <|-- AdditionQuestion
    MathQuestion <|-- SubtractionQuestion
    MathQuestion <|-- MultiplicationQuestion
    Quiz o-- MathQuestion
    Quiz *-- DifficultyManager
    Quiz --> QuizResult
    Student o-- QuizResult
```

### Short spoken pitch (about 30 seconds)

> My project idea is MathPath, a math quiz app for elementary students. The app gives short quizzes in addition, subtraction, and multiplication. It checks each answer and changes the difficulty based on how the student is doing. At the end, the student can see a score. I plan to build a Java console app with an abstract question class, different question types, and JUnit tests.

---

## Alternate Idea: StudyTrack - Assignment Tracker

**One-sentence pitch:** StudyTrack is a Java app that helps students organize homework and projects by course and due date.

**Who will use it?** Students who want a simple way to follow their schoolwork.

### Main features

- Add homework or a project with a title and due date.
- Put each task in a course.
- Mark a task as done.
- View unfinished tasks and sort them by due date.

### First version and scope

- A **Java console application** for one student.
- Store tasks while the program is open.
- Use Java's date classes to compare due dates.
- Use **JUnit 5** to test sorting, filtering, and task status.
- Saving tasks to a file can be added later.

### First-pass Java class list

| Class | Main job |
| --- | --- |
| `Assignment` (abstract) | Store a task title, due date, and done/not done status. |
| `Homework` | Represent a homework task. |
| `ProjectTask` | Represent a larger project task. |
| `Course` | Keep a course name and its assignments. |
| `Student` | Store the student's courses. |
| `AssignmentTracker` | Add, filter, complete, and sort assignments. |
| `StudyTrackApp` | Start the program and handle console input and output. |

### Object-Oriented Design

- **Abstraction and inheritance:** `Homework` and `ProjectTask` extend `Assignment`.
- **Composition:** A `Course` has assignments, and a `Student` has courses.
- **Encapsulation:** Class fields are private.
- **Polymorphism:** The tracker works with different types of `Assignment`.
- **Comparator:** The tracker can sort tasks by due date.

### Pros and Cons

| Pros | Cons / Challenges |
| --- | --- |
| Useful in everyday student life. | Dates and sorting need careful tests. |
| Clear Java classes and OOP design. | The program must handle wrong input. |
| Easy to show in a live demo. | Tasks are lost when the first version closes. |
| Possible to build alone. | A calendar or reminder feature would add work. |

### Short spoken pitch (about 30 seconds)

> My backup idea is StudyTrack, an assignment tracker for students. A student can add homework or projects, give them due dates, and group them by course. The app can list unfinished tasks in date order and mark tasks as done. I plan to build it in Java using assignment classes, course objects, and JUnit tests.

---

## Questions for the TA or Professor

1. Is the MathPath scope a good size for my solo CS 5004 final project?
2. Is a Java console app enough, or do you expect a graphical interface?
3. Is this first class design a good way to show object-oriented design?

**Note:** The final project idea needs approval in a brief Office Hours meeting. These ideas and class lists can change after feedback. The final software should be written mainly in Java and built primarily by one or two students.
