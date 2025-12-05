# Installation Guide for China - J07 REST API Course

## 🇨🇳 特殊说明 / Special Instructions for China

Due to network restrictions in China, some standard installation methods may not work. This guide provides alternative solutions.

---

## Part 1: Maven Configuration (CRITICAL - Must Do First!)

Maven is essential for Spring Boot. Without proper configuration, you cannot download dependencies.

### Step 1: Create Maven Settings File

**Windows:** Create file at `C:\Users\<YourUsername>\.m2\settings.xml`

**Mac:** Create file at `/Users/<YourUsername>/.m2/settings.xml`

### Step 2: Add Aliyun Mirror

Copy this content into `settings.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0
          http://maven.apache.org/xsd/settings-1.0.0.xsd">

    <mirrors>
        <!-- Aliyun Mirror - Fastest in China -->
        <mirror>
            <id>aliyun-maven</id>
            <mirrorOf>central</mirrorOf>
            <name>Aliyun Maven</name>
            <url>https://maven.aliyun.com/repository/public</url>
        </mirror>
    </mirrors>
</settings>
```

### Step 3: Verify Configuration

```bash
# Test Maven can access repositories
mvn help:effective-settings
```

You should see the Aliyun mirror in the output.

---

## Part 2: Creating Your Spring Boot Project

### Why Do We Need Spring Initializr?

Spring Initializr is a **web-based tool that generates a ready-to-use Spring Boot project** for you. Instead of manually creating all files and configuration, it does it automatically.

### 🎯 What You Will Do (Step-by-Step)

#### Step 1: Open Spring Initializr

**Choose ONE of these websites:**

- **Option A (If VPN available):** https://start.spring.io
- **Option B:** https://start.gitee.io
- **Option C Recommended for China:** https://start.aliyun.com

All three work the same way - they generate Spring Boot projects for you.

#### Step 2: Configure Your Project

You will see a form with many options. **Fill it exactly like this:**

| Field            | What to Select        | Example Value             |
| ---------------- | --------------------- | ------------------------- |
| **Project**      | Maven                 | (Keep default)            |
| **Language**     | Java                  | (Keep default)            |
| **Spring Boot**  | 3.5.x (latest stable) | 3.5                       |
| **Group**        | Your reverse domain   | `com.yourname`            |
| **Artifact**     | Project name          | `student-api`             |
| **Name**         | Same as Artifact      | `student-api`             |
| **Package name** | Auto-generated        | `com.yourname.studentapi` |
| **Packaging**    | Jar                   | (Keep default)            |
| **Java**         | 21                    |                           |

**Explanation of Fields:**

- **Group:** Usually your company/organization name in reverse (like `com.google`, `com.alibaba`). For students, use `com.yourname` or `com.studentid`
- **Artifact:** The name of your project (no spaces, lowercase with dashes)
- **Package name:** Where your Java code will live (auto-generated from Group + Artifact)

#### Step 3: Add Dependencies

Click the **"ADD DEPENDENCIES"** button and search for these **4 dependencies**:

1. **Spring Web** - For creating REST APIs
2. **Spring Data JPA** - For database operations
3. **H2 Database** - For testing (in-memory database)
4. **Spring Boot Actuator** - For monitoring and health checks

**How to add them:**

- Click "ADD DEPENDENCIES" button (or "添加依赖" in Chinese version)
- Type "Spring Web" in the search box
- Click on "Spring Web" to add it
- Repeat for "Spring Data JPA", "H2 Database", and "Spring Boot Actuator"

You should see these 4 dependencies listed on the right side.

#### Step 4: Generate and Download

1. Click the **"GENERATE"** button (big button at the bottom - or "生成" in Chinese)
2. A `.zip` file will download to your computer
3. The file name will be: `student-api.zip` (or whatever you named it in Artifact field)

**Important:** This is a ZIP file containing your entire project!

#### Step 5: Extract and Open

**Windows:**

```bash
# Extract the zip file
# Right-click on student-api.zip → Extract All → Choose location (like Desktop or Documents)

# Open in VS Code
# 1. Open VS Code
# 2. File → Open Folder
# 3. Navigate to the extracted folder (student-api)
# 4. Click "Select Folder"
```

**Mac:**

```bash
# Extract the zip file
unzip ~/Downloads/student-api.zip -d ~/Desktop/

# Open in VS Code
# Option 1: From terminal
cd ~/Desktop/student-api
code .

# Option 2: From VS Code
# File → Open Folder → Navigate to ~/Desktop/student-api
```

**Linux:**

```bash
# Extract the zip file
unzip ~/Downloads/student-api.zip -d ~/projects/

# Open in VS Code
cd ~/projects/student-api
code .
```

#### Step 6: Verify Your Project Structure

After opening in VS Code, you should see this structure in the Explorer panel (left side - click the file icon if not visible):

```
student-api/
├── .mvn/                          ← Maven wrapper files
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/yourname/studentapi/
│   │   │       └── StudentApiApplication.java  ← Main application file
│   │   └── resources/
│   │       ├── application.properties          ← Configuration file
│   │       ├── static/                         ← For static files (HTML, CSS)
│   │       └── templates/                      ← For templates
│   └── test/
│       └── java/
│           └── com/yourname/studentapi/
│               └── StudentApiApplicationTests.java
├── .gitignore
├── mvnw                           ← Maven wrapper (Unix)
├── mvnw.cmd                       ← Maven wrapper (Windows)
├── pom.xml                        ← IMPORTANT: Maven configuration file
└── README.md
```

**Most Important Files:**

- `pom.xml` - Contains all your dependencies and project configuration
- `StudentApiApplication.java` - The main file that starts your application
- `application.properties` - Where you configure database, port, etc.

#### Step 7: Wait for Maven to Download Dependencies

**This is IMPORTANT - be patient!**

After opening your Spring Boot project in VS Code, Maven needs time to download all dependencies.

**What you'll see:**

In the **bottom-right corner** of VS Code:

```
⚙️ Importing Maven project...
```

Then:

```
📦 Downloading dependencies... (57%)
```

**How long does this take?**

- First time with Spring Boot: **5-15 minutes** (downloading Spring dependencies)
- Depends on internet speed
- This is NORMAL - Spring Boot has many dependencies!

**How to know it's finished:**

- ✅ No more status messages in bottom-right
- ✅ No downloading activity in terminal
- ✅ `pom.xml` file has no red squiggly lines
- ✅ Java files show proper syntax highlighting

**Note:** Java 21 is required for this course. All examples use Java 21.

#### Step 8: Run Your First Test

Once VS Code finishes loading the project and downloading dependencies, test if everything works:

**Open VS Code integrated terminal:**

- Menu: `Terminal → New Terminal`
- Or shortcut: `` Ctrl+` `` (backtick) (Windows/Linux) or `` Cmd+` `` (Mac)

```bash
# In VS Code terminal
mvn clean install

# If successful, you'll see:
# [INFO] BUILD SUCCESS
# [INFO] Total time: XX s

# Now run the application
mvn spring-boot:run
```

You should see output like:

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.2.5)

...
Started StudentApiApplication in 2.345 seconds
```

**Success!** 🎉 Your Spring Boot project is working!

**To stop the application:**

- Press `Ctrl + C` in the terminal

#### Step 9: Enable Actuator Endpoints (Important!)

Before you can use the `/actuator/health` endpoint, you need to enable it.

**Open:** `src/main/resources/application.properties`

**Add these lines:**

```properties
# Enable actuator endpoints for monitoring
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=always
```

**Save the file** and restart your application if it's running.

Now the health check endpoint will work!

---

### 🔴 Common Student Mistakes & Solutions

#### Mistake 1: "I clicked the link but nothing happened"

**Problem:** Student just opens the URL and waits

**Solution:** The link opens a **website with a form**. You need to:

1. Fill in all the fields (Group, Artifact, etc.)
2. Add the 3 dependencies
3. Click the GENERATE button
4. Download the ZIP file

#### Mistake 2: "I don't know what to put in Group/Artifact"

**Problem:** Fields are confusing

**Solution:** Use these exact values:

- **Group:** `com.studentid` (replace studentid with your student ID, like `com.20231001`)
- **Artifact:** `student-api`
- **Name:** `student-api`
- Leave other fields as default

#### Mistake 3: "I downloaded the zip but can't find it"

**Problem:** File downloaded but student doesn't know where

**Solution:**

- Check your **Downloads** folder (`C:\Users\YourName\Downloads` on Windows)
- Look for `student-api.zip`
- If you can't find it, download again and pay attention to the browser's download notification

#### Mistake 4: "VS Code shows red squiggly lines everywhere in Java files"

**Problem:** Maven hasn't finished downloading Spring Boot dependencies

**Solution:**

- Look at the bottom-right corner of VS Code
- Wait for "Importing Maven project..." to finish
- Wait for dependency download progress bar to complete
- Can take 5-15 minutes for Spring Boot!
- **DO NOT write code until this finishes**
- If stuck after 20 minutes, run: `mvn clean install -U` in terminal

#### Mistake 5: "Maven command doesn't work / command not found"

**Problem:** Maven not installed or not in PATH

**Solution:**

```bash
# Check if Maven is installed
mvn --version

# If not found, install Maven:
# Windows: choco install maven
# Mac: brew install maven
# Linux: sudo apt install maven

# Or use Maven wrapper (comes with project):
./mvnw clean install        # Mac/Linux
mvnw.cmd clean install      # Windows
```

#### Mistake 6: "Port 8080 already in use"

**Problem:** Another application is using port 8080

**Solution:** Add this to `src/main/resources/application.properties`:

```properties
server.port=8081
```

#### Mistake 7: "Build failure - dependencies not downloaded"

**Problem:** Maven not configured with Chinese mirror

**Solution:** Go back to **Part 1** and configure Aliyun mirror!

#### Mistake 8: "VS Code terminal doesn't recognize 'mvn' command"

**Problem:** Maven not in system PATH or terminal not reloaded

**Solution:**

1. Close and reopen VS Code terminal
2. Or restart VS Code completely
3. Verify Maven installed: `mvn --version`
4. If still not working, use Maven wrapper: `./mvnw` (Mac/Linux) or `mvnw.cmd` (Windows)

---

### 🎥 Visual Guide

**What the Spring Initializr website looks like:**

```
┌──────────────────────────────────────────────────────────┐
│  🍃 Spring Initializr                                    │
├──────────────────────────────────────────────────────────┤
│                                                          │
│  Project                                                 │
│   ⦿ Maven Project    ○ Gradle Project                   │
│                                                          │
│  Language                                                │
│   ⦿ Java    ○ Kotlin    ○ Groovy                        │
│                                                          │
│  Spring Boot                                             │
│   [3.2.5 (SNAPSHOT)] ▼                                   │
│                                                          │
│  Project Metadata                                        │
│   Group:        [com.yourname____________]               │
│   Artifact:     [student-api_____________]               │
│   Name:         [student-api_____________]               │
│   Description:  [Demo project...________]               │
│   Package name: [com.yourname.studentapi_]               │
│   Packaging:    [Jar ▼]                                  │
│   Java:         [21 ▼]                                   │
│                                                          │
│  Dependencies           [ADD DEPENDENCIES] ← Click here! │
│   ✓ Spring Web                                           │
│   ✓ Spring Data JPA                                      │
│   ✓ H2 Database                                          │
│   ✓ Spring Boot Actuator                                 │
│                                                          │
│                                                          │
│                    [GENERATE] ← Then click here!         │
│                                                          │
└──────────────────────────────────────────────────────────┘
```

**After clicking GENERATE:**

- Your browser downloads `student-api.zip`
- Check your Downloads folder
- Extract the ZIP file
- Open the folder in VS Code

---

### 📦 What's Inside the Downloaded Project?

The ZIP file contains a **complete Spring Boot project** with:

✅ All necessary configuration files
✅ Maven build configuration (pom.xml)
✅ Main application class
✅ Test files
✅ Directory structure for your code
✅ All 4 selected dependencies configured (Spring Web, Spring Data JPA, H2 Database, Spring Boot Actuator)

**You DON'T need to:**

- Create any files manually
- Add dependencies manually
- Configure Spring Boot manually

**You ONLY need to:**

- Extract the ZIP
- Open in VS Code
- Wait for Maven to download dependencies
- Start coding!

---

### Alternative: Download Pre-configured Project

**If the Spring Initializr website doesn't work for you:**

**Option 1:** Ask your instructor

- Check class WeChat group for shared project
- Check: `http://<class-server>/j07/student-api.zip`

**Option 2:** Download from class Gitee

```bash
# Clone pre-configured project
git clone https://gitee.com/<instructor>/student-api-template.git
cd student-api-template

# Open in VS Code
code .
```

**Option 3:** Ask a classmate who successfully generated the project to share their ZIP file with you

---

### 📋 Checkpoint - Verify Before Continuing

Before moving to Part 3, verify each step:

- [ ] **Downloaded** `student-api.zip` file (check Downloads folder)
- [ ] **Extracted** the zip file to a known location (Desktop, Documents, etc.)
- [ ] **Opened** project in VS Code (File → Open Folder → Select folder)
- [ ] **Can see** `pom.xml` file in project root (very important!)
- [ ] **Maven downloaded** all dependencies (progress bar finished)
- [ ] **No red underlines** in `StudentApiApplication.java`
- [ ] **Added actuator config** to `application.properties`
- [ ] **Run** `mvn clean install` → See "BUILD SUCCESS"
- [ ] **Run** `mvn spring-boot:run` → See "Started StudentApiApplication"
- [ ] **Can see** Spring Boot logo in terminal output

**If ALL items are checked ✅** → You're ready for J07 lab!

**If ANY item is NOT checked ❌** → **STOP and ask for help!**

Don't continue until your project builds and runs successfully. It's better to fix problems now than during the lab!

---

## Part 3: API Client Installation - REST Client Extension

### What is an API Client?

An API client is a tool that lets you **test your REST API** by sending HTTP requests (GET, POST, PUT, DELETE) and viewing responses. Think of it as a way to interact with your API without writing frontend code.

### Why REST Client Extension?

**REST Client** is the perfect API testing tool for VS Code because:

- ✅ **100% free** with no limitations (unlike Thunder Client)
- ✅ Fully integrated in VS Code - no separate window
- ✅ Simple text-based `.http` files
- ✅ **Git-friendly** - you can version control your API tests
- ✅ Share tests easily with classmates
- ✅ Lightweight and fast
- ✅ Perfect for learning REST APIs

### Installing REST Client Extension

**Step 1: Open Extensions in VS Code**

```
Method 1: Click the Extensions icon in left sidebar (looks like 4 squares)
Method 2: Press Ctrl+Shift+X (Windows/Linux) or Cmd+Shift+X (Mac)
Method 3: Menu → View → Extensions
```

**Step 2: Search for REST Client**

```
1. In the search box, type: "REST Client"
2. Look for "REST Client" by Huachao Mao
3. Click the "Install" button
4. Wait for installation to complete (a few seconds)
```

**Step 3: Verify Installation**

- You should see "REST Client" with a checkmark in your extensions list
- No restart needed - it works immediately!

### Creating Your First API Test File

**Step 1: Create a Test File**

In your `student-api` project, create a new file:

```
File → New File → Save As → "api-tests.http"
```

**Important:** The file extension MUST be `.http` for REST Client to recognize it!

**Step 2: Add Your First Request**

Copy this into `api-tests.http`:

```http
### Health Check
GET http://localhost:8080/actuator/health
```

**Step 3: Send the Request**

1. Make sure your Spring Boot app is running (`mvn spring-boot:run`)
2. In the `.http` file, you'll see **"Send Request"** appear above the GET line
3. Click **"Send Request"**
4. A response panel opens on the right showing:

```
HTTP/1.1 200 OK
Content-Type: application/json

{
  "status": "UP"
}
```

**Success!** 🎉 You just tested your first API endpoint!

### Complete Test File for J07 & J08 Labs

Here's a complete test file you can use for all your exercises:

**File: `api-tests.http`**

```http
### Variables (you can change these once, used everywhere)
@baseUrl = http://localhost:8080
@apiPath = /api/students

### ============================================
### J07 - Lab Exercises
### ============================================

### 1. Health Check - Verify Spring Boot is running
GET {{baseUrl}}/actuator/health

### 2. Get All Students (J07 Exercise 1)
GET {{baseUrl}}{{apiPath}}

### 3. Get Student by ID (J07 Exercise 2)
# Change the ID (1) to test different students
GET {{baseUrl}}{{apiPath}}/1

### 4. Create a New Student (J07 Exercise 3)
POST {{baseUrl}}{{apiPath}}
Content-Type: application/json

{
  "name": "Zhang Wei",
  "email": "zhang.wei@example.com",
  "major": "Computer Science"
}

### 5. Create Another Student
POST {{baseUrl}}{{apiPath}}
Content-Type: application/json

{
  "name": "Li Na",
  "email": "li.na@example.com",
  "major": "Data Science"
}

### 6. Create Third Student
POST {{baseUrl}}{{apiPath}}
Content-Type: application/json

{
  "name": "Wang Fang",
  "email": "wang.fang@example.com",
  "major": "Artificial Intelligence"
}

### ============================================
### J08 - Lab Exercises
### ============================================

### 7. Update Student (J08 Exercise 1)
# Updates student with ID 1
PUT {{baseUrl}}{{apiPath}}/1
Content-Type: application/json

{
  "name": "Zhang Wei",
  "email": "zhang.wei.updated@example.com",
  "major": "Software Engineering"
}

### 8. Delete Student (J08 Exercise 2)
# Deletes student with ID 1
DELETE {{baseUrl}}{{apiPath}}/1

### 9. Verify Deletion
# Should return 404 Not Found if student was deleted
GET {{baseUrl}}{{apiPath}}/1

### ============================================
### Advanced Testing
### ============================================

### 10. Test Error Handling - Invalid ID
GET {{baseUrl}}{{apiPath}}/999

### 11. Test Error Handling - Invalid Data
POST {{baseUrl}}{{apiPath}}
Content-Type: application/json

{
  "name": "",
  "email": "invalid-email",
  "major": ""
}

### 12. Get All Students After Operations
# Check final state of database
GET {{baseUrl}}{{apiPath}}
```

### How to Use REST Client

**Basic Workflow:**

1. **Start your Spring Boot application:**

   ```bash
   mvn spring-boot:run
   ```

2. **Open `api-tests.http` in VS Code**

3. **Click "Send Request"** above any HTTP request line

4. **View response** in the panel that opens on the right

5. **Test different scenarios** by modifying the requests

**Key Features:**

- `###` - Creates a separator/comment
- `@variable = value` - Define variables you can reuse
- `{{variable}}` - Use a variable in your request
- `Content-Type: application/json` - Required header for POST/PUT with JSON
- Empty line between headers and body - REQUIRED!

### Visual Example

```
┌─────────────────────────────────┬─────────────────────────────────┐
│  api-tests.http                 │  Response                       │
├─────────────────────────────────┼─────────────────────────────────┤
│                                 │                                 │
│  ### Get All Students           │  HTTP/1.1 200 OK                │
│  GET http://localhost:8080/...  │  Content-Type: application/json │
│       ↑                         │                                 │
│   "Send Request" appears here   │  [                              │
│                                 │    {                            │
│                                 │      "id": 1,                   │
│                                 │      "name": "Zhang Wei",       │
│                                 │      "email": "zhang@..."       │
│                                 │    }                            │
│                                 │  ]                              │
│                                 │                                 │
└─────────────────────────────────┴─────────────────────────────────┘
```

### REST Client Tips & Tricks

**Keyboard Shortcuts:**

- `Ctrl+Alt+R` (Windows/Linux) or `Cmd+Alt+R` (Mac) - Send request
- `Ctrl+Alt+C` (Windows/Linux) or `Cmd+Alt+C` (Mac) - Cancel request
- `Ctrl+Alt+K` (Windows/Linux) or `Cmd+Alt+K` (Mac) - Clear history

**Pro Tips:**

1. **Use variables** for URLs you use repeatedly
2. **Add comments** with `###` to organize your tests
3. **Save multiple `.http` files** for different features
4. **Commit `.http` files to Git** - share tests with team!
5. **Copy responses** easily from the response panel

**Response Features:**

- ✅ Syntax highlighting for JSON
- ✅ Status code displayed prominently
- ✅ Response time shown
- ✅ Headers visible
- ✅ Can save response to file
- ✅ Can copy response easily

### Troubleshooting REST Client

**Problem 1: "Send Request" doesn't appear**

**Solution:**

- Verify file extension is `.http` (not `.txt` or `.http.txt`)
- Verify REST Client extension is installed and enabled
- Reload VS Code window: `Ctrl+Shift+P` → "Developer: Reload Window"

**Problem 2: "Connection refused" error**

**Solution:**

- Make sure Spring Boot is running: `mvn spring-boot:run`
- Check if it's using correct port (default 8080)
- Verify URL in `.http` file matches your running app

**Problem 3: "404 Not Found" for /actuator/health**

**Solution:**

1. First, verify Spring Boot Actuator dependency is in `pom.xml`:

   ```xml
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-actuator</artifactId>
   </dependency>
   ```

2. If missing, add it and run `mvn clean install`

3. Add configuration to `src/main/resources/application.properties`:

   ```properties
   management.endpoints.web.exposure.include=health,info
   management.endpoint.health.show-details=always
   ```

4. Restart Spring Boot application

**Problem 4: Request hangs or takes too long**

**Solution:**

- Press `Ctrl+Alt+C` to cancel the request
- Check if Spring Boot crashed (look at terminal)
- Restart Spring Boot application

### Alternative Tools (If You Prefer)

If you really want a standalone application instead:

**Bruno Desktop** (Recommended standalone option):

- Website: https://www.usebruno.com/downloads
- Free, no limitations
- Similar to Postman
- Works well in China

**Chinese Alternatives:**

- **ApiPost**: https://www.apipost.cn/
- **ApiFox**: https://www.apifox.cn/

But for J07/J08 courses, **REST Client extension is perfect and recommended!**

---

## Part 4: Additional VS Code Configuration for Spring Boot

Since you already have VS Code, Java, and Maven working from previous projects, you only need to add **Spring Boot specific extensions** to make development easier.

### Recommended Extensions for Spring Boot

#### 1. Spring Boot Extension Pack - HIGHLY RECOMMENDED

This makes working with Spring Boot projects much easier.

**How to install:**

```
1. Open Extensions (Ctrl+Shift+X or Cmd+Shift+X)
2. Search: "Spring Boot Extension Pack"
3. Click Install (by VMware/Pivotal)
4. Reload VS Code if prompted
```

**What it includes:**

- Spring Boot Tools (syntax highlighting for application.properties)
- Spring Initializr Java Support (create projects from VS Code)
- Spring Boot Dashboard (start/stop apps from sidebar)

**Spring Boot Dashboard is very useful:**

- Shows all Spring Boot projects in your workspace
- Start/stop applications with one click
- View application logs
- Access: View → Open View → Spring Boot Dashboard

#### 2. REST Client - For API Testing

Already covered in Part 3! If you haven't installed it yet:

```
Extensions → Search "REST Client" → Install (by Huachao Mao)
```

### Complete Extension List for This Course

**Required:**

- ✅ Extension Pack for Java (you should already have this)
- ✅ Spring Boot Extension Pack
- ✅ REST Client

**Optional but helpful:**

- Language Support for Java (should be installed with Extension Pack)
- Debugger for Java (should be installed with Extension Pack)
- Maven for Java (should be installed with Extension Pack)

### VS Code Settings for Spring Boot

Create or update `.vscode/settings.json` in your project folder:

```json
{
  "java.configuration.updateBuildConfiguration": "automatic",
  "spring-boot.ls.problem.application-properties.enabled": true,
  "files.exclude": {
    "**/.classpath": true,
    "**/.project": true,
    "**/.settings": true,
    "**/.factorypath": true
  }
}
```

This helps VS Code work better with Spring Boot and hides unnecessary files.

### Useful VS Code Shortcuts for Spring Boot Development

| Shortcut       | Action                       |
| -------------- | ---------------------------- |
| `Ctrl+Space`   | Autocomplete (IntelliSense)  |
| `Ctrl+.`       | Quick fix / Show suggestions |
| `F12`          | Go to definition             |
| `Alt+Shift+F`  | Format code                  |
| `Ctrl+Shift+O` | Organize imports             |
| `F2`           | Rename variable/class        |
| `Ctrl+``       | Toggle terminal              |
| `Ctrl+Shift+P` | Command Palette              |
| `Ctrl+Alt+R`   | Send REST Client request     |

### Verify Your Setup Still Works

Quick check to make sure everything is ready:

```bash
# In VS Code terminal
java -version    # Should show Java 21
mvn --version    # Should show Maven version
```

If both commands work, you're ready! ✅

---

## Part 5: Testing Your Complete Setup

### Test 1: Maven Works Correctly

```bash
# Create test project
mvn archetype:generate -DgroupId=com.test -DartifactId=test-app \
  -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false

cd test-app
mvn clean install
```

**Expected output:**

```
[INFO] BUILD SUCCESS
[INFO] Total time: X.XXX s
```

If successful, Maven is configured correctly! ✅

### Test 2: Spring Boot Project Runs

```bash
# Open your student-api project in terminal
cd student-api

# Clean and build
mvn clean install

# Run application
mvn spring-boot:run
```

**Expected output:**

```
Started StudentApiApplication in X.XXX seconds (JVM running for Y.YYY)
```

Should start without errors. ✅

### Test 3: REST Client Extension Works

1. Keep Spring Boot application running (from Test 2)
2. Create file `test.http` in your project
3. Add this content:

```http
### Test Health Endpoint
GET http://localhost:8080/actuator/health
```

4. Click "Send Request" that appears above the GET line

**Expected response:**

```
HTTP/1.1 200 OK

{
  "status": "UP"
}
```

If you see this, REST Client is working! ✅

### Test 4: Complete Workflow Test

**Create a simple test scenario:**

1. **Start Spring Boot:**

   ```bash
   mvn spring-boot:run
   ```

2. **Create `quick-test.http`:**

   ```http
   ### Quick Test
   GET http://localhost:8080/actuator/health
   ```

3. **Send request** - Click "Send Request"

4. **Check response** - Should see `"status": "UP"`

**If all 4 tests pass ✅** → Your environment is 100% ready for J07 and J08!

---

## Common Issues & Solutions

### Issue 1: Maven "Connection Timeout"

**Cause:** Not using Aliyun mirror

**Solution:**

1. Verify `~/.m2/settings.xml` exists
2. Verify Aliyun URL is correct: `https://maven.aliyun.com/repository/public`
3. Try alternative mirrors if Aliyun doesn't work:

```xml
<!-- Huawei Cloud Mirror -->
<url>https://repo.huaweicloud.com/repository/maven/</url>

<!-- OR Tencent Cloud Mirror -->
<url>https://mirrors.cloud.tencent.com/nexus/repository/maven-public/</url>
```

### Issue 2: Cannot Download Spring Boot Template

**Solutions:**

1. Use Aliyun Start: https://start.aliyun.com
2. Use Gitee Start: https://start.gitee.io
3. Download from class server (ask instructor)
4. Ask a classmate to share their generated project

### Issue 3: REST Client "Send Request" Doesn't Appear

**Solutions:**

1. **Verify file extension is `.http`** (not `.txt`)
2. **Check REST Client is installed:**
   - Extensions → Search "REST Client"
   - Should show "Installed"
3. **Reload VS Code:**
   - `Ctrl+Shift+P` → "Developer: Reload Window"
4. **Verify content format:**
   ```http
   ### This is a comment
   GET http://localhost:8080/api
   ```
   (Note: HTTP method must be at start of line)

### Issue 4: "Port 8080 already in use"

**Cause:** Another application is using port 8080

**Solution:** Change port in `application.properties`:

```properties
server.port=8081
```

Then update your `.http` file URLs to use `http://localhost:8081`

### Issue 5: "Cannot resolve symbol" or Red Squiggly Lines Everywhere

**Cause:** Maven dependencies not fully downloaded for Spring Boot project

**Solution:**

1. Check bottom-right corner of VS Code for Maven activity
2. Wait for "Importing Maven project" to finish
3. Spring Boot has many dependencies - be patient! (5-15 minutes)
4. If stuck after 20 minutes, try:
   - Terminal: `mvn clean install -U` (force update)
   - Or Command Palette → "Java: Clean Java Language Server Workspace"
   - Then restart VS Code

### Issue 6: "java: error: release version 21 not supported"

**Cause:** Wrong Java version installed or VS Code using wrong Java version

**Solution:**

1. Check Java version: `java -version`
2. Should show version 21
3. If not, install Java 21:
   - Windows: `choco install openjdk21`
   - Mac: `brew install openjdk@21`
   - Linux: `sudo apt install openjdk-21-jdk`
4. Configure VS Code to use Java 21:
   - Command Palette → "Java: Configure Java Runtime"
   - Select JDK 21
5. Or add to settings.json:
   ```json
   {
     "java.configuration.runtimes": [
       {
         "name": "JavaSE-21",
         "path": "/path/to/jdk-21",
         "default": true
       }
     ]
   }
   ```

### Issue 7: REST Client Shows "Error: connect ECONNREFUSED"

**Cause:** Spring Boot application is not running

**Solution:**

1. Check if Spring Boot is running in terminal
2. Look for "Started StudentApiApplication" message
3. If not running, start it: `mvn spring-boot:run`
4. Wait for Spring to fully start (you'll see the startup message)
5. Then try sending request again

### Issue 8: Response Shows 404 Not Found

**Cause:** Either Spring Boot not started, or endpoint doesn't exist yet

**Solution:**

1. First verify Spring Boot is running
2. Try health check endpoint: `GET http://localhost:8080/actuator/health`
3. If health check works, your endpoint path might be wrong
4. Check your controller's `@RequestMapping` or `@GetMapping` path
5. Common mistakes:
   - Writing `/api/student` instead of `/api/students` (plural)
   - Missing `/api` prefix
   - Wrong HTTP method (GET vs POST)

---

## Quick Reference: Chinese Mirrors & Downloads

| Service               | International         | China Mirror/Alternative           |
| --------------------- | --------------------- | ---------------------------------- |
| **Maven Central**     | maven.org             | maven.aliyun.com/repository/public |
| **Spring Initializr** | start.spring.io       | start.aliyun.com or start.gitee.io |
| **GitHub**            | github.com            | gitee.com                          |
| **NPM**               | npmjs.com             | npmmirror.com                      |
| **Docker Hub**        | hub.docker.com        | docker.mirrors.ustc.edu.cn         |
| **VS Code**           | code.visualstudio.com | mirrors.cloud.tencent.com/vscode   |
| **Maven Plugins**     | repo.maven.apache.org | maven.aliyun.com/repository/public |
| **Java (OpenJDK)**    | adoptium.net          | mirrors.huaweicloud.com/openjdk    |

---

## Recommended Complete Setup for This Course

**✅ What You Already Have (from previous courses):**

- ✅ Java 21
- ✅ Maven 3.9+ with Aliyun mirror configured
- ✅ VS Code with Java extensions (Extension Pack for Java)
- ✅ Git

**✅ What You Need to ADD for J07 (Spring Boot REST API):**

1. **Spring Boot Extension Pack** (makes Spring development easier)
2. **REST Client extension** (for testing APIs - 100% free!)
3. **Spring Boot project** (generated from start.aliyun.com)

**Why this setup works great:**

- ✅ You already know VS Code + Maven workflow
- ✅ Lightweight (uses less memory than IntelliJ)
- ✅ REST Client fully integrated in VS Code (no separate app needed)
- ✅ Works reliably in China with Aliyun mirrors
- ✅ Same tools you've been using - just adding Spring Boot support
- ✅ **100% free** - no premium features or limitations
- ✅ Git-friendly - your API tests can be version controlled

---
