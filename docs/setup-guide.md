# Setup guide

This guide starts CampusDesk on a Windows 10 or 11 computer. Part A needs no programming knowledge.
The first start downloads several hundred megabytes, so use a good internet connection.

If you read this file in Notepad, you see the sign ` around some words and lines. It only marks what you have to type.
Do not type the sign itself.

## Part A: start CampusDesk with Docker

### 1. Install Docker Desktop (skip this step if you have it)

1. Download Docker Desktop for Windows from https://www.docker.com/products/docker-desktop/ and install it with the
   recommended settings.
2. Restart the computer, even if you are not asked to.
3. Open Docker Desktop. Read and accept the terms if you agree with them. You can skip the sign-in.
4. Wait until **Engine running** is shown at the bottom left.

### 2. Get the program

The repository is private. Either ask the team for the ZIP file, or, if you have access, open
https://github.com/mehmetensardolgun/campusdesk, choose **Code**, then **Download ZIP**.
Right-click the ZIP file and choose **Extract All**.

### 3. Start it

1. Open the extracted folder. You are in the right place if you see the file `docker-compose.yml`.
2. Stay in this folder window (File Explorer, not the internet browser). Click the address bar at its top, where the name
   of the folder is shown, type `powershell` and press Enter. A blue or black window opens.
3. Type this line and press Enter:

   ```powershell
   docker compose up --build -d --wait
   ```

   The first start takes a few minutes. It is finished when the line starting with `PS` appears again.

### 4. Check that it runs

Open http://localhost:8080/health in a browser. You should see:

```
{"status":"UP","version":"1.0.0-SNAPSHOT"}
```

The version can differ. **CampusDesk is running.** The page for new tickets is at http://localhost:8080.

### 5. Stop it

| What you want | Command in the same window |
|---|---|
| Stop, keep the tickets | `docker compose down` |
| Start again | `docker compose up -d --wait` |
| Stop and delete all tickets | `docker compose down -v` |

### If something goes wrong

| What you see | What to do |
|---|---|
| The installation of Docker stops with `Virtual Machine Platform` ... `is not enabled` | Open the start menu, type `PowerShell`, right-click it and choose **Run as administrator**. Run `wsl --install --no-distribution`, restart the computer and start the installation of Docker again. |
| The browser says that the page `powershell` cannot be reached | You typed the word into the internet browser. Type it into the address bar of the folder window, see step 3. |
| `docker is not recognized` | Close the window and open a new one. If it stays, restart the computer. |
| `failed to connect to the docker API` | Open Docker Desktop and wait for **Engine running**. |
| Docker Desktop asks for a WSL update | Run `wsl --update` in PowerShell, then restart the computer. |
| `no configuration file provided` | You are in the wrong folder. Go to the one with `docker-compose.yml`. |
| `port is already allocated` | Another program uses port 8080. Run `$env:CAMPUSDESK_PORT="8081"`, repeat step 3 and open http://localhost:8081/health instead. |
| The page does not open | Run `docker compose ps`. The status must contain `healthy`. If not, send the output of `docker compose logs` to the team. |

## Part B: for developers

Needed: Git, JDK 21 and Maven 3.9 or newer.

1. Install Git and JDK 21. Unpack Maven, for example to `C:\maven`.
2. Set `JAVA_HOME` to the JDK 21 folder and add the `bin` folder of Maven to the `Path` of your user.
   Open a new PowerShell window afterwards; open windows do not see the change.
3. `mvn -version` must show **Java version: 21**, also if an older Java is installed.
4. Clone, build and test:

   ```powershell
   git clone https://github.com/mehmetensardolgun/campusdesk.git
   cd campusdesk
   mvn -B verify
   ```

   `Repository not found` means that your GitHub account has no access yet.
5. Run without Docker: `java -jar target\campusdesk.jar`

| Environment variable | Meaning | Default |
|---|---|---|
| `PORT` | Port of the program | 8080 |
| `DATA_DIR` | Folder of the ticket files | `data/tickets` |
| `CAMPUSDESK_PORT` | Port on your computer when Docker is used | 8080 |
| `CAMPUSDESK_VERSION` | Image version when Docker is used | `latest` |

## Go back to an earlier version

Example for version 0.9.0, which must exist on the computer already:

```powershell
$env:CAMPUSDESK_VERSION="0.9.0"
docker compose up -d --no-build --wait
```

The tickets are kept. The whole procedure can be rehearsed with
`powershell -ExecutionPolicy Bypass -File scripts\rollback-rehearsal.ps1`.
