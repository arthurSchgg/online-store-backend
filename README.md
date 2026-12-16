# Lojinha da Kátia — Backend

REST backend for the **Lojinha da Kátia** website: digital storefront, interactive experiences, candle space, and content administration. The goal is to showcase offers and encourage WhatsApp conversations. **There is no cart, checkout, billing, persisted order, or automatic scheduling in the MVP. Quantitative inventory control and movement history exist in the backend; product availability must be confirmed on each request.**

## Technologies

Java 21 • Spring Boot 3.5.7 • Spring MVC • Spring Data JPA/Hibernate • PostgreSQL • Flyway • Jakarta Validation • Spring Security • OpenAPI/Swagger • Maven • JUnit/MockMvc.

## Structure

```text
src/main/java/br/com/lojinhadakatia/
├── LojaOnlineApplication.java
├── catalog/       # Products, brands, categories, photos, search, and filters
├── store/         # Official store contacts and information
├── experience/    # Quizzes, questions, options, and results
├── offering/      # Artisanal candles, workshops, and rentals
├── content/       # Publishable institutional blocks and sections
├── campaign/      # Banners and highlights with publication windows
├── security/      # Session, CSRF, password/email recovery, and notifications
└── shared/        # OpenAPI and ProblemDetail error responses

src/main/resources/
├── application.yml
└── db/migration/  # Versioned Flyway migrations (includes V13–V15)

src/test/          # MockMvc/JPA/H2 tests and real PostgreSQL in CI
docs/              # Contracts, operations, security, tests, and Git Flow
```

Each domain uses `controller` (HTTP), `dto` (contracts), `entity` (persistence), `repository` (Spring Data JPA), and `service` (business rules). Entities are **not** serialized directly in responses.

## Local Execution and Staging (No Cloud)

There are two independent Docker setups: **local HTTP on 127.0.0.1** and **staging HTTPS on localhost**. They use separate PostgreSQL databases and volumes. The Dockerfile builds Spring Boot internally with Maven/Java 21.

**Local:**

```bash
cp .env.example .env
# Edit .env and replace the example passwords.
docker compose --env-file .env -f compose.yaml up --build -d
```

- API: `http://localhost:8080/actuator/health`
- Swagger (local only): `http://localhost:8080/swagger-ui.html`

**Staging:**

```bash
cp .env.staging.example .env.staging
# Set unique passwords for staging.
docker compose --env-file .env.staging -f compose.staging.yaml up --build -d
```

- API: `https://localhost:8443/actuator/health`
- HTTPS uses Caddy's local certificate authority; explicitly trust the certificate before accessing in a browser. See the guide to export the certificate and verify with `curl --cacert`.
- Port published only on `127.0.0.1`; backend/PostgreSQL are not exposed and Swagger is disabled.

See **[docs/LOCAL-STAGING.md](docs/LOCAL-STAGING.md)** for local environments. Review deployment on Render uses Neon and a separate deploy branch; the versioned admin bundle is built from the frontend repository and served on the same origin as the API. See [docs/ADMIN-SAME-ORIGIN.md](docs/ADMIN-SAME-ORIGIN.md).

**Real price and category queries:** `GET /api/v1/products` accepts `q`, `brandId`, `categoryId`, `available`, `maxPrice`, `sort=recent|name|price-asc|price-desc`, `page`, and `size`. Price sorting uses the active promotion and paginates in the database. Prices must be reconfirmed on WhatsApp, as they may change between visits.

## Public Endpoints

| Method | Route | Purpose |
|---|---|---|
| GET | `/api/v1/products` | Published products, search, and filters |
| GET | `/api/v1/products/{id}` | Published product details |
| GET | `/api/v1/products/{id}/related` | Related published products by brand/category |
| GET | `/api/v1/products/{id}/whatsapp` | Contextualized WhatsApp link |
| GET | `/api/v1/brands` | Active brands |
| GET | `/api/v1/categories` | Active categories |
| GET | `/api/v1/store` | Contact and institutional info |
| GET | `/api/v1/experiences` | Published quizzes |
| GET | `/api/v1/experiences/{id}` | Questions and options |
| POST | `/api/v1/experiences/{id}/evaluate` | Anonymous evaluation |
| GET | `/api/v1/offerings` | Candles, workshops, and rentals |
| GET | `/api/v1/offerings/{id}` | Offering details |
| GET | `/api/v1/offerings/{id}/whatsapp` | Contextualized WhatsApp link |
| GET | `/api/v1/content-sections` | Published institutional content |
| GET | `/api/v1/campaigns` | Active banners |

Product filters: `q`, `brandId`, `categoryId`, `available`, `page`, `size` (max 50). Offerings accept `type=CANDLE|WORKSHOP|RENTAL`.

**Price on request:** the issue #190 revision uses `priceStatus=ON_REQUEST` and a null price instead of the old technical zero. These items can appear in the storefront, but cannot unlock product WhatsApp links; they are excluded from price caps and appear after known prices when sorting. Migration V18 must be verified and applied only in an authorized release. V19 adds a category search index.

## Admin Endpoints

All routes use the `/api/v1/admin` prefix and require **ADMIN** via secure HTTP session and CSRF protection. The owner logs in via `/api/v1/auth/login`; the panel must share the same origin as the API:

- `/products`: GET/POST and GET/PUT/DELETE by ID;
- `/brands` and `/categories`: POST, PUT, and deactivation via DELETE;
- `/store`: PUT for contacts and public info;
- `/experiences`: GET/POST and GET/PUT/DELETE by ID;
- `/offerings`: GET/POST and GET/PUT/DELETE by ID;
- `/content-sections`: GET/POST and PUT/DELETE by ID;
- `/campaigns`: GET/POST and PUT/DELETE by ID.

To integrate the HTML/JavaScript form, see [docs/SECURITY.md](docs/SECURITY.md), which covers CSRF token retrieval, form login, authenticated requests, and logout. The admin frontend and the API must be on the **same origin**, even when hosted in separate repositories.

**Never publish the admin panel without HTTPS.** Session authentication has been approved, but rate limits, hosting setup, operations, and staging verification still require validation.

## Tests

```bash
mvn clean verify
```

Fast local tests use H2. The GitHub Actions workflow runs Maven/JaCoCo (coverage gate >=80%), real PostgreSQL integration, Mailpit SMTP tests, backup/restore on a disposable database, and HTTPS staging via Docker/Caddy, including authentication, CSRF, recovery, and email change. See [docs/TESTING.md](docs/TESTING.md) and [docs/phase-1-evidence-review-2026-11-09.md](docs/phase-1-evidence-review-2026-11-09.md).

## Specification Under Consolidation (Not Approved)

The documents below represent the **normative specification not yet approved**. Part of the features are already implemented and tested in `develop`, but requirements, RN IDs, and formal decisions remain subject to audit. Do not treat lack of formal sign-off as lack of implementation.

- [Business rules inventory](docs/business-rules.md)
- [Functional and non-functional requirements](docs/requirements.md)
- [Reference architecture and divergences](docs/architecture.md)
- [Seven phases and acceptance criteria](docs/development-phases.md)
- [GitHub Projects, issues, and Git Flow](docs/github-workflow.md)
- [Consolidated security policies](docs/security.md)
- [Operations, backups, and incidents](docs/operations.md)
- [Initial traceability matrix](docs/traceability.md)
- [Consistency audit and blockers](docs/consistency-audit.md)
- [Preliminary code inventory (no formal diagnosis)](docs/preliminary-code-inventory.md)
- [Batch 1 — Foundation and security](docs/github-standardization/batch-01-foundation.md)
- [Batch 2 — Catalog and inventory](docs/github-standardization/batch-02-catalog.md)
- [Batch 3 — Promotions and WhatsApp](docs/github-standardization/batch-03-promotions.md)
- [Batch 4 — Interactive experiences](docs/github-standardization/batch-04-experiences.md)
- [Batch 5 — Candles, workshops, and rentals](docs/github-standardization/batch-05-offerings.md)
- [Batch 6 — Content and public frontend](docs/github-standardization/batch-06-frontend.md)
- [Batch 7 — Administration and quality](docs/github-standardization/batch-07-administration.md)
- [Issue #79 — Consolidation and technical approval](https://github.com/arthurSchgg/loja-online/issues/79)
- [Project vision and briefing differences](docs/vision.md)
- [Use cases and diagram](docs/use-cases.md)
- [Data model and initial dictionary](docs/data-model.md)
- [Existing REST contract and proposed evolution](docs/api-contract-proposal.md)
- [Provisional Design System and Motion Design](docs/ui-design-system.md)
- [Test and verification plan](docs/test-plan.md)
- [Updated Phase 1 technical diagnosis (NOT APPROVED)](docs/phase-1-diagnostic.md)
- [Updated evidence matrix — 2026-11-09](docs/phase-1-evidence-review-2026-11-09.md)
- [Transition, approval, and seven-batch checklist](docs/authorization-handoff-checklist.md)
- [Authorization AUTH-001 — NOT AUTHORIZED](https://github.com/arthurSchgg/loja-online/issues/80)
- [Current quality gate and CI evidence](docs/phase-1-evidence-review-2026-11-09.md)
- [GitHub Projects field population plan](docs/project-board-plan.md)
- [Final review preparation report](docs/review-handoff.md)
- [Legacy baseline equivalence and preservation](docs/legacy-baseline-crosswalk.md)

**Mandatory order:** consolidate and approve specification → diagnose code → approve seven issue batches → AUTH-001 authorization → start Phase 1. None of these approvals are implied by this README.

## Documents

- [Architecture](docs/ARCHITECTURE.md)
- [API Contract](docs/API.md)
- [Security](docs/SECURITY.md)
- [Experiences](docs/EXPERIENCES.md)
- [Services and candles](docs/OFFERINGS.md)
- [Institutional content](docs/CONTENT.md)
- [Campaigns](docs/CAMPAIGNS.md)
- [WhatsApp](docs/WHATSAPP.md)
- [Testing](docs/TESTING.md)
- [Deployment](docs/DEPLOYMENT.md)
- [Local Docker and HTTPS staging](docs/LOCAL-STAGING.md)
- [Git Flow](docs/GIT-FLOW.md)
- [Required approvals before publishing](docs/REVIEW-DECISIONS.md)
- [Backup and recovery](docs/BACKUP-RECOVERY.md)
- [Admin management of brands and categories](docs/ADMIN-LOOKUPS.md)
- [Test matrix](docs/TEST-COVERAGE.md)

## Project Status

Core features and automated tests are integrated into `develop` (PRs #134 and #143–#152). **There is no formal sign-off or production approval**: full review of the specification and its RN IDs, approval of all seven phases, external SMTP/TLS, frontend E2E, operational backup restore, and commercial data validation are still pending. See [updated Phase 1 diagnosis](docs/phase-1-diagnostic.md), [verified evidence](docs/phase-1-evidence-review-2026-11-09.md), [AUTH-001 #80](https://github.com/arthurSchgg/loja-online/issues/80), and [HML-001 #112](https://github.com/arthurSchgg/loja-online/issues/112).

## AWS (Deployment Proposal)

The planned deployment on ECS Express Mode, private RDS PostgreSQL, and Amplify Hosting for the separate frontend is documented in [docs/AWS-DEPLOYMENT.md](docs/AWS-DEPLOYMENT.md). The manual workflow [aws-ecr-publish.yml](.github/workflows/aws-ecr-publish.yml) only publishes an approved ECR image, without provisioning infrastructure or running a deploy. No AWS resources have been created; review budget and verification gates before enabling.
