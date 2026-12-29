

\# Student Class Diagram



Name: Kemal Emre Sarın



Student ID: 20222012



Course: AII003 - Principles of Software Engineering



\## Project Description



This project is about converting a Student class diagram into

Java code. The Student class keeps student information and

allows students to register and drop courses.



\## Class Diagram



```mermaid

classDiagram

&#x20;   class Student {

&#x20;       -int studentId

&#x20;       -String name

&#x20;       -String department

&#x20;       -List\~String\~ courses

&#x20;       +Student(int studentId, String name, String department)

&#x20;       +getStudentId() int

&#x20;       +getName() String

&#x20;       +getDepartment() String

&#x20;       +getCourses() List\~String\~

&#x20;       +registerCourse(String course) boolean

&#x20;       +dropCourse(String course) boolean

&#x20;       +displayInfo() void

&#x20;   }

```



\## Design to Code



The attributes in the class diagram are private variables

in Java. The operations are public methods.



The constructor creates a student with an ID, name and

department. An ArrayList is used to store the courses.



In the Main class, I create a student object and test the

program by adding and removing courses.



## Student API

Run the API from the project folder with JDK 21.

```bash
javac Student.java StudentAPI.java
java StudentAPI
```

Open http://127.0.0.1:8080/student to see the sample student. The server runs on this computer only. It uses its own Student object, so it does not share the GUI's course list.

In a second terminal, try these commands in order. The request body is a plain course code.

```bash
curl -d AII003 http://127.0.0.1:8080/courses
curl http://127.0.0.1:8080/courses
curl -X PUT -d ENG202 http://127.0.0.1:8080/courses/AII003
curl -X DELETE http://127.0.0.1:8080/courses/ENG202
```

POST adds AII003, GET lists it, PUT replaces it with ENG202 and DELETE drops ENG202. In Windows PowerShell, use `curl.exe` for these commands. Press Ctrl+C in the server terminal to stop it. Restarting clears the courses.

## Student GUI

I used Java Swing to add a form for the Student class. To run it, open a terminal in the project folder with JDK 21 installed.

```bash
javac Student.java StudentGUI.java
java StudentGUI
```

Enter the student ID, name and department, then click **Create Student**. Type a course code like AII003 and click **Add Course**. To remove a course, select it in the list and click **Drop Course**.

The form works with one student at a time. Starting a new student or closing the window clears the current record.

\## How to Run



Compile the code:



```bash

javac -encoding UTF-8 Student.java Main.java

```



Run the program:



```bash

java Main

```



\## Resources



\- AII003 Software Design Specification lecture notes

\- Java Documentation: https://docs.oracle.com/en/java/



