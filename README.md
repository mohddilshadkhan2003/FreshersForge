# FreshersForge

**Turn “I want to learn this” into a roadmap you can actually finish.**

FreshersForge is a local-first learning workbench for early-career developers. Pick a skill, get a practical sequence of small exercises, and mark progress as you build. It is designed as a readable, portfolio-ready example of how Java, Spring Boot, JDBC, MySQL, and a browser UI fit together—with an optional local generative-AI coach.

> **Built to feel different:** FreshersForge is not another course catalog, quiz bot, game, or business CRUD demo. It focuses on the gap between choosing a skill and knowing what to build next. The starter coach works offline; connecting Ollama adds locally generated plans.

## What you can do

- Create learning roadmaps for Java, Spring Boot, APIs, databases, or any topic you choose.
- Get a structured set of practical steps that leave behind work samples, tests, and project notes.
- Track completed steps and see roadmap progress update immediately.
- Export a Markdown portfolio snapshot of completed work and what's next, with a reminder to review it and add links before sharing.
- Ask the built-in coach for the next unfinished action and why it comes next.
- Run the app locally with an embedded H2 database, or switch to MySQL.
- Optionally connect Ollama for generative plans without sending prompts to a hosted AI service.

## See it in action

1. Start the app and open [http://localhost:8080](http://localhost:8080).
2. Choose **Create a learning roadmap**.
3. Enter a goal such as “Ship my first Spring Boot API” and a focus such as “Java, Spring Boot and REST APIs”.
4. Work through the generated steps and mark each one complete.
5. Select **Export portfolio snapshot** on a roadmap to download a Markdown progress summary. Add links to your work and review it before sharing; completion is self-reported.

No account or external API key is needed. By default, your roadmap data stays in a local H2 database file under `data/`.

## Run locally

### Requirements

- Java 17 or newer
- Maven 3.9+

### Start with the zero-setup local database

```bash
git clone https://github.com/mohddilshadkhan2003/FreshersForge.git
cd FreshersForge
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). The default H2 database is created automatically and keeps data between restarts.

Run the automated tests with:

```bash
mvn test
```

### Use MySQL instead

Start the included MySQL 8.4 service:

```bash
docker compose up -d mysql
```

In another terminal, run Spring Boot with the MySQL profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

The local Compose configuration creates database `freshersforge` and a development-only user/password. Change those values before using this setup anywhere shared or deployed.

To connect an existing MySQL instance, configure the profile with environment variables:

```bash
DATABASE_URL=jdbc:mysql://localhost:3306/freshersforge \
DATABASE_USERNAME=your_user \
DATABASE_PASSWORD=your_password \
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

Spring initializes the schema at startup. The database is accessed through Spring's `JdbcTemplate`; there is no ORM hiding the SQL.

### Optional: local generative AI with Ollama

The starter coach is available with no AI installation. To generate plans with a local Ollama model:

1. Install [Ollama](https://ollama.com/) and pull a model, for example `ollama pull llama3.2`.
2. Leave Ollama running on its default local address (`http://localhost:11434`).
3. Set the model endpoint and start FreshersForge:

```bash
OLLAMA_URL=http://localhost:11434 \
OLLAMA_MODEL=llama3.2 \
mvn spring-boot:run
```

FreshersForge requests a short JSON roadmap from Ollama when a new goal is created. If Ollama is configured but unavailable or returns an invalid plan, the API reports an error instead of silently pretending an AI plan was created. With `OLLAMA_URL` unset, the deterministic starter coach works offline.

## How the “agent” works

FreshersForge uses a deliberately small, inspectable learning-agent loop:

1. **Plan:** turn the learner's focus into ordered, achievable steps (starter rules or local generative AI).
2. **Observe:** read which steps have been completed.
3. **Recommend:** select the earliest unfinished step and explain why it is next.
4. **Act with learner approval:** the learner completes the exercise and confirms it in the UI.
5. **Adapt:** the next recommendation reflects the updated progress.

It does not autonomously execute code, modify files, or claim that a learner has completed work. The learner stays in control.

## API at a glance

The UI and backend communicate through JSON REST endpoints:

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/health` | Check app and database availability |
| `GET` | `/api/goals` | List roadmaps with their steps |
| `POST` | `/api/goals` | Create a roadmap and generate its steps |
| `GET` | `/api/goals/{goalId}/next` | Get the next action and rationale |
| `PATCH` | `/api/goals/{goalId}/steps/{stepId}/complete` | Mark a step complete |

Example request:

```bash
curl -X POST http://localhost:8080/api/goals \
  -H 'Content-Type: application/json' \
  -d '{"title":"Ship a Java API","focus":"Java and Spring Boot","hoursPerWeek":5}'
```

Weekly hours must be between 1 and 40. Goal titles and focus are required and length-limited.

## Project structure

```text
src/
├── main/
│   ├── java/dev/freshersforge/
│   │   ├── FreshersForgeApplication.java
│   │   └── goal/
│   │       ├── CoachService.java       # Starter plans and optional Ollama client
│   │       ├── GoalController.java     # Roadmap REST endpoints
│   │       ├── GoalService.java        # Roadmap use cases and input checks
│   │       ├── GoalModels.java         # Typed request/response records
│   │       ├── HealthController.java   # Database-backed health endpoint
│   │       └── GoalRepository.java     # SQL persistence with JdbcTemplate
│   └── resources/
│       ├── application.properties      # Local H2 defaults
│       ├── application-mysql.properties
│       ├── schema.sql
│       └── static/                     # HTML, CSS, and vanilla JavaScript
└── test/
    └── java/dev/freshersforge/goal/
        ├── GoalApiTest.java            # HTTP and persistence integration coverage
        └── GoalServiceTest.java        # Isolated roadmap business-rule tests
```

Contributor setup, project boundaries, and verification commands are in [CONTRIBUTING.md](CONTRIBUTING.md).

## Concepts demonstrated

- **Java and OOP:** focused controller, service, and repository responsibilities; records model API data; dependency injection connects the layers.
- **Collections:** `List<Goal>`, `List<Step>`, and ordered plan collections carry roadmap data through the application.
- **Spring Boot and APIs:** REST routes, JSON serialization, configuration profiles, and static web resources.
- **JDBC and SQL:** parameterized `JdbcTemplate` queries, generated keys, relational tables, and a foreign-key relationship.
- **MySQL:** an optional MySQL 8.4 profile and Docker Compose service; H2 makes the first local run lightweight.
- **JavaScript, HTML, and CSS:** a responsive, dependency-free frontend with form validation feedback, progress indicators, and accessible status messages.
- **Generative and agentic AI:** optional local text generation plus a transparent plan-observe-recommend-confirm learning loop.
- **Portfolio-first learning:** roadmap exercises produce tangible samples, and learners can export a transparent, self-reported progress snapshot.

## Configuration

| Variable | Default | Description |
| --- | --- | --- |
| `PORT` | `8080` | HTTP port |
| `DATABASE_URL` | Local file-backed H2 | JDBC URL override |
| `DATABASE_USERNAME` | `sa` | Database user |
| `DATABASE_PASSWORD` | empty | Database password |
| `OLLAMA_URL` | unset | Local Ollama base URL; enables generated plans |
| `OLLAMA_MODEL` | `llama3.2` | Model name sent to Ollama |

## Next ideas

- Add edit/archive for roadmaps and a learner-owned notes journal.
- Add optional due dates and a weekly review view without turning learning into a streak contest.
- Add focused tests for more database profiles and malformed AI responses.
- Add authentication only if the app is later deployed for multiple people.

## License

This project is released under the [MIT License](LICENSE).
