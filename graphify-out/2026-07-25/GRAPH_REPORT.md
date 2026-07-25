# Graph Report - ATS  (2026-07-25)

## Corpus Check
- 193 files · ~41,771 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1906 nodes · 5304 edges · 87 communities (83 shown, 4 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 308 edges (avg confidence: 0.8)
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
- CompanyEntity
- LoginResponse
- UserServiceTest.java
- JobRequest
- ResumeEntity
- CandidateRequest
- InterviewResponse
- ApiResponseSerializationTest.java
- OtpRedisAdapter
- JobResponse
- ResendOtpRequest
- VerifyOtpRequest
- AccessTokenResponse
- OtpConfig.java

## God Nodes (most connected - your core abstractions)
1. `ApiResponse` - 137 edges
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

## Communities (87 total, 4 thin omitted)

### Community 0 - "Admin Job Controller"
Cohesion: 0.17
Nodes (8): CategoryRepository, JobRepository, Override, Page, Pageable, Service, Transactional, JobService

### Community 1 - "Company & Job Mapping/Repos"
Cohesion: 0.10
Nodes (31): JobRepository, EmploymentType, FULLTIME, PARTTIME, AllArgsConstructor, Getter, Setter, Job (+23 more)

### Community 2 - "Candidate Controller"
Cohesion: 0.15
Nodes (12): AdminCategoryController, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+4 more)

### Community 3 - "Job Application Mapping/Repos"
Cohesion: 0.21
Nodes (12): CategoryResponse, AllArgsConstructor, Getter, NoArgsConstructor, Setter, CategoryService, CategoryRepository, Override (+4 more)

### Community 4 - "Recruiter Controller"
Cohesion: 0.17
Nodes (12): AdminUserController, Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity (+4 more)

### Community 5 - "Admin Company Controller"
Cohesion: 0.08
Nodes (34): AdminCompanyController, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+26 more)

### Community 6 - "User Entity & Repositories"
Cohesion: 0.06
Nodes (38): RefreshTokenRepository, Mapper, AllArgsConstructor, Getter, Setter, User, Override, Repository (+30 more)

### Community 7 - "Resume Controller"
Cohesion: 0.09
Nodes (29): DeleteMapping, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+21 more)

### Community 8 - "Project Docs & Architecture"
Cohesion: 0.20
Nodes (15): Admin Company API Endpoints (/api/admin/companies), Admin Job API Endpoints (/api/admin/jobs), Admin User API Endpoints (/api/admin/users), ApiError Error Envelope, ApiResponse<T> Success Envelope, Public Company API Endpoints (/api/companies), CompanyResponse Schema, EmploymentType Enum (FULLTIME/PARTTIME) (+7 more)

### Community 9 - "Global Exception Handling & Config"
Cohesion: 0.08
Nodes (33): DataIntegrityViolationException, ExceptionHandler, HttpMessageNotReadableException, InputStreamResource, MethodArgumentNotValidException, PropertyReferenceException, RestControllerAdvice, FileDownloadController (+25 more)

### Community 10 - "User Request/Response DTOs"
Cohesion: 0.13
Nodes (17): Logger, Pattern, AllArgsConstructor, Getter, NoArgsConstructor, Setter, UserResponse, OtpUseCase (+9 more)

### Community 11 - "Auth Controller"
Cohesion: 0.15
Nodes (15): Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity, RestController (+7 more)

### Community 12 - "JWT Service"
Cohesion: 0.05
Nodes (41): ChannelInterceptor, ChannelRegistration, Claims, EnableWebSocketMessageBroker, JavaMailSender, Key, Message, MessageBrokerRegistry (+33 more)

### Community 13 - "Admin Application Controller"
Cohesion: 0.22
Nodes (9): AdminApplicationController, DeleteMapping, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity (+1 more)

### Community 14 - "Job Application Service"
Cohesion: 0.21
Nodes (5): Override, Page, Pageable, Transactional, JobApplicationService

### Community 15 - "Candidate Application Controller"
Cohesion: 0.17
Nodes (13): ApplicationController, Authentication, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+5 more)

### Community 16 - "Admin User Controller"
Cohesion: 0.15
Nodes (19): AllArgsConstructor, Getter, NoArgsConstructor, Setter, RecruiterResponse, Mapper, RecruiterMapper, Override (+11 more)

### Community 17 - "Security Configuration"
Cohesion: 0.20
Nodes (13): AbstractAuthenticationToken, Converter, CorsConfigurationSource, CORS Configuration, EnableMethodSecurity, HttpSecurity, JwtDecoder, SecurityFilterChain (+5 more)

### Community 18 - "Recruiter Application Controller"
Cohesion: 0.30
Nodes (9): Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity, RestController (+1 more)

### Community 19 - "Application Status Workflow"
Cohesion: 0.16
Nodes (11): ApplicationStatusRequest, Getter, Setter, ApplicationStatus, APPLICATION_CREATED, HIRED, INTERVIEW, OFFER (+3 more)

### Community 20 - "Admin User Management"
Cohesion: 0.18
Nodes (12): CompanyRepository, CompanyMapper, Mapper, Company, AllArgsConstructor, Getter, Setter, CompanyAdapter (+4 more)

### Community 21 - "Auth Service & User Mapper"
Cohesion: 0.16
Nodes (20): AdminAuditLogController, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController, AuditLogResponse (+12 more)

### Community 22 - "Maven Wrapper Script"
Cohesion: 0.33
Nodes (6): mvnw script, clean(), die(), exec_maven(), set_java_home(), verbose()

### Community 23 - "User Service Tests"
Cohesion: 0.17
Nodes (13): Authentication, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+5 more)

### Community 24 - "Application Flow Integration Tests"
Cohesion: 0.43
Nodes (6): AutoConfigureMockMvc, MockMvc, SpringBootTest, ApplicationFlowIntegrationTest, ObjectMapper, Test

### Community 25 - "CI/CD & Docker Config"
Cohesion: 0.60
Nodes (5): CI Build Job (mvn clean package -DskipTests), Java CI with Maven Workflow, CI MySQL Service (mysql:8), Docker Compose MySQL Service (mysql:8.4), Spring Datasource Config

### Community 26 - "API Response Serialization Tests"
Cohesion: 0.22
Nodes (9): AuthController, PostMapping, RequestMapping, ResponseEntity, RestController, Getter, RefreshTokenRequest, AuthUseCase (+1 more)

### Community 32 - "InterviewFeedbackResponse"
Cohesion: 0.06
Nodes (44): AdminInterviewFeedbackController, DeleteMapping, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController (+36 more)

### Community 33 - "ResourceNotFoundException"
Cohesion: 0.05
Nodes (55): InterviewFeedbackRepository, InterviewRepository, ResourceNotFoundException, Interview, AllArgsConstructor, Getter, Setter, InterviewFeedback (+47 more)

### Community 34 - "InterviewFeedbackEntity"
Cohesion: 0.15
Nodes (15): Role, ADMIN, CANDIDATE, RECRUITER, AuditLogEntity, Entity, Getter, NoArgsConstructor (+7 more)

### Community 35 - "Company"
Cohesion: 0.07
Nodes (41): JobApplicationRepository, ResumeRepository, Component, ResumeMapper, AllArgsConstructor, Getter, Setter, Resume (+33 more)

### Community 36 - "InterviewResponse"
Cohesion: 0.13
Nodes (12): PostMapping, InterviewRequest, Getter, Setter, InterviewResponse, AllArgsConstructor, Getter, NoArgsConstructor (+4 more)

### Community 37 - "InterviewService"
Cohesion: 0.19
Nodes (8): InterviewService, InterviewRepository, JobApplicationRepository, Override, Page, Pageable, Service, Transactional

### Community 38 - "GROUP API — ATS (Applicant Tracking System)"
Cohesion: 0.07
Nodes (26): 10. Admin Job — `/api/admin/jobs`, 11. Admin Company — `/api/admin/companies`, 12. Application — Candidate — `/api/applications`, 13. Application — Recruiter — `/api/recruiter/applications`, 14. Application — Admin — `/api/admin/applications`, 15. Admin User — `/api/admin/users`, 16. Notification — `/api/notifications`, 17. Interview — Candidate — `/api/interviews` (+18 more)

### Community 39 - "Notification"
Cohesion: 0.20
Nodes (10): NotificationRepository, AllArgsConstructor, Getter, Setter, Notification, Override, Page, Pageable (+2 more)

### Community 40 - "Candidate"
Cohesion: 0.20
Nodes (12): AuditLogRepository, AuditLog, AllArgsConstructor, Getter, Setter, AuditLogView, AuditLogAdapter, Override (+4 more)

### Community 41 - "RecruiterAdapter.java"
Cohesion: 0.20
Nodes (11): AuditLogMapper, Mapper, Mapping, AuditLogService, AuditLogRepository, CurrentActorPort, Override, Page (+3 more)

### Community 42 - "CandidateRequest"
Cohesion: 0.17
Nodes (15): CandidateRepository, CandidateMapper, Mapper, UserMapper, Candidate, AllArgsConstructor, Getter, Setter (+7 more)

### Community 43 - "RecruiterResponse"
Cohesion: 0.34
Nodes (3): Page, Pageable, JobUseCase

### Community 44 - "AdminInterviewController.java"
Cohesion: 0.25
Nodes (9): AdminInterviewController, DeleteMapping, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity (+1 more)

### Community 45 - "NotificationUseCase"
Cohesion: 0.22
Nodes (10): Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity, RestController (+2 more)

### Community 46 - "JobApplicationResponse"
Cohesion: 0.27
Nodes (8): AllArgsConstructor, Getter, NoArgsConstructor, Setter, JobApplicationResponse, Page, Pageable, JobApplicationUseCase

### Community 47 - "RecruiterInterviewController.java"
Cohesion: 0.22
Nodes (15): Authentication, DeleteMapping, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+7 more)

### Community 48 - "NotificationService"
Cohesion: 0.23
Nodes (10): SimpMessagingTemplate, NotificationMapper, NotificationRepository, Override, Page, Pageable, Service, Transactional (+2 more)

### Community 49 - "NotificationType"
Cohesion: 0.16
Nodes (14): AllArgsConstructor, Getter, NoArgsConstructor, Setter, NotificationResponse, Page, Pageable, NotificationType (+6 more)

### Community 50 - "JpaRepository"
Cohesion: 0.16
Nodes (12): Mapper, Mapping, JobApplicationMapper, InterviewRepository, JobApplicationRepository, JobRepository, ResumeRepository, Service (+4 more)

### Community 51 - "NotificationEntity"
Cohesion: 0.17
Nodes (7): CandidateService, CandidateRepository, Override, Page, Pageable, Service, Transactional

### Community 52 - "CandidateEntity"
Cohesion: 0.21
Nodes (9): HttpStatus, CandidateController, Authentication, GetMapping, Page, Pageable, RequestMapping, ResponseEntity (+1 more)

### Community 53 - "InterviewUseCase"
Cohesion: 0.20
Nodes (6): InterviewResultRequest, Getter, Setter, InterviewUseCase, Page, Pageable

### Community 54 - "InterviewController.java"
Cohesion: 0.28
Nodes (8): InterviewController, Authentication, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController

### Community 55 - "WebSocketAuthInterceptor"
Cohesion: 0.25
Nodes (7): RecruiterRepository, Override, Page, Pageable, Repository, RecruiterAdapter, SpringDataRecruiterRepository

### Community 56 - "WebSocketConfig"
Cohesion: 0.16
Nodes (10): AdminJobController, Authentication, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+2 more)

### Community 57 - "AdminJobController"
Cohesion: 0.60
Nodes (3): Mapper, Mapping, JobMapper

### Community 58 - "CompanyEntity"
Cohesion: 0.21
Nodes (11): CandidateEntity, AllArgsConstructor, Entity, Getter, NoArgsConstructor, Setter, Table, EntityGraph (+3 more)

### Community 59 - "JobController"
Cohesion: 0.18
Nodes (12): CategoryRepository, CategoryMapper, Mapper, Category, AllArgsConstructor, Getter, Setter, CategoryAdapter (+4 more)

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
Cohesion: 0.29
Nodes (7): GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController, JobController

### Community 66 - "JWT Authentication (access/refresh token)"
Cohesion: 0.40
Nodes (5): Auth Workflow (business.md), Candidate Apply Workflow (business.md), JWT Authentication (access/refresh token), Role Enum (ADMIN/RECRUITER/CANDIDATE), JWT Config (secret-key, access/refresh expiration)

### Community 67 - "JobRequest"
Cohesion: 0.40
Nodes (5): Candidate API Endpoints (/api/candidates), CandidateResponse Schema, Resume API Endpoints (/api/resumes), ResumeResponse Schema, Candidate Features (README)

### Community 68 - "NotificationEntity"
Cohesion: 0.25
Nodes (9): Mapper, Mapping, AllArgsConstructor, Entity, Getter, NoArgsConstructor, Setter, Table (+1 more)

### Community 69 - "JobApplicationResponse"
Cohesion: 0.23
Nodes (11): AllArgsConstructor, Entity, Getter, NoArgsConstructor, Setter, Table, RecruiterEntity, EntityGraph (+3 more)

### Community 70 - "AuditAction"
Cohesion: 0.13
Nodes (15): AuditAction, APPLICATION_CREATED, APPLICATION_DELETED, APPLICATION_STATUS_CHANGED, CANDIDATE_CREATED, CANDIDATE_UPDATED, JOB_CREATED, JOB_DELETED (+7 more)

### Community 71 - "NotificationType"
Cohesion: 0.39
Nodes (5): CurrentActorPort, CurrentActorAdapter, Component, Jwt, Override

### Community 72 - "ApiResponseSerializationTest.java"
Cohesion: 0.14
Nodes (12): PatchMapping, PostMapping, CandidateRequest, Getter, Setter, CandidateResponse, AllArgsConstructor, Getter (+4 more)

### Community 73 - "CompanyEntity"
Cohesion: 0.24
Nodes (10): CompanyEntity, AllArgsConstructor, Entity, Getter, NoArgsConstructor, Setter, Table, Page (+2 more)

### Community 74 - "LoginResponse"
Cohesion: 0.29
Nodes (7): Getter, LoginRequest, AllArgsConstructor, Getter, NoArgsConstructor, Setter, LoginResponse

### Community 75 - "UserServiceTest.java"
Cohesion: 0.60
Nodes (5): ExtendWith, ObjectMapper, PasswordEncoder, UserRepository, UserServiceTest

### Community 76 - "JobRequest"
Cohesion: 0.21
Nodes (10): CategoryController, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController, CategoryUseCase (+2 more)

### Community 77 - "ResumeEntity"
Cohesion: 0.16
Nodes (12): Authentication, PatchMapping, RequestMapping, ResponseEntity, RestController, UserController, ChangePasswordRequest, Getter (+4 more)

### Community 78 - "CandidateRequest"
Cohesion: 0.24
Nodes (10): CategoryEntity, AllArgsConstructor, Entity, Getter, NoArgsConstructor, Setter, Table, Page (+2 more)

### Community 79 - "InterviewResponse"
Cohesion: 0.31
Nodes (6): JpaRepository, Modifying, Page, Pageable, Query, SpringDataNotificationRepository

### Community 80 - "ApiResponseSerializationTest.java"
Cohesion: 0.60
Nodes (3): ApiResponseSerializationTest, ObjectMapper, Test

### Community 81 - "OtpRedisAdapter"
Cohesion: 0.33
Nodes (5): OtpRepository, Override, Repository, OtpRedisAdapter, StringRedisTemplate

### Community 82 - "JobResponse"
Cohesion: 0.48
Nodes (5): AllArgsConstructor, Getter, NoArgsConstructor, Setter, JobResponse

### Community 83 - "ResendOtpRequest"
Cohesion: 0.83
Nodes (3): Getter, Setter, ResendOtpRequest

### Community 84 - "VerifyOtpRequest"
Cohesion: 0.83
Nodes (3): Getter, Setter, VerifyOtpRequest

### Community 85 - "AccessTokenResponse"
Cohesion: 0.83
Nodes (3): AccessTokenResponse, AllArgsConstructor, Getter

### Community 86 - "OtpConfig.java"
Cohesion: 0.83
Nodes (3): Configuration, EnableConfigurationProperties, OtpConfig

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
- **Why does `ApiResponse` connect `RecruiterInterviewController.java` to `Candidate Controller`, `Recruiter Controller`, `Admin Company Controller`, `Resume Controller`, `Global Exception Handling & Config`, `Auth Controller`, `Admin Application Controller`, `Candidate Application Controller`, `Recruiter Application Controller`, `Auth Service & User Mapper`, `User Service Tests`, `API Response Serialization Tests`, `InterviewFeedbackResponse`, `InterviewResponse`, `AdminInterviewController.java`, `CandidateEntity`, `InterviewController.java`, `WebSocketConfig`, `JobService.java`, `ApiResponseSerializationTest.java`, `LoginResponse`, `JobRequest`, `ResumeEntity`, `ApiResponseSerializationTest.java`?**
  _High betweenness centrality (0.206) - this node is a cross-community bridge._
- **Why does `ResourceNotFoundException` connect `ResourceNotFoundException` to `Admin Job Controller`, `Company & Job Mapping/Repos`, `Job Application Mapping/Repos`, `Company`, `Admin Company Controller`, `User Entity & Repositories`, `Notification`, `Candidate`, `Global Exception Handling & Config`, `CandidateRequest`, `JWT Service`, `Job Application Service`, `JpaRepository`, `Admin User Management`, `WebSocketAuthInterceptor`, `JobController`?**
  _High betweenness centrality (0.178) - this node is a cross-community bridge._
- **Why does `Role` connect `InterviewFeedbackEntity` to `Recruiter Controller`, `User Entity & Repositories`, `NotificationType`, `Candidate`, `User Request/Response DTOs`, `JWT Service`, `NotificationEntity`, `Auth Service & User Mapper`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **What connects `com.example:ats`, `APPLICATION_CREATED`, `SCREENING` to the rest of the system?**
  _89 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Company & Job Mapping/Repos` be split into smaller, more focused modules?**
  _Cohesion score 0.1001984126984127 - nodes in this community are weakly interconnected._
- **Should `Candidate Controller` be split into smaller, more focused modules?**
  _Cohesion score 0.14814814814814814 - nodes in this community are weakly interconnected._