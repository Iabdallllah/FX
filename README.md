# Gym Membership System (JavaFX + Oracle DB)

JavaFX desktop application built following the CS 207 / section style (`Sheet7_db.java`, `Sec6_db.java`, `SignInForm.java`).

## Project Structure

- `src/gym_system/dbConn.java`: Oracle JDBC connection helper (`DBConnection()`).
- `src/gym_system/Plan.java`: Model class for `PLANS`.
- `src/gym_system/Trainer.java`: Model class for `TRAINERS`.
- `src/gym_system/Member.java`: Model class for `MEMBERS`.
- `src/gym_system/MemberReport.java`: Model class for the Scene 7 `JOIN` report.
- `src/gym_system/GymSystem.java`: Main JavaFX `Application` containing all 7 Scenes.
- `database.sql`: Oracle SQL script creating `USERS`, `PLANS`, `TRAINERS`, `MEMBERS` and seed data.
- `lib/`: Contains JavaFX 11 jars **and `ojdbc11.jar` (already included and ready to use — 8 jars total)**.

---

## Database Setup (Oracle XE)

1. Open **SQL\*Plus** (or Oracle SQL Developer) as `SYSDBA` and create the `gym` user:
   ```sql
   CREATE USER gym IDENTIFIED BY 123;
   GRANT CONNECT, RESOURCE TO gym;
   ALTER USER gym QUOTA UNLIMITED ON USERS;
   ```
   *(If you prefer using an existing schema like `students/123`, update the connection string in `src/gym_system/dbConn.java`.)*
2. Connect as `gym/123@localhost:1521/XE` and run `database.sql` to create the 4 tables (`USERS`, `PLANS`, `TRAINERS`, `MEMBERS`) and insert sample records.

### Demo Login Accounts (from `database.sql`)

| Role RadioButton | Username | Password |
| :--- | :--- | :--- |
| **Admin** | `admin` | `123` |
| **Receptionist** | `rec` | `123` |

*(Make sure the selected `Admin` / `Receptionist` RadioButton on Scene 1 matches the account role.)*

---

## Quick Start on Windows

> **Note on Java & Library Compatibility:**
> - `lib/ojdbc11.jar` targets **JDK 11 or newer** (`class version 55`). If your lab uses **JDK 8** (e.g., NetBeans 8.2), use `ojdbc8.jar` instead.
> - The JavaFX jars currently in `lib/` are from Linux OpenJFX (no Windows `.dll` binaries). On Windows with JDK 11+, point `--module-path` (or `lib/`) to the Windows JavaFX SDK jars; on JDK 8, JavaFX is already bundled inside the JDK.

### Option A: Using VS Code (Windows)

1. Install **Extension Pack for Java** in VS Code and open the `GymMembershipSystem` folder.
2. Replace the JavaFX jars in `lib/` with the **Windows JavaFX SDK** `lib/*.jar` files (keep `lib/ojdbc11.jar` inside `lib/`).
3. Press **F5** (uses `.vscode/launch.json` with `gym_system.GymSystem`) or run from **Command Prompt / PowerShell**:
   ```bat
   cd GymMembershipSystem
   javac --module-path lib --add-modules javafx.controls,javafx.fxml -d bin src\gym_system\*.java
   java --module-path lib --add-modules javafx.controls,javafx.fxml -cp "bin;lib/*" gym_system.GymSystem
   ```

### Option B: Using NetBeans (Windows)

1. **With NetBeans 8.2 (JDK 8)**:
   - Create a new **JavaFX -> JavaFX Application** project (e.g. package `gym_system`).
   - Copy all `.java` files from `src/gym_system/` into the project's `src/gym_system/` folder and set `gym_system.GymSystem` as the Main Class.
   - Right-click **Libraries -> Add JAR/Folder** and add `ojdbc8.jar` (JDK 8 compatible).
   - Run the project (`F6`).
2. **With Apache NetBeans (JDK 11+)**:
   - Create a Java Application project, copy `src/gym_system/*.java`, add **Windows JavaFX SDK** jars + `lib/ojdbc11.jar` to **Libraries**, and set VM Options under **Project Properties -> Run**:
     ```text
     --module-path "PATH_TO_JAVAFX_SDK\lib" --add-modules javafx.controls,javafx.fxml
     ```
   - Run the project (`F6`).

---

## Compile & Run on Linux

`lib/ojdbc11.jar` is already included in `lib/` alongside the JavaFX 11 jars:

```bash
cd /home/abdallah/Abdallah/Uni/FX/GymMembershipSystem
javac --module-path lib --add-modules javafx.controls,javafx.fxml -d bin src/gym_system/*.java
java --module-path lib --add-modules javafx.controls,javafx.fxml -cp "bin:lib/*" gym_system.GymSystem
```
