# SCLFMS — Smart Campus Lost & Found Management System

A Java Swing desktop application implementing the SCLFMS project (Phase-III / implementation).
No external libraries or database server required — data is saved locally to a file
(`sclfms_data.dat`) using Java serialization, so it persists between runs.

## Project Structure

```
sclfms/
└── src/
    └── com/kiit/sclfms/
        ├── SCLFMSApp.java          (main entry point)
        ├── model/
        │   ├── Item.java           (lost/found item)
        │   └── User.java           (registered user)
        ├── store/
        │   └── DataStore.java      (in-memory data + save/load to file)
        └── ui/
            ├── LoginFrame.java
            ├── RegisterFrame.java
            ├── MainFrame.java      (user dashboard)
            └── AdminFrame.java     (admin dashboard)
```

## How to Build & Run — Command Line (javac/java)

You need a JDK installed (Java 11 or later is fine). Check with:
```
javac -version
```

1. Open a terminal and navigate into the `sclfms/src` folder:
   ```
   cd sclfms/src
   ```
2. Compile all source files:
   ```
   javac com/kiit/sclfms/*.java com/kiit/sclfms/model/*.java com/kiit/sclfms/store/*.java com/kiit/sclfms/ui/*.java
   ```
3. Run the application from the `src` folder:
   ```
   java com.kiit.sclfms.SCLFMSApp
   ```

A login window should appear.

## How to Build & Run — IntelliJ IDEA / Eclipse

1. Open IntelliJ/Eclipse → **File → New → Project from Existing Sources** (or **Import**).
2. Point it at the `sclfms` folder. Mark `src` as the **Sources Root** if it isn't detected
   automatically.
3. Locate `SCLFMSApp.java` (under `com.kiit.sclfms`), right-click it → **Run**.

## Default Login

| Role  | Username | Password  |
|-------|----------|-----------|
| Admin | admin    | admin123  |

Regular users register their own account from the login screen ("New user? Register").

## Walkthrough for Demo / Viva

1. **Register** a new student account, then log in.
2. Go to **Report Lost Item** or **Report Found Item** and submit a listing.
3. Go to **Search & Claim**, search for a found item, and click **Raise Claim on Selected Item**.
4. Log out, log back in as `admin` / `admin123`.
5. In **Pending Claims**, select the claim and click **Approve Claim** (or **Reject Claim**).
6. Once approved, select it again and click **Mark Resolved** to close the case.
7. **All Listings** tab shows every item in the system and lets the admin remove outdated listings.

## Notes

- Passwords are stored as SHA-256 hashes, not plain text (see `DataStore.hashPassword`).
- This satisfies FR1–FR13 from the Phase-II SRS document (user registration/login, report
  lost/found item, search & filter, raise/approve/reject claims, mark resolved, remove listing).
- Data persistence uses file-based Java serialization instead of a database, to keep the
  project self-contained for a classroom demo — this can be swapped for JDBC/MySQL later
  without changing the UI classes, since all data access goes through `DataStore`.
