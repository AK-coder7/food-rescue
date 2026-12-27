# Food Rescue

Restaurants often have surplus food. Food Rescue lets them post it, so NGOs can claim it before it expires.

## Features
- Post food with a name, quantity and expiry time
- View and claim available food
- Only one NGO can claim each listing
- Expired food cannot be claimed
- Automated test with 10 simultaneous claims
- Register and log in as a restaurant or an NGO
- Passwords stored as BCrypt hashes
- Only restaurants can post, and only NGOs can claim

## Tech stack
- React (Vite)
- Java 21, Spring Boot, Spring Data JPA
- H2 database

## How to run
Backend:

```
cd backend
.\mvnw.cmd spring-boot:run
```

Frontend (second terminal):

```
cd frontend
npm install
npm run dev
```

Open http://localhost:5173

## Planned
- Live updates with Node.js
- Notifications with .NET
- Docker and Azure deployment
- Admin verification of restaurants and NGOs