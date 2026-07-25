# Graph Report - ATS  (2026-07-24)

## Corpus Check
- 185 files · ~40,331 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1851 nodes · 5192 edges · 74 communities (70 shown, 4 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 304 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `358198ff`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Admin Job Controller
- Company & Job Mapping/Repos
- Candidate Controller
- Job Application Mapping/Repos
- Recruiter Controller
- Admin Company Controller
- User Entity & Repositories
- Resume Controller
- Project Docs & Architecture
- Global Exception Handling & Config
- User Request/Response DTOs
- Auth Controller
- JWT Service
- Admin Application Controller
- Job Application Service
- Candidate Application Controller
- Admin User Controller
- Security Configuration
- Recruiter Application Controller
- Application Status Workflow
- Admin User Management
- Auth Service & User Mapper
- Maven Wrapper Script
- User Service Tests
- Application Flow Integration Tests
- CI/CD & Docker Config
- API Response Serialization Tests
- Spring Boot Application Entry
- Maven Project Coordinates
- Server Port Config
- Upload Directory Config
- InterviewFeedbackResponse
- ResourceNotFoundException
- InterviewFeedbackEntity
- Company
- InterviewResponse
- InterviewService
- GROUP API — ATS (Applicant Tracking System)
- Notification
- Candidate
- RecruiterAdapter.java
- CandidateRequest
- RecruiterResponse
- AdminInterviewController.java
- NotificationUseCase
- JobApplicationResponse
- RecruiterInterviewController.java
- NotificationService
- NotificationType
- JpaRepository
- NotificationEntity
- CandidateEntity
- InterviewUseCase
- InterviewController.java
- WebSocketAuthInterceptor
- WebSocketConfig
- AdminJobController
- CompanyEntity
- JobController
- Candidate Application API Endpoints (/api/applications)
- ATS Project (CLAUDE.md)
- UserResponse Schema
- PageableConfig.java
- StompPrincipal
- JobService.java
- JWT Authentication (access/refresh token)
- JobRequest
- NotificationEntity
- JobApplicationResponse
- AuditAction
- NotificationType
- ApiResponseSerializationTest.java
- UserServiceTest.java

## God Nodes (most connected - your core abstractions)
1. `ApiResponse` - 135 edges
2. `JobResponse` - 72 edges
3. `ResourceNotFoundException` - 62 edges
4. `InterviewResponse` - 59 edges
5. `JobApplicationResponse` - 56 edges
6. `UserResponse` - 42 edges
7. `CategoryResponse` - 41 edges
8. `CompanyResponse` - 41 edges
9. `JobApplicationService` - 41 edges
10. `Role` - 37 edges

## Surprising Connections (you probably didn't know these)
- `Candidate Apply Workflow (business.md)` --semantically_similar_to--> `Application Status State Machine`  [INFERRED] [semantically similar]
  business.md → DOCUMENT_API.md
- `Applications Junction Table (Candidate x Job)` --semantically_similar_to--> `JobApplicationResponse Schema`  [INFERRED] [semantically similar]
  README.md → DOCUMENT_API.md
- `Recruiter Features (README)` --semantically_similar_to--> `Recruiter Job API Endpoints (/api/recruiter/jobs)`  [INFERRED] [semantically similar]
  README.md → DOCUMENT_API.md
- `Candidate Features (README)` --semantically_similar_to--> `Candidate Application API Endpoints (/api/applications)`  [INFERRED] [semantically similar]
  README.md → DOCUMENT_API.md
- `Development Rules` --references--> `DOCUMENT_API.md — ATS REST API Documentation`  [AMBIGUOUS]
  CLAUDE.md → DOCUMENT_API.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **MySQL Infrastructure Across Environments (CI, Local, Production)** — _github_workflows_ci_mysql_service, docker_compose_mysql_service, src_main_resources_application_datasource [INFERRED 0.85]
- **Authentication Flow (JWT Issue/Validate/Refresh)** — business_auth_workflow, document_api_jwt_auth, src_main_resources_application_jwt_config, document_api_auth_endpoints [INFERRED 0.85]
- **Candidate Application Lifecycle** — business_candidate_apply_workflow, document_api_application_state_machine, document_api_applicationstatus_enum, readme_applications_junction_table [INFERRED 0.85]

## Communities (74 total, 4 thin omitted)

### Community 0 - "Admin Job Controller"
Cohesion: 0.24
Nodes (4): Override, Page, Pageable, JobService

### Community 1 - "Company & Job Mapping/Repos"
Cohesion: 0.11
Nodes (22): CategoryRepository, CategoryMapper, Mapper, Category, AllArgsConstructor, Getter, Setter, CategoryAdapter (+14 more)

### Community 2 - "Candidate Controller"
Cohesion: 0.07
Nodes (34): AdminCategoryController, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+26 more)

### Community 3 - "Job Application Mapping/Repos"
Cohesion: 0.11
Nodes (24): InterviewFeedbackRepository, InterviewFeedback, AllArgsConstructor, Getter, Setter, InterviewFeedbackView, InterviewFeedbackAdapter, Override (+16 more)

### Community 4 - "Recruiter Controller"
Cohesion: 0.12
Nodes (22): ResumeRepository, Component, ResumeMapper, AllArgsConstructor, Getter, Setter, Resume, Override (+14 more)

### Community 5 - "Admin Company Controller"
Cohesion: 0.08
Nodes (34): AdminCompanyController, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+26 more)

### Community 6 - "User Entity & Repositories"
Cohesion: 0.15
Nodes (10): AllArgsConstructor, Getter, Setter, User, Override, Page, Pageable, Repository (+2 more)

### Community 7 - "Resume Controller"
Cohesion: 0.09
Nodes (28): DeleteMapping, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+20 more)

### Community 8 - "Project Docs & Architecture"
Cohesion: 0.20
Nodes (15): Admin Company API Endpoints (/api/admin/companies), Admin Job API Endpoints (/api/admin/jobs), Admin User API Endpoints (/api/admin/users), ApiError Error Envelope, ApiResponse<T> Success Envelope, Public Company API Endpoints (/api/companies), CompanyResponse Schema, EmploymentType Enum (FULLTIME/PARTTIME) (+7 more)

### Community 9 - "Global Exception Handling & Config"
Cohesion: 0.08
Nodes (34): ConfigurationProperties, DataIntegrityViolationException, EnableConfigurationProperties, ExceptionHandler, HttpMessageNotReadableException, HttpStatus, InputStreamResource, MethodArgumentNotValidException (+26 more)

### Community 10 - "User Request/Response DTOs"
Cohesion: 0.06
Nodes (39): Pattern, AdminUserController, Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping (+31 more)

### Community 11 - "Auth Controller"
Cohesion: 0.19
Nodes (17): JobStatus, CLOSED, OPEN, PAUSED, AllArgsConstructor, Entity, Getter, NoArgsConstructor (+9 more)

### Community 12 - "JWT Service"
Cohesion: 0.20
Nodes (5): Claims, Key, Override, Service, JWTService

### Community 13 - "Admin Application Controller"
Cohesion: 0.22
Nodes (9): AdminApplicationController, DeleteMapping, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity (+1 more)

### Community 14 - "Job Application Service"
Cohesion: 0.17
Nodes (6): Override, Page, Pageable, Transactional, JobApplicationService, BusinessRuleException

### Community 15 - "Candidate Application Controller"
Cohesion: 0.17
Nodes (13): ApplicationController, Authentication, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+5 more)

### Community 16 - "Admin User Controller"
Cohesion: 0.05
Nodes (48): Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity, RestController (+40 more)

### Community 17 - "Security Configuration"
Cohesion: 0.20
Nodes (13): AbstractAuthenticationToken, Converter, CorsConfigurationSource, CORS Configuration, EnableMethodSecurity, HttpSecurity, JwtDecoder, SecurityFilterChain (+5 more)

### Community 18 - "Recruiter Application Controller"
Cohesion: 0.30
Nodes (9): Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity, RestController (+1 more)

### Community 19 - "Application Status Workflow"
Cohesion: 0.18
Nodes (11): ApplicationStatusRequest, Getter, Setter, ApplicationStatus, APPLICATION_CREATED, HIRED, INTERVIEW, OFFER (+3 more)

### Community 20 - "Admin User Management"
Cohesion: 0.12
Nodes (20): CompanyRepository, Mapper, Company, AllArgsConstructor, Getter, Setter, CompanyAdapter, Override (+12 more)

### Community 21 - "Auth Service & User Mapper"
Cohesion: 0.19
Nodes (15): AdminAuditLogController, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController, AuditLogResponse (+7 more)

### Community 22 - "Maven Wrapper Script"
Cohesion: 0.33
Nodes (6): mvnw script, clean(), die(), exec_maven(), set_java_home(), verbose()

### Community 23 - "User Service Tests"
Cohesion: 0.30
Nodes (7): JobRepository, JobView, Override, Page, Pageable, Repository, JobAdapter

### Community 24 - "Application Flow Integration Tests"
Cohesion: 0.43
Nodes (6): AutoConfigureMockMvc, MockMvc, SpringBootTest, ApplicationFlowIntegrationTest, ObjectMapper, Test

### Community 25 - "CI/CD & Docker Config"
Cohesion: 0.60
Nodes (5): CI Build Job (mvn clean package -DskipTests), Java CI with Maven Workflow, CI MySQL Service (mysql:8), Docker Compose MySQL Service (mysql:8.4), Spring Datasource Config

### Community 26 - "API Response Serialization Tests"
Cohesion: 0.05
Nodes (46): AuthController, PostMapping, RequestMapping, ResponseEntity, RestController, CandidateController, Authentication, GetMapping (+38 more)

### Community 32 - "InterviewFeedbackResponse"
Cohesion: 0.06
Nodes (44): AdminInterviewFeedbackController, DeleteMapping, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController (+36 more)

### Community 33 - "ResourceNotFoundException"
Cohesion: 0.07
Nodes (43): InterviewRepository, Interview, AllArgsConstructor, Getter, Setter, InterviewResult, CANCELLED, FAILED (+35 more)

### Community 34 - "InterviewFeedbackEntity"
Cohesion: 0.15
Nodes (16): AuditEntityType, APPLICATION, CANDIDATE, JOB, USER, AuditLogEntity, Entity, Getter (+8 more)

### Community 35 - "Company"
Cohesion: 0.23
Nodes (8): JobApplicationRepository, ResourceNotFoundException, JobApplicationView, Override, Page, Pageable, Repository, JobApplicationAdapter

### Community 36 - "InterviewResponse"
Cohesion: 0.13
Nodes (11): InterviewRequest, Getter, Setter, InterviewResponse, AllArgsConstructor, Getter, NoArgsConstructor, Setter (+3 more)

### Community 37 - "InterviewService"
Cohesion: 0.22
Nodes (8): InterviewService, InterviewRepository, JobApplicationRepository, Override, Page, Pageable, Service, Transactional

### Community 38 - "GROUP API — ATS (Applicant Tracking System)"
Cohesion: 0.07
Nodes (26): 10. Admin Job — `/api/admin/jobs`, 11. Admin Company — `/api/admin/companies`, 12. Application — Candidate — `/api/applications`, 13. Application — Recruiter — `/api/recruiter/applications`, 14. Application — Admin — `/api/admin/applications`, 15. Admin User — `/api/admin/users`, 16. Notification — `/api/notifications`, 17. Interview — Candidate — `/api/interviews` (+18 more)

### Community 39 - "Notification"
Cohesion: 0.17
Nodes (14): NotificationRepository, Mapper, Mapping, NotificationMapper, AllArgsConstructor, Getter, Setter, Notification (+6 more)

### Community 40 - "Candidate"
Cohesion: 0.25
Nodes (8): AuditLogRepository, AuditLogView, AuditLogAdapter, Override, Page, Pageable, Repository, SpringDataAuditLogRepository

### Community 41 - "RecruiterAdapter.java"
Cohesion: 0.28
Nodes (8): AuditLogService, AuditLogRepository, CurrentActorPort, Override, Page, Pageable, Service, Transactional

### Community 42 - "CandidateRequest"
Cohesion: 0.11
Nodes (24): CandidateRepository, CandidateMapper, Mapper, Candidate, AllArgsConstructor, Getter, Setter, CandidateView (+16 more)

### Community 43 - "RecruiterResponse"
Cohesion: 0.06
Nodes (48): AdminJobController, Authentication, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+40 more)

### Community 44 - "AdminInterviewController.java"
Cohesion: 0.21
Nodes (10): AdminInterviewController, DeleteMapping, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+2 more)

### Community 45 - "NotificationUseCase"
Cohesion: 0.22
Nodes (10): Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity, RestController (+2 more)

### Community 46 - "JobApplicationResponse"
Cohesion: 0.27
Nodes (8): AllArgsConstructor, Getter, NoArgsConstructor, Setter, JobApplicationResponse, Page, Pageable, JobApplicationUseCase

### Community 47 - "RecruiterInterviewController.java"
Cohesion: 0.26
Nodes (11): Authentication, DeleteMapping, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+3 more)

### Community 48 - "NotificationService"
Cohesion: 0.24
Nodes (9): SimpMessagingTemplate, NotificationRepository, Override, Page, Pageable, Service, Transactional, UserRepository (+1 more)

### Community 49 - "NotificationType"
Cohesion: 0.16
Nodes (14): AllArgsConstructor, Getter, NoArgsConstructor, Setter, NotificationResponse, Page, Pageable, NotificationType (+6 more)

### Community 50 - "JpaRepository"
Cohesion: 0.18
Nodes (12): Mapper, Mapping, JobApplicationMapper, InterviewRepository, JobApplicationRepository, JobRepository, ResumeRepository, Service (+4 more)

### Community 51 - "NotificationEntity"
Cohesion: 0.18
Nodes (13): RefreshTokenRepository, Override, Repository, RefreshTokenAdapter, AllArgsConstructor, Builder, Entity, Getter (+5 more)

### Community 52 - "CandidateEntity"
Cohesion: 0.23
Nodes (9): Role, ADMIN, CANDIDATE, RECRUITER, EntityGraph, Override, Page, Pageable (+1 more)

### Community 53 - "InterviewUseCase"
Cohesion: 0.28
Nodes (3): InterviewUseCase, Page, Pageable

### Community 54 - "InterviewController.java"
Cohesion: 0.28
Nodes (8): InterviewController, Authentication, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController

### Community 55 - "WebSocketAuthInterceptor"
Cohesion: 0.19
Nodes (14): JpaRepository, RecruiterRepository, CompanyMapper, Mapper, UserMapper, CategoryRepository, JobRepository, Service (+6 more)

### Community 56 - "WebSocketConfig"
Cohesion: 0.23
Nodes (7): ChannelInterceptor, Message, MessageChannel, Component, Override, WebSocketAuthInterceptor, StompHeaderAccessor

### Community 57 - "AdminJobController"
Cohesion: 0.33
Nodes (7): Mapper, Mapping, JobMapper, AllArgsConstructor, Getter, Setter, Job

### Community 58 - "CompanyEntity"
Cohesion: 0.29
Nodes (8): ChannelRegistration, EnableWebSocketMessageBroker, MessageBrokerRegistry, Configuration, Override, WebSocketConfig, StompEndpointRegistry, WebSocketMessageBrokerConfigurer

### Community 59 - "JobController"
Cohesion: 0.47
Nodes (3): InterviewResultRequest, Getter, Setter

### Community 60 - "Candidate Application API Endpoints (/api/applications)"
Cohesion: 0.27
Nodes (11): Admin Application API Endpoints (/api/admin/applications), Candidate Application API Endpoints (/api/applications), Application Status State Machine, ApplicationStatus Enum, JobApplicationResponse Schema, Ownership Access Returns 404 Not 403, Recruiter Application API Endpoints (/api/recruiter/applications), Applications Junction Table (Candidate x Job) (+3 more)

### Community 61 - "ATS Project (CLAUDE.md)"
Cohesion: 0.33
Nodes (7): Clean/Hexagonal Architecture, ATS Project (CLAUDE.md), Graphify Usage Rules, Package Structure, Development Rules, Technology Stack, No Automated Testing Rule

### Community 62 - "UserResponse Schema"
Cohesion: 0.33
Nodes (7): AccessTokenResponse Schema, Auth API Endpoints (/api/auth), LoginResponse Schema, Recruiter API Endpoints (/api/recruiters), RecruiterResponse Schema, User API Endpoints (/api/users), UserResponse Schema

### Community 63 - "PageableConfig.java"
Cohesion: 0.48
Nodes (5): EnableSpringDataWebSupport, PageableHandlerMethodArgumentResolverCustomizer, Bean, Configuration, PageableConfig

### Community 64 - "StompPrincipal"
Cohesion: 0.40
Nodes (3): Principal, Override, StompPrincipal

### Community 65 - "JobService.java"
Cohesion: 0.27
Nodes (8): AllArgsConstructor, Builder, Entity, Getter, NoArgsConstructor, Setter, Table, UserEntity

### Community 66 - "JWT Authentication (access/refresh token)"
Cohesion: 0.40
Nodes (5): Auth Workflow (business.md), Candidate Apply Workflow (business.md), JWT Authentication (access/refresh token), Role Enum (ADMIN/RECRUITER/CANDIDATE), JWT Config (secret-key, access/refresh expiration)

### Community 67 - "JobRequest"
Cohesion: 0.40
Nodes (5): Candidate API Endpoints (/api/candidates), CandidateResponse Schema, Resume API Endpoints (/api/resumes), ResumeResponse Schema, Candidate Features (README)

### Community 68 - "NotificationEntity"
Cohesion: 0.18
Nodes (11): Modifying, AllArgsConstructor, Entity, Getter, NoArgsConstructor, Setter, Table, NotificationEntity (+3 more)

### Community 69 - "JobApplicationResponse"
Cohesion: 0.33
Nodes (7): AuditLogMapper, Mapper, Mapping, AuditLog, AllArgsConstructor, Getter, Setter

### Community 70 - "AuditAction"
Cohesion: 0.12
Nodes (15): AuditAction, APPLICATION_CREATED, APPLICATION_DELETED, APPLICATION_STATUS_CHANGED, CANDIDATE_CREATED, CANDIDATE_UPDATED, JOB_CREATED, JOB_DELETED (+7 more)

### Community 71 - "NotificationType"
Cohesion: 0.39
Nodes (5): CurrentActorPort, CurrentActorAdapter, Component, Jwt, Override

### Community 72 - "ApiResponseSerializationTest.java"
Cohesion: 0.54
Nodes (6): AuthService, PasswordEncoder, RefreshTokenRepository, Service, Transactional, UserRepository

### Community 75 - "UserServiceTest.java"
Cohesion: 0.48
Nodes (5): ExtendWith, ObjectMapper, PasswordEncoder, UserRepository, UserServiceTest

## Ambiguous Edges - Review These
- `Development Rules` → `DOCUMENT_API.md — ATS REST API Documentation`  [AMBIGUOUS]
  CLAUDE.md · relation: references

## Knowledge Gaps
- **89 isolated node(s):** `com.example:ats`, `APPLICATION_CREATED`, `SCREENING`, `INTERVIEW`, `OFFER` (+84 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **4 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **What is the exact relationship between `Development Rules` and `DOCUMENT_API.md — ATS REST API Documentation`?**
  _Edge tagged AMBIGUOUS (relation: references) - confidence is low._
- **Why does `ApiResponse` connect `RecruiterResponse` to `InterviewFeedbackResponse`, `Candidate Controller`, `Admin Company Controller`, `Resume Controller`, `Global Exception Handling & Config`, `User Request/Response DTOs`, `AdminInterviewController.java`, `Admin Application Controller`, `Candidate Application Controller`, `Admin User Controller`, `RecruiterInterviewController.java`, `Recruiter Application Controller`, `Auth Service & User Mapper`, `InterviewController.java`, `API Response Serialization Tests`?**
  _High betweenness centrality (0.233) - this node is a cross-community bridge._
- **Why does `ResourceNotFoundException` connect `Company` to `Admin Job Controller`, `Company & Job Mapping/Repos`, `Candidate Controller`, `Job Application Mapping/Repos`, `Recruiter Controller`, `Admin Company Controller`, `User Entity & Repositories`, `Global Exception Handling & Config`, `JWT Service`, `Job Application Service`, `Admin User Controller`, `Admin User Management`, `User Service Tests`, `ResourceNotFoundException`, `Notification`, `Candidate`, `CandidateRequest`, `JpaRepository`, `NotificationEntity`, `WebSocketAuthInterceptor`, `ApiResponseSerializationTest.java`?**
  _High betweenness centrality (0.155) - this node is a cross-community bridge._
- **Why does `Role` connect `CandidateEntity` to `JobService.java`, `InterviewFeedbackEntity`, `JobApplicationResponse`, `User Entity & Repositories`, `NotificationType`, `User Request/Response DTOs`, `UserServiceTest.java`, `JWT Service`, `Auth Service & User Mapper`, `API Response Serialization Tests`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **What connects `com.example:ats`, `APPLICATION_CREATED`, `SCREENING` to the rest of the system?**
  _89 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Company & Job Mapping/Repos` be split into smaller, more focused modules?**
  _Cohesion score 0.11025641025641025 - nodes in this community are weakly interconnected._
- **Should `Candidate Controller` be split into smaller, more focused modules?**
  _Cohesion score 0.07496194824961948 - nodes in this community are weakly interconnected._