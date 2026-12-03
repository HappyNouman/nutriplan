# NutriPlan

NutriPlan is a weekly meal planner I built as my individual project for the course.
You fill in a short health profile, the app works out how many calories you need per day,
and then it plans a whole week of meals for you and gives you the shopping list for it.

The backend is Spring Boot (Java 21), the frontend is Angular, and the data is stored in MySQL.

![Dashboard](docs/images/dashboard.jpg)

The full project documentation is in [docs/NutriPlan-Documentation.pdf](docs/NutriPlan-Documentation.pdf).

## What it does

- Register and log in. Passwords are hashed with BCrypt and the login uses a JWT.
- Health profile: from your age, height, weight, activity level and goal the app calculates
  your daily calories (Mifflin-St Jeor), your protein/carbs/fat targets and your BMI.
- Weekly plan: one click gives you 7 days with breakfast, lunch, dinner and a snack,
  with portions adjusted so each day lands close to your calorie target.
- Swap: if you don't like a meal, you can swap just that one for something similar.
- Shopping list: all the ingredients for the week, added up and grouped by section of the shop.
  You can tick things off and the ticks are saved.
- Weight progress: write down your weight once a week and see it on a chart.
- Meal reminders: pick a time for each meal, and while the app is open it reminds you
  what to eat (also as a browser notification if you allow it).
- Admin page: an admin can add, edit and disable meals.
- The whole app works in English and Czech.

Some screenshots:

| Weekly plan | Shopping list |
|---|---|
| ![Plan](docs/images/plan.jpg) | ![Shopping list](docs/images/shopping.jpg) |
| Health profile | Admin page |
| ![Profile](docs/images/profile.jpg) | ![Admin](docs/images/admin.jpg) |
| Czech version | Swagger |
| ![Czech](docs/images/plan-cs.jpg) | ![Swagger](docs/images/swagger.jpg) |

## Trying it quickly (no MySQL needed)

If you just want to try the app, you can start the backend in demo mode. It uses an in-memory
database instead of MySQL, so you don't need to install anything except Java and Node.js,
and you don't need any settings file.

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo

```

```PowerShell

cd backend
./mvnw spring-boot:run "-Dspring-boot.run.profiles=demo"

```

Then start the frontend as described below. Two accounts are ready:

| Email | Password | |
|---|---|---|
| `user@nutriplan.demo` | `demo1234` | normal user, profile and 4 weeks of weights already filled in |
| `admin@nutriplan.demo` | `demo1234` | admin |

Everything is kept in memory, so it's gone when you stop the backend.

## How to run it

For the normal setup you need Java 21, Node.js 24 and MySQL 8 running on `localhost:3306`.

The passwords and the JWT secret are not in the repo. Before the first start, create
`backend/src/main/resources/application-local.properties` with:

```properties
spring.datasource.password=your MySQL root password
app.jwt.secret=a base64 string of at least 32 random bytes
app.admin-email=the email that should get the admin role
```

One way to get a secret in PowerShell:

```powershell
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))
```

Then start the backend (it runs on port 8123):

```bash
cd backend
./mvnw spring-boot:run
```

On the first start it creates the `nutriplan` database and fills it with 34 meals and their ingredients.

And the frontend (port 4200):

```bash
cd frontend
npm install
npm start
```

Open http://localhost:4200. The API documentation (Swagger) is at http://localhost:8123/swagger-ui.html.

## Tests

```bash
cd backend
./mvnw test
```

There are 62 backend tests. 38 of them are unit tests for the calorie calculation, the plan
generator and the shopping list. The other 24 start the whole app and send real HTTP requests
(register, login, the full flow, weight and reminders, the security checks, and demo mode). They run against an in-memory H2
database, so running them doesn't touch the real data.

## API

Everything except register and login needs `Authorization: Bearer <token>`.

| Method | Path | |
|---|---|---|
| POST | `/api/auth/register` | create an account |
| POST | `/api/auth/login` | log in |
| GET | `/api/users/me` | current user |
| GET, PUT | `/api/profile` | read / save the health profile |
| POST | `/api/plans/generate` | make this week's plan (or a new one) |
| GET | `/api/plans/current` | this week's plan |
| POST | `/api/plans/items/{itemId}/swap` | swap one meal |
| GET | `/api/shopping-list` | this week's shopping list |
| PUT | `/api/shopping-list/checked` | tick / untick an item |
| GET, PUT | `/api/weights` | weight history / save this week's weight |
| GET, PUT | `/api/reminders` | read / save the meal reminders |
| GET, POST | `/api/admin/meals` | list / add meals (admin) |
| PUT | `/api/admin/meals/{id}` | edit a meal (admin) |
| POST | `/api/admin/meals/{id}/disable`, `/enable` | disable / enable a meal (admin) |

## Project structure

```
backend/src/main/java/com/nutriplan/backend
  auth/      register, login, JWT
  config/    security, error handling, Swagger
  user/      users and roles
  profile/   health profile and calorie calculation
  meal/      meals, ingredients, starter data
  plan/      weekly plan and swap
  shopping/  shopping list
  admin/     admin meal management

frontend/src/app
  core/      login handling, guards, translations
  features/  one folder per page
```

## What I'd like to add next

- Ingredients (and Czech names) in the admin form, so new meals also show up in the shopping list
- Reminders by e-mail or push, so they also work when the app is closed
- Flyway migrations instead of letting Hibernate update the schema
- Docker, so the whole thing starts with one command
