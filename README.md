# Job Portal Application

A Java desktop application that connects job seekers (Applicants) with employers (Companies). Companies can post job listings, manage applications, and search for candidates. Applicants can browse listings, save positions, and apply for jobs.

This project was built as part of the **Software Design Patterns** course at the Faculty of Engineering, Ain Shams University.

## Team Members

| Name | ID |
|---|---|
| Ahmed Mohamed Elmahdy | 2100723 |
| Omar Abdel Aal | 18P2998 |
| Youssef Omar | 21P0023 |
| Abdelrahman Mahmoud Agha | 20P6300 |
| Abdelrahman Aboel Nasr | 19P6517 |
| AbdulRahman AlSaeed Ahmed | 19P7808 |

**Presented to:** Dr. Walaa Khaled Ibn ElWalid, TA. Nourhan Khaled

## Design Patterns Implemented

- **Singleton** — `DataManager` provides a single, thread-safe, centralized point of access to all users and job data.
- **Decorator** — `FeaturedJobDecorator` and `UrgentJobDecorator` dynamically add features to job listings (combinable) without modifying the base `Job` class.
- **Factory** — `UserFactory` creates `Applicant` or `Company` objects based on a type string, centralizing user creation logic.
- **Observer** — `DataManager` (subject) notifies registered `DataListener` implementers (e.g., `DashboardFrame`) whenever job data changes, keeping the UI in sync.

## Project Structure

```
├── data/
│   ├── DataManager.java        # Singleton + Observer subject
│   └── DataListener.java       # Observer interface
├── decorator/
│   ├── JobDecorator.java       # Abstract decorator
│   ├── FeaturedJobDecorator.java
│   └── UrgentJobDecorator.java
├── model/
│   ├── User.java                # Abstract base (Factory product)
│   ├── Applicant.java
│   ├── Company.java
│   └── Job.java
├── util/
│   └── UserFactory.java        # Factory
├── ui/
│   ├── LoginFrame.java
│   └── DashboardFrame.java     # Concrete Observer
└── Main.java
```

## How It Works

1. **Login/Registration** — Users register as either an Applicant or a Company via `UserFactory.createUser()`.
2. **Job Posting** — Companies create job listings and can optionally mark them as Featured and/or Urgent using decorators.
3. **Data Management** — All users and jobs are stored and managed through the single `DataManager` instance.
4. **Live Updates** — Any change to jobs (add/update/delete) automatically triggers UI refreshes across all open views via the Observer pattern.

## Requirements

- Java (JDK 8 or later)
- A Java Swing–compatible environment for the UI

## Running the Application

```bash
javac Main.java
java Main
```

## Documentation

See the full project report (`SDPprojectReport.pdf`) for detailed pattern descriptions, UML class diagrams, and complete code walkthroughs.
