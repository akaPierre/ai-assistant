# AI Assistant 🧠

A full‑stack **personal AI assistant** built with **Java 17+**, **Spring Boot 3**, and a lightweight **HTML/JS frontend**.  
It combines **LLM intelligence (Groq)** with **structured tools** for **notes** and **tasks**, plus **basic auth** for protection.

This project is ideal for practicing:

- Spring Boot REST API design
- Clean layered architecture (controller/service/repository)
- Integrating external AI APIs (Groq chat completions)
- Building simple productivity tools (notes + tasks)
- Adding security with Spring Security Basic Auth
- A small, static frontend talking to a JSON API

---

## ✨ Features

- **AI chat**
    - `/api/assistant/query` for natural language queries
    - Uses Groq’s Llama‑3.1 chat models for intelligent responses
    - Combines AI with your own data (notes + tasks context)

- **Notes management**
    - Create, list, update, delete notes
    - Simple `Note` entity with title, content, timestamps
    - Assistant commands like:
        - `add note: grocery list`
        - `show notes about milk`

- **Tasks management**
    - Create, list, delete tasks with status and due date
    - Open vs overdue tasks
    - Assistant commands like:
        - `add task: buy milk tomorrow`
        - `list open tasks`
        - `show overdue tasks`

- **Assistant routing**
    - Keyword routing for explicit commands (add note/task, list, show)
    - AI fallback for fuzzy queries like:
        - `What's my task situation?`
        - `Plan my day`

- **Security**
    - Spring Security with HTTP Basic authentication
    - All `/api/**` endpoints protected
    - Credentials configured in `application.properties`

- **Frontend**
    - Single‑page HTML/JS UI under `src/main/resources/static/index.html`
    - Chat‑style interface with example buttons
    - Prompts once for API username/password and sends Basic Auth headers

---

## 🛠 Tech Stack

- **Language:** Java 17+
- **Framework:** Spring Boot 3.x
- **Security:** Spring Security (HTTP Basic)
- **Persistence:** Spring Data JPA (Hibernate)
- **Database:** H2 in‑memory (development)
- **AI:** Groq Chat Completions API (Llama‑3.1 models)
- **Frontend:** Static HTML + vanilla JS + Fetch API
- **Build Tool:** Maven

---

## 📋 Requirements

Make sure you have:

- **Java JDK 17+** installed

`java -version`

- **Maven 3.8+** installed

`mvn -v`

You also need a **Groq API key** (free tier available):

1. Create an account at <https://console.groq.com>
2. Generate an API key under **API Keys**
3. Keep it safe and **do not commit it** to version control

All other dependencies (Spring Boot, H2, JPA, Spring Security) are resolved via Maven.

---

## 📁 Project Structure

```
ai-assistant/
├── pom.xml
├── README.md
└── src/
└── main/
├── java/
│ └── com/
│ └── aiassistant/
│ ├── AiAssistantApplication.java
│ ├── config/
│ │ └── SecurityConfig.java
│ ├── controller/
│ │ ├── AssistantQueryController.java
│ │ ├── ChatController.java
│ │ ├── NoteController.java
│ │ └── TaskController.java
│ ├── entity/
│ │ ├── Note.java
│ │ └── Task.java
│ ├── repository/
│ │ ├── NoteRepository.java
│ │ └── TaskRepository.java
│ └── service/
│ ├── AiService.java
│ ├── NoteService.java
│ └── TaskService.java
└── resources/
├── application.properties
└── static/
├── index.html
└── favicon.ico (optional)
```

(Adjust names if your final package structure differs.)

---

## ⚙️ Configuration

### `application.properties` (development)

Key settings:

```
# H2 in‑memory database
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update

spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Groq API key
groq.api.key=YOUR_GROQ_API_KEY_HERE

# Basic auth user
app.security.user=admin
app.security.password=change_this_password
```

H2 console login (default):

- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

---

## 🚀 Building and Running

From the project root:

### Clean and build

`mvn clean package`

### Run with Spring Boot plugin

`mvn spring-boot:run`

The server starts on:

- Backend / frontend: `http://localhost:8080`
- H2 console: `http://localhost:8080/h2-console`

---

## 🌐 Frontend Usage

1. Open:

`http://localhost:8080`

2. On first load, the page prompts for:

    - **API username:** `admin` (or your config)
    - **API password:** `change_this_password` (or your config)

3. Use the chat box or quick buttons:

- `add note: grocery list`
- `add task: buy milk tomorrow`
- `list open tasks`
- `show notes about milk`
- `What's my task situation?`
- `Plan my day`

The frontend sends requests to:

- `POST /api/assistant/query` – main assistant endpoint (notes + tasks + AI)

All calls include `Authorization: Basic ...` based on the credentials you entered.

---

## 🔌 API Overview

### 1. Assistant (recommended entrypoint)

`POST /api/assistant/query`

**Request:**

`{"message": "add task: pay bills tomorrow"}`

**Request:**

`{"response": "✅ Created task: pay (due 2025-12-27)","data": {"taskId": 1,"title": "pay"}}`

Example messages:

- `add note: meeting at 3pm`
- `show notes about meeting`
- `add task: buy milk tomorrow`
- `list open tasks`
- `show overdue tasks`
- `What's my task situation?`

All `/api/**` endpoints require Basic Auth:

`Authorization: Basic base64(admin:change_this_password)`

### 2. Notes API

- `POST /api/notes` – create note
- `GET /api/notes` – list notes
- `GET /api/notes/{id}` – get note
- `PUT /api/notes/{id}` – update note
- `DELETE /api/notes/{id}` – delete note

### 3. Tasks API

- `POST /api/tasks` – create task
- `GET /api/tasks` – list all tasks
- `GET /api/tasks/open` – list open tasks
- `GET /api/tasks/overdue` – list overdue tasks
- `GET /api/tasks/{id}` – get task
- `DELETE /api/tasks/{id}` – delete task

---

## 🧪 Example Requests (PowerShell)

- Basic auth header

  - `$pair = "admin:change_this_password"`
  - `$bytes = [System.Text.Encoding]::UTF8.GetBytes($pair)`
  - `$token = [System.Convert]::ToBase64String($bytes)`
  - `$headers = @{ Authorization = "Basic $token" }`

- Add a task via assistant
  - `$body = @{ message = "add task: buy milk tomorrow" } | ConvertTo-Json`
  - `Invoke-WebRequest -Uri "http://localhost:8080/api/assistant/query" -Method POST -Headers $headers -Body $body -ContentType "application/json" |
  Select-Object -ExpandProperty Content`

- Ask AI about your tasks
  - `$body = @{ message = "What's my task situation?" } | ConvertTo-Json`
  - `Invoke-WebRequest -Uri "http://localhost:8080/api/assistant/query" -Method POST -Headers $headers -Body $body -ContentType "application/json" |
  Select-Object -ExpandProperty Content`

---

## 🧱 Architecture

- **Controller layer**
    - `AssistantQueryController` – routes natural language to notes, tasks, or AI
    - `ChatController` – generic AI chat endpoint
    - `NoteController` – CRUD for notes
    - `TaskController` – CRUD and special views for tasks

- **Service layer**
    - `AiService` – talks to Groq chat completions API
    - `NoteService` – business logic around notes
    - `TaskService` – business logic around tasks (open/overdue)

- **Repository layer**
    - `NoteRepository` – JPA repository for `Note`
    - `TaskRepository` – JPA repository for `Task`

- **Security**
    - `SecurityConfig` – Spring Security configuration for Basic Auth and endpoint protection

- **Frontend**
    - `index.html` – UI + JS client calling the assistant endpoint

---

## 🔮 Future Improvements

- Switch from H2 to PostgreSQL/MySQL for persistence
- Multi‑user support with real user accounts instead of single Basic Auth
- JWT‑based authentication instead of Basic Auth
- Tagging / categories for notes and tasks
- Reminders / scheduled notifications (email, push, etc.)
- OpenAPI/Swagger documentation for all endpoints
- Better intent handling via AI (tool‑calling style)

---

## 📄 License

MIT License

Copyright (c) 2025 Daniel Pierre Fachini de Toledo

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

---

## 👤 Author

**Daniel Pierre Fachini de Toledo**  
GitHub: <https://github.com/akaPierre>