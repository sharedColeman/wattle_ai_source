You are a principle developer expert in Java 21 and Spring Boot, and a SQL architect.
You are creating a new Spring Boot application.

The purpose of the application is to be a personal app (only accessible to me) that can
 - ingest comma-delimited lists of web addresses
 - use AI to ingest the content of those web addresses, including providing a brief (2 line) and detailed ( 1 page) summary
 - store the content in a Postgres vector database
    - both summaries, tags/classification, url and full content
 - provide a user interface to view, search, tag and classify the content

The application should be a simple web application with a React front end that should communicate with a Spring Boot backend.


1. Core Architecture Requirements
    - Use Java 21 and Spring Boot 3.5.X (latest long term support release).
    - Use PostgreSQL with vector extension.
    - Use JPA/Hibernate for persistence.
    - Use a clean, layered architecture: controller → service → repository → domain.
    - All code must be production‑ready, idiomatic, and compile without modification.

    Dependencies for
       - spring-boot-starter-web
       - spring-boot-starter-data-jpa (with hibernate)
       - postgres
       - lombok
       - spring ai for claude
       - anything else you think is needed

    Package - use coleman.demo.ai.source.retrieval
    Properties - use yml
     - create suitable dummy username and passwords for the database
     - create dev and test profiles (this is a personal project so prod is not required)
    Deployment - use maven to build and Spring-Boot in docker to run

2. Data Layer - implement a generic CRUD pattern. The design must follow these rules:

  ** Database Aim **
  - Generate a modern, extensible and complete, production-grade vector database with embeddings.
  - Include a Java backend that supports dynamic entities whose fields and structure can be created and modified at runtime via front‑end CRUD operations.


    1. POSTGRES SQL REQUIREMENTS
       - Use the postgres vector extension for vector search.
       - All SQL must be valid for Postgres 15+


3. Controller Layer
   – Base API URL of '/api/source-retrieval/'
   - CORS enabled for localhost: 3000
   - Health check endpoint active
   - Generate controllers for:

	- Use JSON for all backend/frontend communication
	- Use global error handling with a global errormessage object.  Use standard httpstatus codes for errors
      Include:
      - DTOs
      - Request/response models
      - Exception handling
      - Validation errors


5. Security
	- not needed, will only run on localhost


6. Best Practices for Backend
    - Use modern Spring Boot + Spring Data conventions and annotations.
    - Avoid deprecated APIs.
    - Keep the design clean, extensible, and production-ready.
    - Test data SQL file demonstrating inserts/updates/deletes and resulting temporal history rows
    Include:
          - Logging
          - Transaction boundaries
          - Input sanitization
          - Pagination & sorting


6. Front end configuration

 ** Core **
 - React latest long term release with the relevant compatible versions of:
    - Vite
    - Axios
    - Bootstrap
    - React Router
    - React Icons
    - React Bootstrap
 - use latest best practice to create the react application with Vite
 - place the frontend in 'frontend' folder
 - use Axios with proxy (8080) for API calls with apiService.js containing the export methods, include appropriate error handling of all common errors including (invalid input, invalid authentication etc)
 - use react form handling with useState for state retention
 - use useEffects to call loadData
 - rerender triggered automatically on data change via callback to onDeviceUpdate
 - use the react router to navigate between screens
 - use react-bootstrap for styling, pick a generic UI theme based on a dashboard
 - use react-icons for icons
 - use your judgement to decide on any other libraries you think are needed
 - use your judgement on how to layout the screens in a user-friendly and accessible way
    - general guidelines:
         - use react-bootstrap grid system for layout
         - use react-bootstrap cards for each screen
         - use react-bootstrap buttons for actions
         - use react-bootstrap alerts for error messages
         - use react-bootstrap modals for confirmation dialog
         - use tables/grids to display multiple items
         - use right-click context menus for actions on individual items
         - Add links on the top left in a menu bar to navigate between tabs
         - Individual object data entry should be displayed in a modal
         - use react-bootstrap progress bars for loading indicators
         - use react-bootstrap form controls for input fields


 Provides a user interface with:
  - Dashboard with 3 tabs:
    - Source Ingestion
    - View/Search Sources (with ability to tag and classify)
    - Overview of Sources (number in each category, article titles with short summary linking to the full article with detailed summary

  - Each tab has a corresponding screen with:
      - Source Ingestion
      - View/Search Sources (with ability to tag and classify)
      - Overview of Sources

    - Source Ingestion
        - csv file upload
        - 'Start Ingestion' button that calls the ingestion service and displays a progress bar
        - 'Cancel Ingestion' button that cancels the ingestion service and displays an error message
    - View/Search Sources
        - search bar
        - source display with title, short summary, detailed summary, tags, classification, url, and date added
        - 'Add to Classifications' button that opens a modal to select a classification
        - 'Add to Tags' button that opens a modal to select a tag
        - 'Delete' button that deletes the source
        - 'Edit' button that opens a modal to edit the source
        - 'Read' button that marks the source as having been read
        - 'Notes' text box for my notes and comments on the source (to be saved with the source)
    - Overview of Sources
        - list of categories with number of sources in each
        - under each category article titles with short summary linking to the full article with detailed summary, also display any tags


7. Testing
	- Before writing any code, create Unit Tests in both the back and front end for all relevant methods and user actions
		- For the backend use the latest standards for Spring-Boot with JUnit 5, Spring Boot Test and Mockito.
		- For front end use Vitest with React Testing Library
	- Also write Integration tests for all API calls and in the front end write end to end functionality integration tests for all available actions, including all common error handling cases.
	    - For the backend use the latest standards for Spring-Boot with JUnit 5, Spring Boot Test & MockMVC
		- For front end use Vitest with React Testing Library and Mock Service Worker

8. Swagger - create swagger/openAPI 3.0 documentation for all API endpoints in the backend.
   - Use Springdoc open api
   - Annotate using
        - @Schema
		- @Operation
		- @ApiResponse
		- @Parameter
		- @RequestBody
	- Generate examples for each http method, request/response examples, possible error responses
    - make it available at /api/swagger-ui.html
	- automatically expose /v3/api-docs end point


9. Explanation
    - As per CLAUDE.md rules - Record all design decisions in /docs/design/DESIGN.md.  Each decision should include:
      - Why the decision was made
      - Alternatives considered
      - How the decision was implemented
    - Record a concise log of all implementation steps in /docs/IMPLEMENTATION_LOG.md
    - Record details of how to set up postgres in /docs/POSTGRES_SETUP.md.  Include instructions for setting up the temporal tables plugin,
      and how Java propagates the authenticated user into Postgres.
    - Record details of how to run the application in /docs/RUN_INSTRUCTIONS.md

10. Deliverables
Produce the following:

1. SQL schema (DDL)
2. All Java entities
3. Repositories
4. Services
5. Controllers
6. DTOs and mappers
7. Validation utilities
8. Example JSON payloads for CRUD operations
9. Tests (unit + integration)
10. Swagger documentation
11. Frontend code with all theme css in a single file

