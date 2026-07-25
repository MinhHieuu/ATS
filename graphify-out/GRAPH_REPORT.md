# Graph Report - ATS  (2026-07-25)

## Corpus Check
- 192 files · ~41,415 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1904 nodes · 5302 edges · 80 communities (76 shown, 4 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 306 edges (avg confidence: 0.8)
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
- NotificationEntity
- AuditAction
- NotificationType
- ApiResponseSerializationTest.java
- LoginResponse
- UserServiceTest.java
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
- `Applications Junction Table (Candidate x Job)` --semantically_similar_to--> `JobApplicationResponse Schema`  [INFERRED] [semantically similar]
  README.md → DOCUMENT_API.md
- `Candidate Features (README)` --semantically_similar_to--> `Candidate API Endpoints (/api/candidates)`  [INFERRED] [semantically similar]
  README.md → DOCUMENT_API.md
- `Candidate Features (README)` --semantically_similar_to--> `Resume API Endpoints (/api/resumes)`  [INFERRED] [semantically similar]
  README.md → DOCUMENT_API.md
- `Recruiter Features (README)` --semantically_similar_to--> `Recruiter Job API Endpoints (/api/recruiter/jobs)`  [INFERRED] [semantically similar]
  README.md → DOCUMENT_API.md
- `Admin Features (README)` --semantically_similar_to--> `Admin Job API Endpoints (/api/admin/jobs)`  [INFERRED] [semantically similar]
  README.md → DOCUMENT_API.md

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **MySQL Infrastructure Across Environments (CI, Local, Production)** — _github_workflows_ci_mysql_service, docker_compose_mysql_service, src_main_resources_application_datasource [INFERRED 0.85]

## Communities (80 total, 4 thin omitted)

### Community 0 - "Admin Job Controller"
Cohesion: 0.14
Nodes (11): Mapper, Mapping, JobMapper, CategoryRepository, JobRepository, Override, Page, Pageable (+3 more)

### Community 1 - "Company & Job Mapping/Repos"
Cohesion: 0.06
Nodes (53): CategoryRepository, JobRepository, CategoryMapper, Mapper, Category, AllArgsConstructor, Getter, Setter (+45 more)

### Community 2 - "Candidate Controller"
Cohesion: 0.07
Nodes (34): AdminCategoryController, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+26 more)

### Community 3 - "Job Application Mapping/Repos"
Cohesion: 0.12
Nodes (24): InterviewFeedbackRepository, InterviewFeedback, AllArgsConstructor, Getter, Setter, InterviewFeedbackView, InterviewFeedbackAdapter, Override (+16 more)

### Community 4 - "Recruiter Controller"
Cohesion: 0.16
Nodes (14): JavaMailSender, OtpMailSender, SecureRandom, OtpMailSender, OtpRepository, Override, Service, UserRepository (+6 more)

### Community 5 - "Admin Company Controller"
Cohesion: 0.08
Nodes (34): AdminCompanyController, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+26 more)

### Community 6 - "User Entity & Repositories"
Cohesion: 0.15
Nodes (11): AllArgsConstructor, Getter, Setter, User, Override, Page, Pageable, Repository (+3 more)

### Community 7 - "Resume Controller"
Cohesion: 0.08
Nodes (31): DeleteMapping, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping, ResponseEntity (+23 more)

### Community 8 - "Project Docs & Architecture"
Cohesion: 0.23
Nodes (7): ChannelInterceptor, Message, MessageChannel, Component, Override, WebSocketAuthInterceptor, StompHeaderAccessor

### Community 9 - "Global Exception Handling & Config"
Cohesion: 0.07
Nodes (35): DataIntegrityViolationException, ExceptionHandler, HttpMessageNotReadableException, HttpStatus, InputStreamResource, MethodArgumentNotValidException, PropertyReferenceException, Region (+27 more)

### Community 10 - "User Request/Response DTOs"
Cohesion: 0.06
Nodes (39): Logger, Pattern, AdminUserController, Authentication, GetMapping, Page, Pageable, PatchMapping (+31 more)

### Community 11 - "Auth Controller"
Cohesion: 0.18
Nodes (12): Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity, RestController (+4 more)

### Community 12 - "JWT Service"
Cohesion: 0.18
Nodes (6): Claims, Key, Override, Service, JWTService, BusinessRuleException

### Community 13 - "Admin Application Controller"
Cohesion: 0.22
Nodes (9): AdminApplicationController, DeleteMapping, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity (+1 more)

### Community 14 - "Job Application Service"
Cohesion: 0.20
Nodes (5): Override, Page, Pageable, Transactional, JobApplicationService

### Community 15 - "Candidate Application Controller"
Cohesion: 0.19
Nodes (13): ApplicationController, Authentication, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+5 more)

### Community 16 - "Admin User Controller"
Cohesion: 0.15
Nodes (14): AllArgsConstructor, Getter, NoArgsConstructor, Setter, RecruiterResponse, Mapper, RecruiterMapper, Override (+6 more)

### Community 17 - "Security Configuration"
Cohesion: 0.05
Nodes (61): AbstractAuthenticationToken, Clean/Hexagonal Architecture, ATS Project (CLAUDE.md), Graphify Usage Rules, Package Structure, Development Rules, Technology Stack, No Automated Testing Rule (+53 more)

### Community 18 - "Recruiter Application Controller"
Cohesion: 0.30
Nodes (9): Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity, RestController (+1 more)

### Community 19 - "Application Status Workflow"
Cohesion: 0.18
Nodes (11): ApplicationStatusRequest, Getter, Setter, ApplicationStatus, APPLICATION_CREATED, HIRED, INTERVIEW, OFFER (+3 more)

### Community 20 - "Admin User Management"
Cohesion: 0.06
Nodes (45): CompanyRepository, RecruiterRepository, CompanyMapper, Mapper, Company, AllArgsConstructor, Getter, Setter (+37 more)

### Community 21 - "Auth Service & User Mapper"
Cohesion: 0.19
Nodes (15): AdminAuditLogController, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController, AuditLogResponse (+7 more)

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
Cohesion: 0.20
Nodes (9): AuthController, PostMapping, RequestMapping, ResponseEntity, RestController, Getter, RefreshTokenRequest, AuthUseCase (+1 more)

### Community 32 - "InterviewFeedbackResponse"
Cohesion: 0.06
Nodes (44): AdminInterviewFeedbackController, DeleteMapping, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController (+36 more)

### Community 33 - "ResourceNotFoundException"
Cohesion: 0.09
Nodes (31): InterviewRepository, ResourceNotFoundException, Interview, AllArgsConstructor, Getter, Setter, InterviewResult, CANCELLED (+23 more)

### Community 34 - "InterviewFeedbackEntity"
Cohesion: 0.22
Nodes (11): AuditEntityType, APPLICATION, CANDIDATE, JOB, USER, AuditLogEntity, Entity, Getter (+3 more)

### Community 35 - "Company"
Cohesion: 0.07
Nodes (40): JobApplicationRepository, ResumeRepository, AllArgsConstructor, Getter, Setter, Resume, JobApplicationView, Override (+32 more)

### Community 36 - "InterviewResponse"
Cohesion: 0.16
Nodes (6): InterviewRequest, Getter, Setter, InterviewType, OFFLINE, ONLINE

### Community 37 - "InterviewService"
Cohesion: 0.18
Nodes (9): NotificationUseCase, InterviewService, InterviewRepository, JobApplicationRepository, Override, Page, Pageable, Service (+1 more)

### Community 38 - "GROUP API — ATS (Applicant Tracking System)"
Cohesion: 0.07
Nodes (26): 10. Admin Job — `/api/admin/jobs`, 11. Admin Company — `/api/admin/companies`, 12. Application — Candidate — `/api/applications`, 13. Application — Recruiter — `/api/recruiter/applications`, 14. Application — Admin — `/api/admin/applications`, 15. Admin User — `/api/admin/users`, 16. Notification — `/api/notifications`, 17. Interview — Candidate — `/api/interviews` (+18 more)

### Community 39 - "Notification"
Cohesion: 0.16
Nodes (14): NotificationRepository, Mapper, Mapping, NotificationMapper, AllArgsConstructor, Getter, Setter, Notification (+6 more)

### Community 40 - "Candidate"
Cohesion: 0.20
Nodes (12): AuditLogRepository, AuditLog, AllArgsConstructor, Getter, Setter, AuditLogView, AuditLogAdapter, Override (+4 more)

### Community 41 - "RecruiterAdapter.java"
Cohesion: 0.20
Nodes (11): AuditLogMapper, Mapper, Mapping, AuditLogService, AuditLogRepository, CurrentActorPort, Override, Page (+3 more)

### Community 42 - "CandidateRequest"
Cohesion: 0.22
Nodes (11): CandidateRepository, Candidate, AllArgsConstructor, Getter, Setter, CandidateView, CandidateAdapter, Override (+3 more)

### Community 43 - "RecruiterResponse"
Cohesion: 0.34
Nodes (3): Page, Pageable, JobUseCase

### Community 44 - "AdminInterviewController.java"
Cohesion: 0.21
Nodes (10): AdminInterviewController, DeleteMapping, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+2 more)

### Community 45 - "NotificationUseCase"
Cohesion: 0.22
Nodes (9): Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity, RestController (+1 more)

### Community 46 - "JobApplicationResponse"
Cohesion: 0.23
Nodes (8): AllArgsConstructor, Getter, NoArgsConstructor, Setter, JobApplicationResponse, Page, Pageable, JobApplicationUseCase

### Community 47 - "RecruiterInterviewController.java"
Cohesion: 0.22
Nodes (15): Authentication, DeleteMapping, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+7 more)

### Community 48 - "NotificationService"
Cohesion: 0.24
Nodes (9): SimpMessagingTemplate, NotificationRepository, Override, Page, Pageable, Service, Transactional, UserRepository (+1 more)

### Community 49 - "NotificationType"
Cohesion: 0.15
Nodes (14): AllArgsConstructor, Getter, NoArgsConstructor, Setter, NotificationResponse, Page, Pageable, NotificationType (+6 more)

### Community 50 - "JpaRepository"
Cohesion: 0.17
Nodes (12): Mapper, Mapping, JobApplicationMapper, InterviewRepository, JobApplicationRepository, JobRepository, ResumeRepository, Service (+4 more)

### Community 51 - "NotificationEntity"
Cohesion: 0.21
Nodes (10): CandidateMapper, Mapper, Mapper, UserMapper, CandidateService, CandidateRepository, Page, Pageable (+2 more)

### Community 52 - "CandidateEntity"
Cohesion: 0.17
Nodes (12): CandidateController, Authentication, GetMapping, Page, Pageable, PatchMapping, RequestMapping, ResponseEntity (+4 more)

### Community 53 - "InterviewUseCase"
Cohesion: 0.21
Nodes (8): InterviewResponse, AllArgsConstructor, Getter, NoArgsConstructor, Setter, InterviewUseCase, Page, Pageable

### Community 54 - "InterviewController.java"
Cohesion: 0.28
Nodes (8): InterviewController, Authentication, GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController

### Community 55 - "WebSocketAuthInterceptor"
Cohesion: 0.14
Nodes (17): Role, ADMIN, CANDIDATE, RECRUITER, AllArgsConstructor, Builder, Entity, Getter (+9 more)

### Community 56 - "WebSocketConfig"
Cohesion: 0.16
Nodes (10): AdminJobController, Authentication, GetMapping, Page, Pageable, PatchMapping, PostMapping, RequestMapping (+2 more)

### Community 57 - "AdminJobController"
Cohesion: 0.29
Nodes (8): ChannelRegistration, EnableWebSocketMessageBroker, MessageBrokerRegistry, Configuration, Override, WebSocketConfig, StompEndpointRegistry, WebSocketMessageBrokerConfigurer

### Community 58 - "CompanyEntity"
Cohesion: 0.21
Nodes (11): CandidateEntity, AllArgsConstructor, Entity, Getter, NoArgsConstructor, Setter, Table, EntityGraph (+3 more)

### Community 59 - "JobController"
Cohesion: 0.39
Nodes (4): PostMapping, CandidateRequest, Getter, Setter

### Community 60 - "Candidate Application API Endpoints (/api/applications)"
Cohesion: 0.54
Nodes (6): AuthService, PasswordEncoder, RefreshTokenRepository, Service, Transactional, UserRepository

### Community 61 - "ATS Project (CLAUDE.md)"
Cohesion: 0.53
Nodes (3): Getter, Setter, RecruiterRequest

### Community 62 - "UserResponse Schema"
Cohesion: 0.47
Nodes (3): InterviewResultRequest, Getter, Setter

### Community 63 - "PageableConfig.java"
Cohesion: 0.48
Nodes (5): EnableSpringDataWebSupport, PageableHandlerMethodArgumentResolverCustomizer, Bean, Configuration, PageableConfig

### Community 64 - "StompPrincipal"
Cohesion: 0.40
Nodes (3): Principal, Override, StompPrincipal

### Community 65 - "JobService.java"
Cohesion: 0.29
Nodes (7): GetMapping, Page, Pageable, RequestMapping, ResponseEntity, RestController, JobController

### Community 68 - "NotificationEntity"
Cohesion: 0.20
Nodes (11): Modifying, AllArgsConstructor, Entity, Getter, NoArgsConstructor, Setter, Table, NotificationEntity (+3 more)

### Community 70 - "AuditAction"
Cohesion: 0.11
Nodes (20): AuditAction, APPLICATION_CREATED, APPLICATION_DELETED, APPLICATION_STATUS_CHANGED, CANDIDATE_CREATED, CANDIDATE_UPDATED, JOB_CREATED, JOB_DELETED (+12 more)

### Community 71 - "NotificationType"
Cohesion: 0.39
Nodes (5): CurrentActorPort, CurrentActorAdapter, Component, Jwt, Override

### Community 72 - "ApiResponseSerializationTest.java"
Cohesion: 0.22
Nodes (6): CandidateResponse, AllArgsConstructor, Getter, NoArgsConstructor, Setter, Override

### Community 74 - "LoginResponse"
Cohesion: 0.29
Nodes (7): Getter, LoginRequest, AllArgsConstructor, Getter, NoArgsConstructor, Setter, LoginResponse

### Community 75 - "UserServiceTest.java"
Cohesion: 0.36
Nodes (6): ExtendWith, ObjectMapper, PasswordEncoder, Test, UserRepository, UserServiceTest

### Community 79 - "InterviewResponse"
Cohesion: 0.17
Nodes (14): JpaRepository, RefreshTokenRepository, Override, Repository, RefreshTokenAdapter, AllArgsConstructor, Builder, Entity (+6 more)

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
- **Why does `ApiResponse` connect `RecruiterInterviewController.java` to `Candidate Controller`, `Admin Company Controller`, `Resume Controller`, `Global Exception Handling & Config`, `User Request/Response DTOs`, `Auth Controller`, `Admin Application Controller`, `Candidate Application Controller`, `Recruiter Application Controller`, `Auth Service & User Mapper`, `User Service Tests`, `API Response Serialization Tests`, `InterviewFeedbackResponse`, `AdminInterviewController.java`, `CandidateEntity`, `InterviewController.java`, `WebSocketConfig`, `JobController`, `ATS Project (CLAUDE.md)`, `JobService.java`, `LoginResponse`, `ApiResponseSerializationTest.java`?**
  _High betweenness centrality (0.206) - this node is a cross-community bridge._
- **Why does `ResourceNotFoundException` connect `ResourceNotFoundException` to `Admin Job Controller`, `Company & Job Mapping/Repos`, `Candidate Controller`, `Job Application Mapping/Repos`, `Company`, `Admin Company Controller`, `User Entity & Repositories`, `Notification`, `Candidate`, `Global Exception Handling & Config`, `CandidateRequest`, `JWT Service`, `Job Application Service`, `InterviewResponse`, `JpaRepository`, `Admin User Management`, `Candidate Application API Endpoints (/api/applications)`?**
  _High betweenness centrality (0.178) - this node is a cross-community bridge._
- **Why does `Role` connect `WebSocketAuthInterceptor` to `InterviewFeedbackEntity`, `User Entity & Repositories`, `NotificationType`, `Candidate`, `User Request/Response DTOs`, `UserServiceTest.java`, `JWT Service`, `Admin User Controller`, `Auth Service & User Mapper`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **What connects `com.example:ats`, `APPLICATION_CREATED`, `SCREENING` to the rest of the system?**
  _89 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Admin Job Controller` be split into smaller, more focused modules?**
  _Cohesion score 0.14114114114114115 - nodes in this community are weakly interconnected._
- **Should `Company & Job Mapping/Repos` be split into smaller, more focused modules?**
  _Cohesion score 0.05691985532076908 - nodes in this community are weakly interconnected._