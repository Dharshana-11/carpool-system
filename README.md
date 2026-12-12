# Carpool System

A Java-based web application that connects drivers and passengers travelling along similar routes, allowing them to share rides and split travel expenses.

## Technologies Used

- **Backend:** Java, Spring Boot, Spring MVC
- **Frontend:** JSP, HTML, CSS, JavaScript, Bootstrap
- **Database:** MySQL
- **ORM:** Spring Data JPA, Hibernate
- **Build Tool:** Maven
- **Version Control:** Git and GitHub

## Prerequisites

Make sure you have the following installed:

- JDK 21 or a compatible newer JDK
- MySQL Server
- MySQL Workbench (optional)
- Git

## Project Setup

### 1. Clone the repository

```bash
git clone <repository-url>
cd carpool
```

### 2. Create the database

Open MySQL and execute:

```sql
CREATE DATABASE carpool_db;
```

### 3. Configure database credentials

Copy `.env.example` and rename the copy to `.env`.

Add your local MySQL credentials:

```properties
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
```

Do not share or commit your `.env` file.

### 4. Run the application

On Windows, execute:

```powershell
.\mvnw.cmd spring-boot:run
```

### 5. Open the application

Visit:

http://localhost:8080/

## Project Structure

```text
carpool/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/carpool/carpool/
│   │   │       ├── CarpoolApplication.java
│   │   │       │
│   │   │       ├── config/
│   │   │       │   └── SecurityConfig.java
│   │   │       │
│   │   │       ├── controller/
│   │   │       │   └── HomeController.java
│   │   │       │
│   │   │       ├── entity/
│   │   │       ├── repository/
│   │   │       ├── service/
│   │   │       └── dto/
│   │   │
│   │   ├── resources/
│   │   │   └── application.properties
│   │   │
│   │   └── webapp/
│   │       └── WEB-INF/
│   │           └── views/
│   │               ├── home.jsp
│   │               ├── auth/
│   │               ├── driver/
│   │               ├── rides/
│   │               └── bookings/
│   │
│   └── test/
│
├── .mvn/
├── .env.example
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

### Backend Package Responsibilities

| Package      | Responsibility                            |
| ------------ | ----------------------------------------- |
| `controller` | Handles browser requests                  |
| `service`    | Contains business logic                   |
| `repository` | Communicates with MySQL                   |
| `entity`     | Represents database tables                |
| `config`     | Security and application configuration    |
| `dto`        | Transfers data between application layers |

### JSP View Organisation

| Folder     | Purpose                                  |
| ---------- | ---------------------------------------- |
| `auth`     | Login and registration pages             |
| `driver`   | Driver profile and ride publishing pages |
| `rides`    | Ride search and details pages            |
| `bookings` | Booking management pages                 |

## Project Overview

The application is intended to support:

- User registration and login
- Driver profiles and vehicle details
- Publishing and managing rides
- Searching for rides by route and date
- Sending and managing booking requests
- Managing seat availability
- Tracking ride contributions and reviews

More features will be added as development progresses.
