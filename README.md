# Hotel NIVAS — Hotel Management System (HMS)

A modern full-stack Hotel Management & Booking System built with **Spring Boot** (Java 25 / MySQL) on the backend and **React 19 + Vite** on the frontend.

## 🏨 Project Structure

```
├── Backend of Hotel/
│   └── hms/                   # Spring Boot REST API (Port 8080)
│       ├── src/               # Controllers, Entities, Repositories, Services
│       ├── pom.xml            # Maven Configuration
│       └── ...
└── Frontend of Hotel/
    └── hotel-booking-management-system/ # React + Vite Frontend (Port 5173)
        ├── src/               # React Components, Pages, APIs, Styles
        ├── public/            # Assets and images
        └── vite.config.js     # Dev server proxy (/api -> :8080)
```

## ✨ Key Features
- **Luxury Guest Portal:** Real-time room booking, voucher receipts, order room services, stay cancellation, and profile management.
- **Executive Admin & Staff Dashboard:** KPI metrics, room occupancy, live revenue analytics, housekeeping & maintenance logs.
- **Full CRUD Management:** Bookings, Guests, Rooms, Services, Payments, Staff, and Housekeeping.
- **RESTful Architecture:** Built on Spring Boot Data JPA with MySQL database.
- **Theme Support:** Modern Light & Dark mode support across both Guest Portal and Admin Panel.

## 🚀 Running the Project Locally

### 1. Backend (Spring Boot)
Ensure MySQL is running on `localhost:3306` with database `hotel_booking_test`.
```powershell
cd "Backend of Hotel/hms"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw spring-boot:run
```

### 2. Frontend (React + Vite)
```powershell
cd "Frontend of Hotel/hotel-booking-management-system"
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.
