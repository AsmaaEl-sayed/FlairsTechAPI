# OrangeHRM API Automation

REST Assured automation project for OrangeHRM Candidate Management APIs.

## Project Overview

This project demonstrates how to automate OrangeHRM recruitment module APIs using REST Assured in Java. It covers:

1. **Step 1**: Add a candidate through web APIs
2. **Step 2**: Delete a candidate through web APIs

Target URL: https://opensource-demo.orangehrmlive.com/web/index.php/recruitment/viewCandidates

## Tech Stack

- **Java 17**: Programming language
- **Maven**: Build and dependency management
- **REST Assured 5.4.0**: REST API testing framework
- **TestNG 7.9.0**: Test framework
- **Jackson**: JSON serialization/deserialization
- **Lombok**: Boilerplate code reduction
- **SLF4J**: Logging framework
- **Allure**: Test reporting (optional)

## Project Structure

```
orangehrm-api-automation/
├── pom.xml                          # Maven configuration
├── testng.xml                       # TestNG suite configuration
├── README.md                        # This file
└── src/
    ├── main/
    │   ├── java/com/orangehrm/
    │   │   ├── Main.java            # Main runner class
    │   │   ├── api/
    │   │   │   ├── AuthenticationApi.java  # Authentication handler
    │   │   │   ├── BaseApi.java            # Base API utilities
    │   │   │   └── CandidateApi.java       # Candidate CRUD operations
    │   │   ├── config/
    │   │   │   └── ConfigManager.java      # Configuration management
    │   │   └── models/
    │   │       ├── Candidate.java          # Candidate model
    │   │       ├── CandidateRequest.java   # Request model
    │   │       └── DeleteRequest.java      # Delete request model
    │   └── resources/
    │       ├── config.properties           # Configuration properties
    │       └── simplelogger.properties     # Logging configuration
    └── test/
        └── java/com/orangehrm/tests/
            └── CandidateApiTest.java       # Test class
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Internet connection (to access the demo site)

## Setup & Installation

1. **Clone/Navigate to the project**:
   ```bash
   cd orangehrm-api-automation
   ```

2. **Install dependencies**:
   ```bash
   mvn clean install -DskipTests
   ```

## Running the Tests

### Option 1: Run Main Class (Standalone Execution)

```bash
mvn compile exec:java -Dexec.mainClass="com.orangehrm.Main"
```

### Option 2: Run TestNG Tests

```bash
mvn test
```

### Option 3: Run Specific Test Class

```bash
mvn test -Dtest=CandidateApiTest
```

### Option 4: Run with TestNG XML

```bash
mvn test -DsuiteXmlFile=testng.xml
```

## Test Scenarios

### 1. Add Candidate (testAddCandidate)
- Creates a new candidate with:
  - First Name, Middle Name, Last Name
  - Email (unique)
  - Contact Number
  - Keywords
  - Comments
  - Date of Application
  - Consent to Keep Data
- Verifies successful creation (HTTP 200/201)
- Extracts candidate ID for subsequent operations

### 2. Delete Candidate (testDeleteCandidate)
- Uses the candidate ID from Step 1
- Sends DELETE request to remove the candidate
- Verifies successful deletion (HTTP 200/204)

### 3. Verify Deletion (testVerifyCandidateDeletion)
- Attempts to fetch the deleted candidate
- Verifies the candidate is no longer accessible

## Configuration

Edit `src/main/resources/config.properties`:

```properties
# OrangeHRM Configuration
base.url=https://opensource-demo.orangehrmlive.com
api.base.url=https://opensource-demo.orangehrmlive.com/web/index.php/api/v2

# Credentials (Demo site credentials)
username=Admin
password=admin123
```

## API Endpoints Used

| Operation | Method | Endpoint |
|-----------|--------|----------|
| Get Candidates | GET | `/api/v2/recruitment/candidates` |
| Add Candidate | POST | `/api/v2/recruitment/candidates` |
| Get Candidate | GET | `/api/v2/recruitment/candidates/{id}` |
| Delete Candidates | DELETE | `/api/v2/recruitment/candidates` |

## Sample Request Bodies

### Add Candidate Request
```json
{
  "firstName": "John",
  "middleName": "Robert",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "contactNumber": "+1-555-0123",
  "keywords": "Java, Automation",
  "comment": "Test candidate",
  "dateOfApplication": "2024-01-15",
  "consentToKeepData": true
}
```

### Delete Candidate Request
```json
{
  "ids": [123]
}
```

## Reports

After running tests, you can generate Allure reports:

```bash
# Run tests
mvn test

# Generate Allure report
mvn allure:serve
```

## Troubleshooting

1. **Authentication Failed**:
   - Verify the demo site is accessible
   - Check credentials in config.properties
   - The demo site may reset data periodically

2. **SSL Certificate Issues**:
   - REST Assured handles SSL by default
   - If issues persist, add relaxed HTTPS validation in code

3. **Connection Timeout**:
   - Increase timeout values in config.properties
   - Check internet connectivity

## Notes

- The OrangeHRM demo site (opensource-demo.orangehrmlive.com) may reset data periodically
- Default credentials: Username: `Admin`, Password: `admin123`
- The API uses session-based authentication with cookies

## License

This project is for educational/testing purposes.

