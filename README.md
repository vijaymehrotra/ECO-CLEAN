# ♻️ ECO-CLEAN

**E**fficient **C**leanup **O**peration with **C**oordinated **L**ogistics for **E**nvironmental and **A**daptive **N**eatness

ECO-CLEAN is a platform for collecting, sorting and recycling junk. It connects **users** who want to sell their junk with **merchants** who pick it up, so junk collection becomes easy for users and pays them money.

---

## 📌 Table of Contents

- [Problem Statement](#-problem-statement)
- [Solution Overview](#-solution-overview)
- [Features](#-features)
- [Advantages](#-advantages)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Future Scope](#-future-scope)
- [Contributing](#-contributing)
- [License](#-license)

---

## ❗ Problem Statement

- Recyclable and non-recyclable waste is poorly separated.
- Pickups are irregular and hard to schedule.
- Poor junk management adds to pollution and greenhouse gas emissions, and wastes resources.

---

## 💡 Solution Overview

ECO-CLEAN aims to:

- Make junk collection and disposal simpler and faster.
- Pay users when they sell their junk.
- Give merchants an organized way to schedule and verify pickups.

The platform has **three main components**:

| Component | Purpose |
|-----------|---------|
| 🧑 **User Application** | Sell junk, schedule pickups and track orders |
| 🚚 **Merchant Application** | Manage pickups, verify orders and communicate with users |
| 🛡️ **Admin Application** | Run the platform, manage accounts and manage junk items |

---

## ✨ Features

### 🧑 User
- User registration and login
- Junk category selection
- Pickup scheduling and order tracking
- Profile management and notifications
- Chat with merchants

### 🚚 Merchant
- Merchant registration and login
- Pickup schedule management
- Order verification and tracking
- User notifications and communication
- Profile management

### 🛡️ Admin
**Super Admin**
- Login
- Create, manage and block admins

**Admin**
- Login
- Handle user and merchant accounts
- Manage junk items

---

## 🌱 Advantages

| User | Merchant | Admin |
|------|----------|-------|
| Earn money by selling junk | Efficient scheduling | Centralized control |
| Convenient pickup scheduling | Real-time updates | Efficient platform management |
| Positive environmental impact through proper recycling | Verification and adjustment of orders | User and merchant oversight |
| User-friendly experience | | Data-driven decision making |

---

## 🛠️ Tech Stack

### Backend
- **Spring Boot**: application framework
- **Spring Security** with **JWT Authentication**: authentication and authorization
- **Spring Data JPA**: data access layer
- **PostgreSQL**: relational database
- **Cloud SES**: email service

### Frontend
- **React.js**: UI library
- **Redux Toolkit**: state management
- **TanStack Query**: server-state management and data fetching
- **React Router DOM**: client-side routing
- **Axios**: HTTP client
- **Tailwind CSS**: styling
- **shadcn/ui (canary)**: UI components

---

## 📁 Project Structure

> Update this tree to match your repository.

```
eco-clean/
├── backend/            # Spring Boot application
│   ├── src/main/java/
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
└── frontend/           # React application
    ├── src/
    ├── public/
    └── package.json
```

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven (or the included Maven wrapper)
- Node.js 18+ and npm
- PostgreSQL

### 1. Clone the repository
```bash
git clone https://github.com/<your-username>/eco-clean.git
cd eco-clean
```

### 2. Set up the database
```sql
CREATE DATABASE ecoclean;
```

### 3. Configure the backend
Edit `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ecoclean
spring.datasource.username=<db-username>
spring.datasource.password=<db-password>
spring.jpa.hibernate.ddl-auto=update

jwt.secret=<your-jwt-secret>

# Cloud SES (email)
aws.ses.access-key=<access-key>
aws.ses.secret-key=<secret-key>
aws.ses.region=<region>
```

> ⚠️ Do not commit real credentials. Use environment variables or a local config file that is listed in `.gitignore`.

### 4. Run the backend
```bash
cd backend
./mvnw spring-boot:run
```
The API starts on `http://localhost:8080` by default.

### 5. Run the frontend
```bash
cd frontend
npm install
npm run dev
```
Point the API base URL in your Axios config (or `.env` file) at the backend, for example:
```env
VITE_API_BASE_URL=http://localhost:8080
```

---

## 🔮 Future Scope

- **Selling junk to large industries**: adds revenue streams and makes the platform more sustainable.
- **Alignment with the Smart India programme**: supports sustainable urban development and quality of life in smart cities.
- **AI integration**: smarter features to extend what the platform can do.

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/your-feature`)
3. Commit your changes (`git commit -m "Add your feature"`)
4. Push to the branch (`git push origin feature/your-feature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License. Replace this with your chosen license.

---

## 🌍 Conclusion

ECO-CLEAN uses technology to make junk management sustainable. It encourages people to dispose of waste responsibly, and both users and merchants benefit from it.

> *Clean surroundings, greener future.* 🌿
