# 🏢 Employee Management System

A robust, role-based employee management web application built with **Java EE**, **Servlets**, **JSP**, and **JDBC**. This enterprise application enables administrators to manage employee records while providing employees with secure, read-only access to their profiles.

---

## ✨ Features

### Admin Features
- 📋 Full CRUD operations on employee records
- 📄 Paginated employee list with sorting capabilities
- 📧 Automated email notifications on record creation/update
- 🔑 Secure role-based access control

### Employee Features
- 👤 View personal profile information
- 🔒 Read-only access to account data
- 🚪 Secure session-based authentication

---

## 🛠️ Technology Stack

| Layer | Technology |
|-------|-----------|
| **Frontend** | JSP, JSTL, HTML5, CSS3 |
| **Backend** | Java 17, Jakarta Servlets 5.0 |
| **Database** | MySQL 8.x |
| **Data Access** | JDBC with PreparedStatements |
| **Build Tool** | Apache Maven 3.9.x |
| **Server** | Apache Tomcat 10.1.x |
| **Email** | JavaMail API (Gmail SMTP) |
| **IDE** | VS Code with Java Extensions |

---

## 📋 Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17 LTS** or **Java 21 LTS** ([Download](https://adoptium.net/))
- **Apache Maven 3.9.x** ([Download](https://maven.apache.org/download.cgi))
- **MySQL 8.x** ([Download](https://dev.mysql.com/downloads/mysql/))
- **Apache Tomcat 10.1.x** ([Download](https://tomcat.apache.org/download-10.cgi))
- **VS Code** with Extension Pack for Java ([Download](https://code.visualstudio.com/))

---

## 🚀 Getting Started

### 1. Clone the Repository
```bash
git clone https://github.com/pauldev-hub/JDBC.git
cd JDBC/EmployeeManagementSystem
```

### 2. Configure MySQL Database

Create the database and tables:
```sql
CREATE DATABASE ems_db;
USE ems_db;

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'EMPLOYEE') NOT NULL
);

CREATE TABLE employees (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    department VARCHAR(50),
    salary DECIMAL(10, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insert admin user
INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN');
```

### 3. Configure Environment Variables

**Update `src/main/java/com/ems/util/DBUtil.java`:**
```java
private static final String URL      = "jdbc:mysql://localhost:3306/ems_db?useSSL=false&serverTimezone=UTC";
private static final String USERNAME = "root";          // Your MySQL username
private static final String PASSWORD = "yourpassword";  // Your MySQL password
```

**Update `src/main/java/com/ems/util/EmailUtil.java`:**
```java
private static final String FROM_EMAIL   = "your.ems.app@gmail.com";
private static final String APP_PASSWORD = "xxxx xxxx xxxx xxxx";  // Google App Password
```

### 4. Build the Application
```bash
mvn clean package
```

This generates `target/EmployeeManagementSystem.war`

### 5. Deploy to Tomcat

**Option A: Using PowerShell (Windows)**
```powershell
$env:CATALINA_HOME = "C:\apache-tomcat-10.1.24"; $env:JAVA_HOME = "C:\Program Files\Java\jdk-17"; & "$env:CATALINA_HOME\bin\shutdown.bat" 2>&1; Start-Sleep -Seconds 3; Remove-Item "$env:CATALINA_HOME\webapps\EmployeeManagementSystem" -Recurse -Force -ErrorAction SilentlyContinue; Remove-Item "$env:CATALINA_HOME\work\Catalina\localhost\EmployeeManagementSystem" -Recurse -Force -ErrorAction SilentlyContinue; Copy-Item "c:\JDBC\EmployeeManagementSystem\target\EmployeeManagementSystem.war" "$env:CATALINA_HOME\webapps\" -Force; & "$env:CATALINA_HOME\bin\startup.bat" 2>&1; Start-Sleep -Seconds 10; Write-Host "App ready at http://localhost:8080/EmployeeManagementSystem/login"
```

**Option B: Manual Deployment**
```bash
# Copy WAR to Tomcat
cp target/EmployeeManagementSystem.war $CATALINA_HOME/webapps/

# Restart Tomcat
$CATALINA_HOME/bin/shutdown.sh  # Linux/macOS
$CATALINA_HOME/bin/startup.sh   # Linux/macOS
```

### 6. Access the Application
Open your browser and navigate to:
```
http://localhost:8080/EmployeeManagementSystem/login
```

**Demo Credentials:**
- Username: `admin`
- Password: `admin123`

---

## 📁 Project Structure

```
EmployeeManagementSystem/
├── src/main/
│   ├── java/com/ems/
│   │   ├── model/
│   │   │   └── Employee.java              (Data model)
│   │   ├── util/
│   │   │   ├── DBUtil.java                (Database connection manager)
│   │   │   ├── EmailUtil.java             (Email notification service)
│   │   │   └── EmsDbJdbcManager.java      (JDBC management)
│   │   ├── dao/
│   │   │   └── EmployeeDAO.java           (Data access layer)
│   │   └── servlet/
│   │       ├── LoginServlet.java          (Authentication)
│   │       ├── LogoutServlet.java         (Session termination)
│   │       ├── AdminServlet.java          (CRUD operations)
│   │       └── EmployeeServlet.java       (Employee profile view)
│   └── webapp/
│       ├── WEB-INF/
│       │   └── web.xml                    (Servlet configuration)
│       ├── css/
│       │   └── style.css                  (Global styling)
│       ├── login.jsp                      (Login page)
│       ├── admin-dashboard.jsp            (Admin panel)
│       ├── employee-dashboard.jsp         (Employee profile)
│       ├── add-employee.jsp               (Add record form)
│       ├── edit-employee.jsp              (Edit record form)
│       └── error.jsp                      (Error handling)
├── pom.xml                                (Maven configuration)
└── README.md                              (This file)
```

---

## 🔐 Authentication & Authorization

The system uses **session-based authentication**:
1. Users log in with username and password
2. Server validates credentials against the `users` table
3. Role is stored in `HttpSession` (ADMIN or EMPLOYEE)
4. Protected pages check session validity before rendering
5. Sessions expire after 30 minutes of inactivity

---

## 🐛 Troubleshooting

### Tomcat Won't Start
- **Issue:** `java.net.BindException: Address already in use`
  - **Solution:** Change the port in `$CATALINA_HOME/conf/server.xml` or kill the process on port 8080

### Java Version Incompatibility
- **Issue:** `UnsupportedClassVersionError` or Tomcat startup failures
  - **Solution:** Use Java 17 or 21 LTS (avoid Java 25+)

### Database Connection Errors
- **Issue:** `SQLException: Access denied for user`
  - **Solution:** Verify MySQL is running and credentials in `DBUtil.java` are correct

### Email Notifications Not Working
- **Issue:** Email not sending after add/update
  - **Solution:** Verify Gmail App Password is correct and 2FA is enabled on the Gmail account

### Catalina Logs
View Tomcat logs for detailed error information:
```bash
tail -f $CATALINA_HOME/logs/catalina.out  # Linux/macOS
Get-Content $CATALINA_HOME\logs\catalina.out -Wait  # PowerShell
```

---

## 📚 Development Guide

### Adding a New Feature
1. Create the DAO method in `EmployeeDAO.java`
2. Add servlet logic in the appropriate Servlet
3. Create or update JSP view
4. Test with both admin and employee roles

### Database Migrations
Always test schema changes on a fresh `ems_db` database before committing.

### Code Style
- Follow Java naming conventions
- Use meaningful variable names
- Add Javadoc comments for public methods
- Keep JSP files free of business logic

---

## 📝 License

This project is open-source and available under the MIT License.

---

## 👨‍💻 Author

**Pratyush Paul**  
GitHub: [@pauldev-hub](https://github.com/pauldev-hub)

---

## 🤝 Contributing

Contributions are welcome! Please feel free to submit pull requests or open issues for bugs and feature requests.

---

## 📞 Support

For issues or questions, please open an issue on the [GitHub repository](https://github.com/pauldev-hub/JDBC/issues).
