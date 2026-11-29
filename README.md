** BloodConnect – Blood Donation Management System**

** About the Project**

BloodConnect is a web-based Blood Donation Management System designed to connect blood donors with recipients who need blood. The system helps manage donor information, search for donors based on blood group and location, manage blood requests, track donation history, and handle donor assignments through an admin dashboard.

The main aim of this project is to make the process of finding blood donors easier, faster, and more organized.

** Problem Statement**

Finding suitable blood donors during emergencies is often difficult due to the lack of a centralized system. Traditional methods of searching for donors through phone calls, social media, or manual records can consume valuable time.

BloodConnect addresses this problem by providing a centralized platform where donors and recipients can interact, donors can be searched based on blood group and location, and administrators can manage donor records and blood donation requests.

** Proposed Solution**

BloodConnect provides a web-based platform with three main roles:

- Donor: Can register, manage personal details, view requests, and check availability.
- Recipient: Can search for suitable donors and submit blood requests.
- Admin: Can manage donors, recipients, blood requests, donor availability, assignments, and donation records.

** Features**

- Donor Registration and Management
- Recipient Registration and Management
- Blood Group-Based Donor Search
- Location-Based Donor Search
- Donor Availability Status Management
- Blood Request Management
- Donor Assignment Management
- Donation History Tracking
- Donation Count Management
- Admin Dashboard
- Donor and Recipient Management
- Centralized Blood Donation Records

** Technologies Used**
```
Technology| Purpose
Java| Backend programming
Spring Boot| Backend framework
Spring MVC| Web request handling
Spring Data JPA| Database operations
Hibernate| ORM
MySQL| Database
HTML| Web page structure
CSS| Web page styling
JavaScript| Frontend interactivity
Thymeleaf| Server-side templates
Maven| Build and dependency management
```
** Project Architecture**
The project follows a layered architecture:

1. Presentation Layer – HTML, CSS, JavaScript and Thymeleaf.
2. Controller Layer – Handles web requests and responses.
3. Service Layer – Implements business logic.
4. Repository Layer – Handles database interactions.
5. Database Layer – MySQL stores donor, recipient, request and donation information.

** System Workflow**

1. Donors and recipients register in the system.
2. Donors provide their blood group and location details.
3. Recipients search for donors according to their requirements.
4. Recipients submit blood requests.
5. Admin reviews requests and manages donor assignments.
6. Donor availability is updated according to the assignment status.
7. Completed donations are recorded and donation history is maintained.

** Modules**

**1. Donor Module**

- Donor registration
- Donor profile management
- Blood group details
- Location details
- Availability status
- Donation history

**2. Recipient Module**

- Recipient registration
- Blood requirement details
- Donor search
- Blood request management
- Request status tracking

**3. Admin Module**

- Admin dashboard
- Donor management
- Recipient management
- Blood request management
- Donor assignment
- Availability management
- Donation tracking

**4. Donor Search Module**

- Search donors by blood group
- Search donors by location
- View available donors

**5. Donation Management Module**

- Record completed donations
- Track donation count
- Maintain donation history
- Manage donor status

** Database**

Database Management System: MySQL

The database is used to maintain information such as:

- Donor details
- Recipient details
- Blood groups
- Blood requests
- Donor availability
- Donation records
- Assignment details
- User login information

«The actual database table names and structure depend on the entities implemented in the project.»

** How to Run the Project**

** Prerequisites**

- Java JDK (version compatible with the project)
- MySQL Server
- Maven (or the included Maven Wrapper)
- Web browser

Step 1: Clone the Repository

git clone https://github.com/YOUR-USERNAME/BloodConnect.git

Step 2: Navigate to the Project Folder

cd BloodConnect

Step 3: Configure MySQL

Start MySQL Server and create the database required by the application.

Update the database configuration in:

"src/main/resources/application.properties"

Configure your database URL, username and password.

Example:

spring.datasource.url=jdbc:mysql://localhost:3306/bloodconnect
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=update

«Use the configuration already present in your project and replace the example credentials with your own. Never upload your actual database password to GitHub.»

Step 4: Run the Application

On Windows:

mvnw.cmd spring-boot:run

If Maven is installed:

mvn spring-boot:run

Step 5: Open the Application

Open your browser and visit:

http://localhost:8080

 Project Structure
```
BloodConnect/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── [Java source files]
│   │   ├── resources/
│   │   │   ├── templates/
│   │   │   ├── static/
│   │   │   │   ├── css/
│   │   │   │   ├── js/
│   │   │   │   └── images/
│   │   │   └── application.properties
│   │   └── ...
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```
«The structure above is a general representation. The exact folders and filenames may vary based on the implementation.»

** Security Considerations**

- Protect administrator access.
- Do not expose database credentials.
- Validate user inputs.
- Protect sensitive donor information.
- Confirm blood compatibility and donation eligibility with qualified healthcare professionals.

** Future Enhancements**

- Email and SMS notifications
- OTP-based authentication
- GPS-based donor discovery
- Mobile application
- Blood bank integration
- Automated donor eligibility reminders
- Improved reporting and analytics
- Enhanced authentication and security

 ** Project Purpose**

This project was developed as an academic/software development project to demonstrate web application development, database management, backend integration, user management, and CRUD operations using Java and Spring Boot.

** Project: BloodConnect – Blood Donation Management System**

** License**

This project is intended for educational and demonstration purposes. A license can be added if the project is intended for public reuse.
