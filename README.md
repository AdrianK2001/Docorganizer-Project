# DocOrganizer

## Project Description

DocOrganizer is a Java application that automatically organizes documents.
The program monitors a folder and sorts files into different categories based on their name or content.

This project was developed as a final thesis project in software development.

---

# Features

* Real-time folder monitoring
* Automatic file organization
* Document categorization
* PDF file reading support
* Configurable settings via JSON

---

# Technologies Used

This project is built using:

* Java
* Maven
* Apache PDFBox (for reading PDF files)
* Jackson (for JSON configuration)

---

# Project Structure

```
DocOrganizer
│
├─ pom.xml
├─ README.md
│
└─ src
   └─ main
      ├─ java
      │   └─ com/docorganizer
      │       ├─ Main.java
      │       ├─ services
      │       ├─ logic
      │       └─ config
      │
      └─ resources
          └─ config.json
```

---

# Installation

### 1. Clone the repository

```
git clone <repository-url>
```

### 2. Navigate to the project folder

```
cd DocOrganizer
```

### 3. Build the project

```
mvn clean install
```

---

# Running the Application

Start the program using:

```
mvn exec:java -Dexec.mainClass="com.docorganizer.Main"
```

Or run `Main.java` directly from your IDE.

---

# Configuration

The application uses a configuration file:

```
src/main/resources/config.json
```

Example:

```
{
  "watchFolder": "watch",
  "organizedFolder": "organized"
}
```

* **watchFolder** – folder that the program monitors
* **organizedFolder** – folder where files will be sorted

---

# How the Program Works

1. The program starts and reads the configuration.
2. A file watcher monitors the selected folder.
3. When a new file appears:

   * the file is analyzed
   * a category is determined
   * the file is moved to the appropriate folder

Example:

```
watch/
   invoice.pdf
```

becomes:

```
organized/Finance/invoice.pdf
```

---

# Testing the Application

You can test the system by:

1. Starting the program
2. Placing files in the `watch` folder
3. Verifying that files are moved to the correct category

---

# Future Improvements

Possible future improvements include:

* GUI for viewing organized documents
* Database support
* AI-based document classification
* Web interface

---

# Author

Developed by:
Adrian Kaczor

Final thesis project in software development.
