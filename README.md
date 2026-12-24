# CloudQuest: AWS & Cloud Architecture Prep

## 1. Project Overview

CloudQuest is an Android educational quizzing application designed to help users develop their knowledge of Amazon Web Services (AWS), cloud computing and cloud architecture.

The application was developed for the IU International University of Applied Sciences course DLBCSEMSE02 – Mobile Software Engineering II.

**Selected Task:** 1.2 – Know It?! – Develop a quizzing app.

## 2. Application Features

- Three progressive learning tiers: Foundational, Associate and Professional.
- Scenario-based single-choice questions.
- Interactive matching questions.
- Immediate feedback with answer explanations.
- Automatic scoring and percentage calculation.
- An 80% passing threshold for tier progression.
- Achievement badges.
- High-score tracking.
- Persistent learning progress.
- Quiz retry functionality.
- Missed-question revision.
- Offline functionality.

## 3. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application development |
| XML | User interface design |
| Android Studio | Development environment |
| Gradle | Build automation |
| SharedPreferences | Local data persistence |
| JUnit | Local unit testing |
| AndroidX Test | Instrumented testing |
| Git | Version control |
| GitHub | Source code repository |

## 4. Software Architecture

CloudQuest follows a modular three-layer architecture that separates presentation, application logic and data management.

### Presentation Layer (ui)

- HomeActivity.java
- ScenarioQuizActivity.java
- SummaryActivity.java

### Application Logic Layer (logic and model)

- QuizManager.java
- ScoreManager.java
- ProgressManager.java
- Question.java

### Data Layer (data)

- QuestionRepository.java

This architecture supports maintainability, separation of concerns and isolated testing of application logic.

## 5. Application Workflow

1. Launch the CloudQuest application.
2. Select an available learning tier.
3. Complete single-choice and matching questions.
4. Receive immediate feedback and explanations.
5. View the quiz results and final score.
6. Unlock the next learning tier by achieving at least 80%.
7. Retry the quiz or revise incorrectly answered questions.

## 6. Project Structure

    CloudQuest/
    ├── app/
    │   ├── src/
    │   │   ├── main/
    │   │   │   ├── java/com/example/cloudquest/
    │   │   │   │   ├── data/
    │   │   │   │   ├── logic/
    │   │   │   │   ├── model/
    │   │   │   │   └── ui/
    │   │   │   ├── res/
    │   │   │   └── AndroidManifest.xml
    │   │   ├── test/
    │   │   └── androidTest/
    │   └── build.gradle.kts
    ├── gradle/
    ├── .gitignore
    ├── build.gradle.kts
    ├── gradle.properties
    ├── settings.gradle.kts
    └── README.md

## 7. Installation and Execution

### Prerequisites

- Android Studio
- Android SDK
- Compatible Android emulator or physical Android device
- Git

### Instructions

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Allow Gradle to synchronise the project dependencies.
4. Select an Android emulator or physical Android device.
5. Click Run to build and launch CloudQuest.

Access permission is required to clone the private repository.

## 8. Software Testing

The project includes local unit tests and Android instrumented tests to support software quality assurance.

### Local Unit Testing

- QuestionTest.java
- QuestionRepositoryTest.java
- QuizManagerTest.java
- ScoreManagerTest.java
- ExampleUnitTest.java

### Android Instrumented Testing

- ProgressManagerInstrumentedTest.java
- ScoreManagerInstrumentedTest.java
- ExampleInstrumentedTest.java

### Functional Testing

Functional testing covers application navigation, question interactions, scoring, tier progression, achievement badges and progress persistence.

## 9. Version Control

Git and GitHub are used to manage the application source code and maintain a record of project changes.

## 10. Academic Information

- Institution: IU International University of Applied Sciences
- Module: Mobile Software Engineering II
- Module Code: DLBCSEMSE02
- Selected Task: 1.2 – Know It?! – Develop a quizzing app
- Project Name: CloudQuest: AWS & Cloud Architecture Prep

This application was developed for academic and educational purposes.
