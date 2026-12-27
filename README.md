# YKS Adaptive Study Planning and Management System

CSE 305 Software Engineering - Term Project (UP Construction Phase / HW04)

## Team Members
- **Furkan AKCA** (231805059) - Repository Owner
- **Mert YILMAZKARA** (231805053)
- **Eralp IZCI** (231805040)

## Technology Stack
- **Language:** Java (Compiler target 17, verified on Oracle JDK 25)
- **Build Tool:** Apache Maven 3.10.3
- **Testing & Coverage:** JUnit Jupiter 5.10.2, JaCoCo 0.8.16
- **PDF Export:** OpenPDF 1.3.39

## Package Structure
- `com.adu.yksplanner.model` - Core domain entities and enumerations (`Student`, `Topic`, `TopicBacklog`, `StudySchedule`, `StudyBlock`, `ScheduleTemplate`, `TemplateSlot`, `PomodoroSession`, `MockExamResult`, enums)
- `com.adu.yksplanner.strategy` - GoF Strategy implementations for Smart Recovery (`ReschedulingStrategy`, `EarliestSlotReschedulingStrategy`, `LoadBalancedReschedulingStrategy`)
- `com.adu.yksplanner.observer` - GoF Observer notification mechanism (`StudyEventObserver`, `NotificationService`)
- `com.adu.yksplanner.controller` - GRASP Controller facade (`StudyPlannerController`) and weekly PDF export

## Build, Test & Coverage
Run command: `mvn clean verify`
- **Unit & Integration Tests:** 35 / 35 passing across 6 JUnit 5 test classes
- **JaCoCo Coverage Report:** `target/site/jacoco/index.html`
- **Overall Coverage:** 89% instructions (276 of 2,567 missed), 70% branches (111 of 378 missed), 88.2% lines (75 of 634 missed), 85.0% methods (21 of 140 missed), 100% classes (18 / 18)

## Git Workflow
- `main`: Final release branch merged from `develop` via Pull Request
- `develop`: Active integration branch receiving completed feature branches
- `feature/*`: Dedicated branches (`feature/project-setup`, `feature/core-model`, `feature/patterns-and-controller`) developed using TDD Red-Green commit cycles