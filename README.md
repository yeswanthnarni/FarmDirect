  FarmDirect

FarmDirect is a full-stack web application that enables farmers to sell their agricultural products directly to buyers without intermediaries. The platform helps farmers set their own prices, manage products, and receive orders directly from customers.

  Features

Farmer
- Register and Login
- Add, Update, and Delete Products
- Set Product Prices
- Manage Product Inventory
- View Incoming Orders

 Buyer
- Register and Login
- Browse Available Products
- Add Products to Cart
- Place Orders
- View Order History

 Admin
- Verify Farmer Accounts
- Manage Users
- Monitor Products and Orders

🛠️ Tech Stack

- Java
- Spring Boot
- Spring Security
- Thymeleaf
- MySQL
- Spring Data JPA (Hibernate)
- Maven
- Git & GitHub

📂 Project Structure

```text
src/main/java/com/farmermarket
├── controller
├── service
├── repository
├── entity
├── config
└── security
```

 ⚙️ Installation

 1. Clone the Repository

```bash
git clone https://github.com/yeswanthnarni/FarmDirect.git
```

### 2. Configure MySQL Database

Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/farmerdb
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

### 4. Open in Browser

```text
http://localhost:8080
```

 🎯 Project Objective

The objective of FarmDirect is to eliminate the dependency on middlemen and create a transparent marketplace where farmers can directly connect with buyers and receive fair prices for their products.

 🔐 Security Features

- Spring Security Authentication
- Role-Based Access Control
- Separate Dashboards for Admin, Farmer, and Buyer
- Secure Login and Logout Functionality

👨‍💻 Author

**Yeswanth Narni**

- LinkedIn: https://www.linkedin.com/in/yeswanth-narni
- GitHub: https://github.com/yeswanthnarni

---
⭐ If you like this project, feel free to star the repository.
