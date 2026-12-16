# Hotel Room Booking System

A Java-based Hotel Room Booking System that allows users to manage hotel room reservations through a simple application. The project uses Java and MySQL for database connectivity.

## Features

- View available hotel rooms.
- Book hotel rooms.
- Manage room booking information.
- Store and retrieve booking details.
- Connect to a MySQL database using JDBC.

## Technologies Used

- **Programming Language:** Java
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **JDBC Driver:** MySQL Connector/J

## Project Structure

```text
JAVAPROJ/
│
├── HotelRoomBookingSystem.java
├── .gitignore
├── README.md
│
└── lib/
    └── mysql-connector-j-26.10.0.jar
```

## Requirements

Before running the project, install:

1. Java JDK
2. MySQL Server
3. MySQL Connector/J (included in the `lib` folder)

## How to Run

### 1. Clone the repository

```bash
git clone https://github.com/Mehakdeep06/Hotel_Booking_Project.git
```

### 2. Open the project folder

Open the downloaded `Hotel_Booking_Project` folder in VS Code.

### 3. Configure MySQL

- Start your MySQL server.
- Create the required database.
- Update the database name, username, password and connection URL in the Java source code according to your MySQL configuration.

### 4. Compile the Java program

On Windows, run:

```bash
javac -cp ".;lib/mysql-connector-j-26.10.0.jar" HotelRoomBookingSystem.java
```

### 5. Run the program

```bash
java -cp ".;lib/mysql-connector-j-26.10.0.jar" HotelRoomBookingSystem
```

## Future Improvements

- Add a graphical user interface.
- Implement user authentication.
- Add online payment functionality.
- Improve room availability management.
- Generate booking receipts and reports.

## Author

**Mehakdeep Singh**

GitHub: https://github.com/Mehakdeep06