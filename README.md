# MyShow - Movie Ticket Booking Backend

A robust, highly concurrent RESTful backend service for a movie ticket booking platform. Built with Java and Spring Boot, this application handles everything from user authentication to concurrent seat locking and payment processing.

## 🚀 Key Features

* **Secure Authentication:** Implements stateless authentication using JSON Web Tokens (JWT) with dedicated login and refresh token endpoints.
* **Role-Based Access Control:** Differentiates permissions between standard users and administrators using a defined `Roles` enum and Spring Security.
* **Concurrent Seat Locking:** Utilizes Redis for distributed locks (`SeatLockRedisService`) to prevent double-booking of seats during high-traffic ticket sales, validated by concurrent testing modules.
* **Payment Gateway Integration:** Seamlessly integrates with Razorpay for secure payment order generation and verification.
* **Automated Task Scheduling:** Features a `BookingCleanupScheduler` to automatically release locked seats if a payment is not completed within the allotted time.
* **Comprehensive Entity Management:** Full CRUD operations for Movies, Screens, Shows, Seats, and Users via standard REST controllers.

## 🛠️ Tech Stack & Architecture

* **Framework:** Java / Spring Boot
* **Build Tool:** Maven (Includes `mvnw` wrapper for environment consistency)
* **Security:** Spring Security + JWT 
* **Caching & Concurrency:** Redis 
* **Payments:** Razorpay API
* **Data Transfer:** Structured Request/Response DTO pattern (e.g., `BookingRequestDTO`, `PaymentResultDTO`) to maintain clean API contracts.

## 📂 Project Structure

The codebase follows a clean, modular Spring Boot architecture:

* `/Controllers`: Exposes REST endpoints (`AdminController`, `BookingController`, `MovieController`, etc.).
* `/Services`: Contains core business logic, including `AuthService`, `BookingService`, and `SeatLockRedisService`.
* `/Repositories`: Spring Data JPA interfaces for database interactions.
* `/Models`: Database entities such as `Booking`, `Movies`, `Payment`, `Screen`, and `Users`.
* `/Security`: Configurations and filters for JWT validation.
* `/config`: System-level configurations for Redis, Razorpay, and Security.
* `/DTO` & `/Enum`: Data structures for API payloads and status enumerations (e.g., `BookingStatus`, `PaymentStatus`).

## ⚙️ Getting Started

### Prerequisites
* Java Development Kit (JDK) 17+
* Redis Server (Running locally or accessible via network)
* A Relational Database (e.g., MySQL) or MongoDB based on configuration
* Razorpay API Keys

### Setup Instructions

1. **Clone the repository:**
   ```bash
   git clone [https://github.com/ayushkumar290/myshow.git](https://github.com/ayushkumar290/myshow.git)
   cd myshow

2. **Configure Environment Variables:**
   * Navigate to `src/main/resources/`.  
   * Copy `application-example.properties` to `application.properties`.  
   * Fill in your database credentials, Redis host/port, JWT secret, and Razorpay API keys.  
3. **Build the Project:** Use the provided Maven wrapper to build the application.  
   ```bash
   ./mvnw clean install
