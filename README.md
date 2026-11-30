# Student Enrollment System

## Description
A desktop-based Student Enrollment System developed using Java Swing and JsonPowerDB to manage student enrollment records through a user-friendly graphical interface.

## Technologies Used
- Java
- Java Swing
- JsonPowerDB
- Gson Library
- REST API
- Apache NetBeans IDE

## Database Details
- Database Name: SCHOOL-DB
- Relation Name: STUDENT-TABLE
- Primary Key: Roll-No

## Features
- Student enrollment form
- Student record lookup using roll number
- Save new student records
- Update existing student records
- Reset form
- Mandatory field validation
- Date validation
- Database API integration
- Error handling

## Benefits of Using JsonPowerDB
- Schema-free database architecture
- Simple REST API integration
- JSON-based data storage
- Reduced database configuration
- Simplified database operations

## How to Run the Project
1. Clone the GitHub repository.
2. Open the project in Apache NetBeans.
3. Add the Gson library if required.
4. Configure the JPDB_TOKEN environment variable with a valid JsonPowerDB connection token.
5. Clean and build the project.
6. Run StudentEnrollmentForm.java.

## Project Status
The graphical user interface and database integration code have been implemented, and the project builds successfully. End-to-end database testing is pending due to an SSL certificate validation issue in the Java environment.

## Release History
- Version 1.0.0: Initial implementation of the Student Enrollment System.