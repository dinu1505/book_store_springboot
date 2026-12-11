# BookHaven – Online Book Shop

An online book shopping application developed using **Spring Boot, PostgreSQL, Thymeleaf, and Bootstrap**.

BookHaven provides a platform where customers can browse books, manage shopping carts, place orders, and make payments. It also includes dedicated Admin and Super Admin dashboards for managing the bookstore.

## Technologies Used

### Backend
- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate

### Frontend
- HTML5
- CSS3
- Bootstrap 5.3.3
- Thymeleaf
- JavaScript

### Database
- PostgreSQL

### Development Tools
- Eclipse IDE
- Maven
- Git and GitHub

## Main Features

### Customer Features
- Customer registration and login.
- Secure authentication and authorization.
- Browse and search books.
- Browse books by category.
- View book details and ratings.
- Add books to shopping cart.
- Manage shopping cart items.
- Checkout and place orders.
- Multiple payment methods.
- View order history and order details.
- Submit book reviews and ratings.
- Manage customer profile.
- Change password.
- Submit complaints.
- Contact the bookstore.

### Admin Features
- Admin dashboard with summary information.
- Manage books (add, edit, and soft delete).
- Restore deleted books.
- Manage book categories.
- Restore deleted categories.
- Manage customer accounts.
- Search and manage orders.
- Update order statuses.
- Manage payments.
- Search and filter payment records.
- Process payment refunds.
- View refund history.
- Manage customer complaints.
- Manage contact messages.
- View notifications.
- Suspend and restore customer accounts.

### Super Admin Features
- Super Admin dashboard.
- Manage system users.
- Manage user roles.
- View audit logs.
- Search and filter audit records.
- View audit log details.
- Export audit logs as CSV.
- Separate account password management.

## User Roles

BookHaven supports three main user roles:

| Role | Description |
|---|---|
| CUSTOMER | Browse books, purchase books, manage orders and submit reviews. |
| ADMIN | Manage books, categories, customers, orders, payments and other bookstore operations. |
| SUPER_ADMIN | Manage users, roles and system audit records. |

## Payment Methods

BookHaven supports the following payment methods:

- Card Payment
- Bank Transfer
- Cash on Delivery

**Note:** Card and bank transfer payments are simulated for this project. This application does not process real financial transactions.

## Account Suspension

BookHaven includes a customer account suspension feature.

- Admins can suspend customer accounts.
- Suspended customers can log in during the permitted two-day access period to view their account and existing orders.
- Suspended customers cannot shop or place new orders.
- Customers can submit complaints regarding account suspension.

## Soft Delete Functionality

BookHaven uses soft deletion for books and categories.

Instead of permanently deleting records from the database, the application marks them as inactive.

- Deleted books can be restored.
- Deleted categories can be restored.
- Historical order information is preserved.
- Inactive books and categories are hidden from public browsing.

## Installation and Setup

Follow these steps to run BookHaven locally.

### 1. Clone the Repository

```bash
git clone https://github.com/dinu1505/book_store_springboot.git
```

### 2. Open the Project

Open the project in Eclipse IDE as an existing Maven project.

### 3. Create the PostgreSQL Database

Create a PostgreSQL database named:

```sql
CREATE DATABASE bookhaven_db;
```

### 4. Configure Database Connection

Create or update `application.properties` inside:

`src/main/resources/`

Add your own database configuration:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/bookhaven_db
spring.datasource.username=YOUR_DATABASE_USERNAME
spring.datasource.password=YOUR_DATABASE_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

Replace the username and password with your local PostgreSQL credentials.

**Security:** Never upload database passwords or other private credentials to GitHub.

### 5. Run the Application

Run the Spring Boot application from Eclipse using the main application class.

Alternatively, use Maven:

```bash
mvn spring-boot:run
```

### 6. Open the Application

Open your browser and visit:

```text
http://localhost:8080
```

## Project Structure

```text
bookshop/
│
├── src/main/java/com/bookhaven/
│   ├── controller/
│   ├── model/
│   ├── repository/
│   ├── service/
│   └── config/
│
├── src/main/resources/
│   ├── static/
│   │   ├── css/
│   │   ├── js/
│   │   └── images/
│   │
│   ├── templates/
│   │   ├── admin/
│   │   ├── auth/
│   │   ├── books/
│   │   ├── categories/
│   │   ├── complaints/
│   │   ├── orders/
│   │   └── super-admin/
│   │
│   └── application.properties
│
└── pom.xml
```

## Future Improvements

- Integration with a real payment gateway.
- Email notifications for order updates.
- Improved reporting and analytics.
- Additional customer features.
- Deployment to a cloud hosting platform.

## Author

**BookHaven – Online Book Shop**

Developed as a personal full-stack web development project using Java Spring Boot and PostgreSQL.

## License

This project is available for learning and personal development purposes.
