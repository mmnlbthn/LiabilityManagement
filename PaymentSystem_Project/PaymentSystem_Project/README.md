# University Membership Payment System

Console app (Java) for paying and approving student membership liabilities.

## Folder layout

```
PaymentSystem_Project/
├── src/
│   ├── app/       PaymentSystemApp.java      <- main()
│   ├── enums/     PaymentStatus.java, ProgramType.java
│   ├── model/     Liability, PaymentRecord, UniversityUser, Student, Faculty, Section, Program
│   └── service/   PaymentSystem.java, DeadlineReminder.java
├── run.bat        (Windows)
└── run.sh         (Mac / Linux)
```

## Run in VS Code

1. Install the "Extension Pack for Java" (Microsoft).
2. File > Open Folder > select `PaymentSystem_Project`.
3. Open `src/app/PaymentSystemApp.java` and click **Run** above `main`.

## Run from a terminal

Windows: double-click `run.bat`  
Mac/Linux: `sh run.sh`

Or manually:

```
javac -encoding UTF-8 -d out src/enums/*.java src/model/*.java src/service/*.java src/app/*.java
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out app.PaymentSystemApp
```

## Logins

- Student: any ID from `BSU1001` to `BSU1040`
- Faculty password: `faculty123`
