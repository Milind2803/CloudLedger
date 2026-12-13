# CloudLedger – Smart Expense and Budget Management System

Java 17 · Spring Boot 3 · Spring Security (JWT) · Spring Data JPA · MySQL · Docker

## Features.
- Register / login with JWT, roles USER and ADMIN (BCrypt passwords)
- Income and expense transactions, default and custom categories
- Monthly category budgets with alerts at 80 % and 100 % (e-mail)
- Recurring expenses created automatically by a nightly scheduled job
- Dashboard: totals, savings rate, 6-month trend, category chart (Chart.js)
- Monthly report as PDF and Excel – download, e-mail, or automatic on the 1st of each month
- Admin page: users, statistics, run the recurring job on demand
- Swagger UI: `/swagger-ui.html`, health check: `/actuator/health`

## Run with Docker (simplest)
Requirements: Docker Desktop (or Docker + Compose plugin).

```bash
cp .env.example .env        # Windows: copy .env.example .env   then edit the values
docker compose up --build -d
```
Open http://localhost:8080

- Admin login: the `ADMIN_EMAIL` / `ADMIN_PASSWORD` from `.env` (default admin@cloudledger.local / Admin@12345)
- Register a normal user from the Register tab.
- Logs: `docker compose logs -f app`   Stop: `docker compose down`  (add `-v` to delete the database)

## Run without Docker
1. Install Java 17, Maven and MySQL 8; MySQL user/password must match `application.properties`
   (defaults root/root, database `cloudledger` is created automatically).
2. `mvn spring-boot:run`

## Deploy on AWS (EC2 + Docker)
Simplest: install Docker on an EC2 instance, copy this folder (or `git clone`), create `.env`, run
`docker compose up --build -d`, and open port 8080 in the instance's security group.

With ECR + RDS (as in the project report):
```bash
aws ecr create-repository --repository-name cloudledger --region ap-south-1
aws ecr get-login-password --region ap-south-1 | docker login --username AWS \
    --password-stdin <account-id>.dkr.ecr.ap-south-1.amazonaws.com
docker build -t cloudledger .
docker tag cloudledger:latest <account-id>.dkr.ecr.ap-south-1.amazonaws.com/cloudledger:latest
docker push <account-id>.dkr.ecr.ap-south-1.amazonaws.com/cloudledger:latest
```
On EC2 create `app.env` with `SPRING_DATASOURCE_URL=jdbc:mysql://<rds-endpoint>:3306/cloudledger`,
`SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, then:
```bash
docker pull <account-id>.dkr.ecr.ap-south-1.amazonaws.com/cloudledger:latest
docker run -d --name cloudledger --restart unless-stopped -p 8080:8080 --env-file app.env \
    <account-id>.dkr.ecr.ap-south-1.amazonaws.com/cloudledger:latest
```
Allow the RDS security group to accept port 3306 only from the EC2 security group.

## Project structure
```
src/main/java/com/cloudledger
  entity/      User, Category, Transaction, Budget, RecurringExpense, MonthlyReport
  repository/  Spring Data JPA repositories
  service/     Auth, Transaction, Budget (alerts), Recurring, Dashboard, Report (PDF/Excel), Email, Scheduler
  controller/  REST controllers (/api/...)
  security/    JwtService, JwtAuthFilter, CurrentUser
  config/      SecurityConfig, OpenApiConfig, DataInitializer
  exception/   ApiException, GlobalExceptionHandler
src/main/resources/static/index.html   web dashboard
```
Tests: `mvn test`
