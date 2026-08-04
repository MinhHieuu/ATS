# DOCUMENT API — ATS (Applicant Tracking System)

Tài liệu mô tả toàn bộ REST API hiện có trong project, dùng để mapping với front-end.

- **Base URL mặc định:** `http://localhost:8080` (`server.port` = `SERVER_PORT`, mặc định `8080`)
- **Content-Type:** `application/json` (trừ upload file dùng `multipart/form-data`)
- **Kiểu ngày giờ:** `Instant` — serialize thành **epoch seconds dạng số** (ví dụ `1750598400.123456789`) vì project **không** cấu hình `spring.jackson.serialization.write-dates-as-timestamps=false`. FE cần parse số này (`new Date(seconds * 1000)`), không phải chuỗi ISO.
- **Số tiền (`salaryMin`, `salaryMax`):** `BigDecimal` → serialize thành số JSON.

---

## 1. Quy ước chung

### 1.1. Envelope thành công — `ApiResponse<T>`

Mọi response **thành công** đều được bọc trong cấu trúc sau:

```json
{
  "message": "success",
  "data": { }
}
```

| Trường | Kiểu | Mô tả |
|---|---|---|
| `message` | string | Thông điệp: `"success"`, `"create success"`, `"login success"`, `"refresh token success"`, `"logout success"`, `"delete success"`, `"create file success"` |
| `data` | T \| null | Payload thật sự. `null` với các API không trả dữ liệu (logout, delete, change password) |

> **Lưu ý FE:** luôn đọc dữ liệu qua `response.data.data`, không phải `response.data`.

### 1.2. Envelope lỗi — `ApiError`

Response **lỗi** **KHÔNG** dùng envelope trên, mà có cấu trúc riêng:

```json
{
  "timestamp": 1750598400.123456789,
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "details": {
    "email": "Email must be valid",
    "fullname": "Full name is required"
  }
}
```

| Trường | Kiểu | Mô tả |
|---|---|---|
| `timestamp` | number | Thời điểm lỗi (epoch seconds) |
| `status` | number | HTTP status code |
| `error` | string | Reason phrase của status (`"Bad Request"`, `"Not Found"`, `"Conflict"`…) |
| `message` | string | Mô tả lỗi |
| `details` | object | Map `tên field → thông báo lỗi`. Rỗng `{}` nếu không phải lỗi validation |

### 1.3. Bảng ánh xạ exception → HTTP status

| Nguyên nhân | Status | `message` mẫu |
|---|---:|---|
| `MethodArgumentNotValidException` (Bean Validation `@Valid`) | **400** | `Request validation failed` + `details` từng field |
| `HttpMessageNotReadableException` (JSON sai, enum không hợp lệ) | **400** | `Malformed request or unsupported enum value` |
| `IllegalArgumentException` | **400** | Message của exception |
| `PropertyReferenceException` (sort/filter theo field không tồn tại) | **400** | `Invalid sort or filter property: {field}` |
| Chưa đăng nhập / token sai, hết hạn | **401** | **Body rỗng** (`HttpStatusEntryPoint`) |
| Sai role (ví dụ CANDIDATE gọi `/api/admin/**`) | **403** | Body mặc định của Spring Security |
| `ResourceNotFoundException` | **404** | `Job not found`, `Candidate not found`, `User not found with id: 5`… |
| `BusinessRuleException` | **409** | `Email already exists`, `Old password does not match`, `Invalid refresh token`… |
| `DataIntegrityViolationException` (vi phạm unique/FK ở tầng DB) | **409** | `Duplicate or invalid data submission` |
| `MailException` (gửi mail OTP thất bại) | **503** | `Could not send email. Please try again later` |
| `FileStorageService.FileStorageException` | **500** | `Could not store uploaded file` |

> **Quan trọng:** đăng nhập sai email **hoặc** sai mật khẩu đều trả **404** (`ResourceNotFoundException`), không phải 401. FE cần bắt 404 ở màn hình login.

### 1.4. Xác thực (JWT)

- Gửi access token qua header: `Authorization: Bearer <accessToken>`
- Token là JWT ký **HS256**, resource server tự decode (không có filter custom).
- **Claims trong token:** `userId` (number), `role` (`ADMIN` | `RECRUITER` | `CANDIDATE`), `type` (`ACCESS` | `REFRESH`), `jti`, `iat`, `exp`.
- **Thời hạn** (`application.yml`):
  - `accessToken`: **300 giây (5 phút)**
  - `refreshToken`: **10800 giây (3 giờ)**, được lưu DB và có thể bị revoke khi logout.
- Authority được sinh từ claim `role` với prefix `ROLE_` → `ROLE_ADMIN`, `ROLE_RECRUITER`, `ROLE_CANDIDATE`.

> Access token chỉ sống 5 phút → FE **bắt buộc** cài interceptor bắt lỗi 401 để tự gọi `POST /api/auth/refresh-token`.

### 1.5. Phân quyền theo URL (`SecurityConfig`)

| Pattern | Quyền |
|---|---|
| `/api/auth/register`, `/api/auth/register/recruiter`, `/api/auth/login`, `/api/auth/refresh-token` | Public |
| `/api/jobs/**`, `/api/files/**`, `/uploads/**`, `/api/companies/**`, `/api/categories/**`, `/` | Public |
| `/ws/**` | Public (HTTP handshake) — xác thực qua STOMP header |
| `/api/admin/**` | `ROLE_ADMIN` |
| `/api/recruiter/**` | `ROLE_RECRUITER` hoặc `ROLE_ADMIN` |
| `/api/applications/**` | `ROLE_CANDIDATE` |
| `/api/interviews/**` | `ROLE_CANDIDATE` |
| Còn lại (`/api/users`, `/api/candidates`, `/api/recruiters`, `/api/resumes`, `/api/notifications`) | Cần đăng nhập (mọi role) |

> `POST /api/auth/logout` **không** nằm trong whitelist → phải gửi kèm `Authorization` header.

### 1.6. CORS

Chỉ cho phép origin: `http://localhost:3000` và `http://127.0.0.1:3000`.
Methods: `GET, POST, PUT, PATCH, DELETE, OPTIONS`. Headers: `*`. `allowCredentials: true`.

> FE chạy ở port khác 3000 sẽ bị chặn CORS — cần sửa `SecurityConfig#corsConfigurationSource`.

---
## 1.7. Ghi chú quan trọng cho Front-end

1. **Envelope hai lớp:** thành công → `{ message, data }`; lỗi → `{ timestamp, status, error, message, details }`. Hai cấu trúc khác nhau, interceptor cần phân biệt theo HTTP status.
2. **Ngày giờ là số (epoch seconds)**, không phải chuỗi ISO. Ví dụ: `createdAt: 1750598400.000000000` → `new Date(1750598400 * 1000)`.
3. **Access token chỉ 5 phút** → bắt buộc có cơ chế refresh tự động khi gặp `401` (body rỗng).
4. **Mọi `PATCH` đều là cập nhật toàn phần (behave như `PUT`)** — field không gửi sẽ bị set `null` hoặc `""`. Luôn merge dữ liệu cũ trước khi gửi.
5. **`fullname` viết thường** trong response; request nhận cả `fullname` và `fullName` (`@JsonAlias`).
6. **`avatar` (request) ↔ `avatarUrl` (response)** — tên field khác nhau. Tương tự **`companyId` (request) ↔ `company` object (response)**, **`createdBy` number (request) ↔ `createdBy` UserResponse (response)**.
7. **Ảnh/file:** API chỉ trả **tên file**, FE tự ghép `{baseUrl}/uploads/{fileName}`.
8. **`candidate.id` = `recruiter.id` = `user.id`** (`@MapsId`) — không cần map riêng.
9. **`CandidateResponse` có field trùng lặp:** vừa có `user.email` vừa có `email` ở cấp ngoài (`fullname`, `phone` tương tự). `RecruiterResponse` **không** có.
10. **Login sai trả `404`**, không phải `401`.
11. **CORS chỉ mở cho `localhost:3000` / `127.0.0.1:3000`**.
12. **Đã có phân trang server-side** trên **mọi** endpoint list — response `data` giờ là **Spring `Page<T>`** (không phải mảng phẳng). FE bắt buộc đọc mảng qua `data.content` và tự truyền `?page=&size=&sort=`. Xem mục **1.8** để nắm quy ước phân trang chung.
13. **Thiếu kiểm tra quyền sở hữu** ở `/api/resumes/**`, `/api/recruiters/{id}`, `PATCH /api/users`, `PATCH /api/recruiter/jobs/{id}` — FE không nên để lộ id của user khác trên UI.
14. **Đăng ký không gửi `phone`** có thể gặp `409 Phone already exists` do hệ thống kiểm tra chuỗi rỗng đã tồn tại.
15. **`JobApplicationResponse` giờ trả object lồng** — `candidate` (`CandidateResponse`), `job` (`JobResponse`), `resume` (`ResumeResponse`) thay vì `candidateId`/`jobId`/`resumeId`. FE không cần fetch thêm dữ liệu.
16. **`JobResponse.createdBy` giờ là `UserResponse`** (object) thay vì `number`. FE cần đọc `response.createdBy.id` thay vì `response.createdBy`.
17. **WebSocket realtime** — kết nối STOMP tại `/ws`, subscribe `/user/queue/notifications` để nhận thông báo. Xem mục 19.
18. **⚠️ Đăng ký xong KHÔNG đăng nhập được ngay** — tài khoản mới ở trạng thái chưa xác thực email. FE **không được auto-login sau khi đăng ký**, phải điều hướng sang màn nhập OTP (`POST /api/auth/verify-otp`, mục 5.6). Nếu người dùng cố đăng nhập sẽ nhận `409 Email not verified...` — bắt lỗi này và **đưa về màn nhập OTP** thay vì báo lỗi chung. Nút "Gửi lại mã" cần **đếm ngược 60 giây** (lần gửi tự động lúc đăng ký đã tính vào cooldown), và xử lý `409 Too many incorrect attempts...` bằng cách bắt người dùng xin mã mới. Xem mục 5.6–5.7.
19. **Ảnh/file đã chuyển sang Cloudflare R2** — URL và cách dùng **không đổi** (vẫn `{baseUrl}/uploads/{fileName}`), nhưng file giờ do app stream về thay vì static handler nên **không còn `ETag`/`Last-Modified`** → trình duyệt không cache, mỗi lần hiển thị là tải lại. Nếu trang có nhiều ảnh, FE nên tự cache phía client (object URL, hoặc cache của thư viện ảnh).

---

## 1.8. Phân trang (Pagination)

**Mọi endpoint trả về danh sách** đều đã bọc kết quả trong Spring `Page<T>`. FE truyền pagination qua **query string** và đọc metadata trong `data`.

### Query params dùng chung

| Param | Kiểu | Mặc định | Ghi chú |
|---|---|---|---|
| `page` | number | `0` | **Đánh số từ 0** — trang đầu tiên là `page=0`. `page=1` là trang thứ hai. |
| `size` | number | `10` | Số phần tử mỗi trang. **Tối đa 100** — vượt quá bị server clamp về 100 (không lỗi). |
| `sort` | string | tuỳ endpoint | `field,asc` hoặc `field,desc`. Ví dụ `sort=createdAt,desc`. Có thể lặp nhiều lần (`sort=status,asc&sort=id,desc`). |

**Ví dụ:** `GET /api/admin/users?page=2&size=20&sort=fullname,asc`

**Mặc định `sort` khác nhau theo nhóm:**
- Đơn ứng tuyển (`/api/applications`, `/api/recruiter/applications`, `/api/admin/applications`): mặc định `sort=appliedAt,desc` (mới nhất trước).
- Còn lại: mặc định `sort=id,asc`.

### Cấu trúc `data` khi phân trang — Spring `Page<T>`

```json
{
  "message": "success",
  "data": {
    "content": [ /* T[] — mảng phần tử trang hiện tại */ ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 10,
      "sort": { "sorted": true, "unsorted": false, "empty": false },
      "offset": 0,
      "paged": true,
      "unpaged": false
    },
    "totalElements": 42,
    "totalPages": 5,
    "last": false,
    "first": true,
    "number": 0,
    "numberOfElements": 10,
    "size": 10,
    "sort": { "sorted": true, "unsorted": false, "empty": false },
    "empty": false
  }
}
```

Field FE cần chú ý:

| Field | Kiểu | Ý nghĩa |
|---|---|---|
| `data.content` | `T[]` | **Danh sách phần tử** trang hiện tại — thay cho mảng phẳng trước đây |
| `data.totalElements` | number | Tổng số phần tử trên toàn bộ dataset (đã áp filter) |
| `data.totalPages` | number | Tổng số trang |
| `data.number` | number | Chỉ số trang hiện tại (0-based) — trùng với `page` FE gửi lên |
| `data.size` | number | Số phần tử mỗi trang (server đã clamp `≤ 100`) |
| `data.numberOfElements` | number | Số phần tử **thực tế** ở trang hiện tại (trang cuối có thể `< size`) |
| `data.first` / `data.last` | boolean | Có phải trang đầu/cuối không |
| `data.empty` | boolean | Trang hiện tại có phần tử nào không |

> ⚠️ **Breaking change so với version trước:** trước đây `data` là `T[]` (mảng phẳng), bây giờ là object `Page<T>`. FE **bắt buộc** phải đổi từ `response.data.data` sang `response.data.data.content` để lấy mảng.
> ⚠️ Nếu FE **không truyền** `page`/`size`/`sort`, server tự áp mặc định (`page=0`, `size=10`, `sort` theo nhóm ở trên) — vẫn trả `Page<T>`, không quay về mảng phẳng.

### Endpoint được phân trang

Bảng dưới liệt kê **toàn bộ** endpoint list (đã phân trang server-side). Các endpoint trả **một object** (chi tiết theo id, profile…) **không** phân trang và giữ nguyên định dạng cũ.

| # | Method | Path | `sort` mặc định |
|---:|---|---|---|
| 10 | GET | `/api/jobs` | `id,asc` |
| 11 | GET | `/api/jobs/search?title=` | `id,asc` |
| — | GET | `/api/jobs/category/{categoryId}` | `id,asc` |
| — | GET | `/api/categories` | `id,asc` |
| — | GET | `/api/categories/search?name=` | `id,asc` |
| — | GET | `/api/admin/categories` | `id,asc` |
| — | GET | `/api/admin/categories/active` | `id,asc` |
| — | GET | `/api/recruiter/jobs/category/{categoryId}` | `id,asc` |
| — | GET | `/api/admin/jobs/category/{categoryId}` | `id,asc` |
| 13 | GET | `/api/companies` | `id,asc` |
| 14 | GET | `/api/companies/search?name=` | `id,asc` |
| 17 | GET | `/api/candidates` | `id,asc` |
| 21 | GET | `/api/resumes` | `id,asc` |
| 23 | GET | `/api/resumes/candidate/{candidateId}` | `id,asc` |
| 26 | GET | `/api/recruiters` | `id,asc` |
| 30 | GET | `/api/recruiter/jobs` | `id,asc` |
| 31 | GET | `/api/recruiter/jobs/search?title=` | `id,asc` |
| 36 | GET | `/api/admin/jobs` | `id,asc` |
| 37 | GET | `/api/admin/jobs/search?title=` | `id,asc` |
| 42 | GET | `/api/admin/companies` | `id,asc` |
| 43 | GET | `/api/admin/companies/active` | `id,asc` |
| 49 | GET | `/api/applications` | `appliedAt,desc` |
| 52 | GET | `/api/recruiter/applications` | `appliedAt,desc` |
| 53 | GET | `/api/recruiter/applications/job/{jobId}` | `appliedAt,desc` |
| 56 | GET | `/api/admin/applications` | `appliedAt,desc` |
| 58 | GET | `/api/admin/applications/job/{jobId}` | `appliedAt,desc` |
| 59 | GET | `/api/admin/applications/candidate/{candidateId}` | `appliedAt,desc` |
| 62 | GET | `/api/admin/users` | `id,asc` |
| — | GET | `/api/admin/users/search` | `id,asc` |
| 67 | GET | `/api/notifications` | `createdAt,desc` |
| — | GET | `/api/interviews` | `scheduledAt,desc` |
| — | GET | `/api/recruiter/interviews` | `scheduledAt,desc` |
| — | GET | `/api/recruiter/interviews/application/{applicationId}` | `scheduledAt,desc` |
| — | GET | `/api/admin/interviews` | `scheduledAt,desc` |
| — | GET | `/api/admin/interviews/application/{applicationId}` | `scheduledAt,desc` |
| — | GET | `/api/recruiter/interview-feedbacks` | `createdAt,desc` |
| — | GET | `/api/recruiter/interview-feedbacks/interview/{interviewId}` | `createdAt,desc` |
| — | GET | `/api/admin/interview-feedbacks` | `createdAt,desc` |
| — | GET | `/api/admin/interview-feedbacks/interview/{interviewId}` | `createdAt,desc` |
| — | GET | `/api/admin/audit-logs` | `createdAt,desc` |
| — | GET | `/api/admin/audit-logs/entity/{entityType}/{entityId}` | `createdAt,desc` |

> ⚠️ `sort` truyền lên phải là **tên field của entity JPA** (ví dụ `appliedAt`, `createdAt`, `fullname`), **không** phải tên cột SQL. Sai tên field → **`400`** `Invalid sort or filter property: {field}` (`PropertyReferenceException`). Lưu ý một số field chỉ có trong response (ví dụ `actorName` của audit log) là field ghép lúc đọc, **không** sort được.

---

## 2. Enum dùng chung

| Enum | Giá trị |
|---|---|
| `Role` | `ADMIN`, `RECRUITER`, `CANDIDATE` |
| `JobStatus` | `OPEN`, `PAUSED`, `CLOSED` |
| `EmploymentType` | `FULLTIME`, `PARTTIME` |
| `ApplicationStatus` | `APPLICATION_CREATED`, `SCREENING`, `INTERVIEW`, `OFFER`, `HIRED`, `REJECTED`, `WITHDRAWN` |
| `NotificationType` | `JOB_CREATED`, `APPLICATION_RECEIVED`, `APPLICATION_STATUS_CHANGED`, `APPLICATION_WITHDRAWN`, `INTERVIEW_SCHEDULED`, `INTERVIEW_UPDATED` |
| `InterviewType` | `ONLINE`, `OFFLINE` |
| `InterviewResult` | `PENDING`, `INTERVIEWED`, `PASSED`, `FAILED`, `CANCELLED` |
| `FeedbackRecommendation` | `STRONG_HIRE`, `HIRE`, `NEUTRAL`, `NO_HIRE`, `STRONG_NO_HIRE` |
| `AuditEntityType` | `USER`, `CANDIDATE`, `JOB`, `APPLICATION` |
| `AuditAction` | `USER_CREATED`, `USER_UPDATED`, `USER_ACTIVATED`, `USER_DEACTIVATED`, `USER_ROLE_CHANGED`*, `CANDIDATE_CREATED`, `CANDIDATE_UPDATED`, `APPLICATION_CREATED`, `APPLICATION_STATUS_CHANGED`, `APPLICATION_DELETED`, `JOB_CREATED`, `JOB_UPDATED`, `JOB_STATUS_CHANGED`, `JOB_DELETED` |

> Gửi giá trị enum sai (ví dụ `"FULL_TIME"`) → **400** với message `Malformed request or unsupported enum value`.
> `ApplicationStatus` không đổi tuỳ tiện được — xem luồng chuyển trạng thái ở mục 16.1.
> \* `USER_ROLE_CHANGED` được dành sẵn trong enum nhưng **chưa** có endpoint đổi role sau khi tạo user, nên hiện chưa dòng log nào mang giá trị này.

---

## 3. Các schema response dùng lại

### `UserResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | |
| `email` | string | |
| `fullname` | string | **Chú ý:** viết thường chữ `n` |
| `phone` | string \| null | |
| `avatarUrl` | string | Tên file ảnh, mặc định `"default-avatar.png"`. FE ghép: `{baseUrl}/uploads/{avatarUrl}` |
| `active` | boolean | Tài khoản còn hoạt động không. `false` → **không đăng nhập được** (mục 17) |
| `role` | `Role` | |

> `active` xuất hiện ở **mọi nơi có `UserResponse`**: `LoginResponse.user`, response đăng ký, `CandidateResponse.user`, `RecruiterResponse.user`.
> **Chú ý tên field:** ở đây là `active`, còn `CompanyResponse` dùng `isActive` — hai module đặt tên khác nhau.

### `CompanyResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | |
| `name` | string | |
| `logo` | string \| null | Tên file → `{baseUrl}/uploads/{logo}` |
| `email` | string | |
| `website` | string \| null | |
| `description` | string | |
| `address` | string | |
| `createdAt` | number | epoch seconds |
| `updatedAt` | number \| null | |
| `isActive` | boolean | |

### `CandidateResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | **Trùng với `user.id`** (`@MapsId`) |
| `user` | `UserResponse` \| null | |
| `linkedinUrl` | string \| null | |
| `githubUrl` | string \| null | |
| `portfolioUrl` | string \| null | |
| `currentPosition` | string \| null | |
| `yearsOfExperience` | number \| null | |
| `createdAt` | number | |
| `updatedAt` | number \| null | |
| `email` | string \| null | **Field phẳng bonus** — copy từ `user.email` |
| `fullname` | string \| null | **Field phẳng bonus** — copy từ `user.fullname` |
| `phone` | string \| null | **Field phẳng bonus** — copy từ `user.phone` |

> `CandidateResponse` có thêm 3 getter tiện ích nên JSON trả về **vừa có** object `user` **vừa có** `email` / `fullname` / `phone` ở cấp ngoài cùng. FE có thể dùng cách nào cũng được; nếu `user` là `null` thì 3 field này cũng `null`.

### `RecruiterResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | **Trùng với `user.id`** (`@MapsId`) |
| `user` | `UserResponse` \| null | |
| `company` | `CompanyResponse` \| null | `null` nếu recruiter chưa gắn công ty |
| `position` | string \| null | |

> Khác `CandidateResponse`, ở đây **không có** field phẳng `email`/`fullname`/`phone` và **không có** `createdAt`/`updatedAt`.

### `JobResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | |
| `title` | string | |
| `description` | string \| null | |
| `requirements` | string \| null | |
| `location` | string \| null | |
| `employmentType` | `EmploymentType` \| null | |
| `company` | `CompanyResponse` \| null | Object lồng, **không phải** `companyId` |
| `category` | `CategoryResponse` \| null | Object lồng, **không phải** `categoryId`. `null` với job tạo trước khi có bảng `categories` |
| `salaryMin` | number \| null | |
| `salaryMax` | number \| null | |
| `status` | `JobStatus` | |
| `createdBy` | `UserResponse` \| null | Object lồng — thông tin user tạo job |
| `createdAt` | number | |
| `updatedAt` | number \| null | |

> **Bất đối xứng request/response:** request gửi lên `companyId`, `categoryId`, `createdBy` (đều là number), response trả về `company`, `category`, `createdBy` (đều là object).

### `CategoryResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | |
| `name` | string | Tên ngành nghề, **unique** (không phân biệt hoa thường) |
| `description` | string \| null | |
| `createdAt` | number | epoch seconds |
| `updatedAt` | number \| null | |
| `isActive` | boolean | `false` = đã ngừng dùng. API public chỉ trả category `isActive = true` |

### `ResumeResponse`

| Field | Kiểu |
|---|---|
| `id` | number |
| `candidateId` | number |
| `fileName` | string |
| `fileUrl` | string |
| `createdAt` | number |

### `JobApplicationResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | |
| `candidate` | `CandidateResponse` | Object lồng — thông tin ứng viên (kèm `user`) |
| `job` | `JobResponse` | Object lồng — thông tin job (kèm `company` và `createdBy`) |
| `resume` | `ResumeResponse` \| null | Object lồng — CV đính kèm |
| `status` | `ApplicationStatus` | |
| `source` | string \| null | |
| `expectedSalary` | number \| null | |
| `note` | string \| null | |
| `appliedAt` | number | |
| `updatedAt` | number \| null | |

> Response trả về **object lồng** cho `candidate`, `job`, `resume` — FE không cần fetch thêm dữ liệu.

### `NotificationResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | |
| `type` | `NotificationType` | Loại thông báo |
| `title` | string | Tiêu đề thông báo |
| `content` | string \| null | Nội dung chi tiết |
| `referenceId` | number \| null | ID tham chiếu: job ID (`JOB_CREATED`) hoặc application ID (các loại còn lại) |
| `read` | boolean | Đã đọc chưa |
| `createdAt` | number | epoch seconds |

### `InterviewResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | |
| `applicationId` | number | ID đơn ứng tuyển |
| `candidateName` | string | Tên ứng viên (lấy từ `user.fullname`) |
| `jobTitle` | string | Tên vị trí tuyển dụng |
| `title` | string | Tiêu đề lịch phỏng vấn |
| `scheduledAt` | number | Thời điểm bắt đầu (epoch seconds) |
| `endAt` | number \| null | Thời điểm kết thúc |
| `location` | string \| null | Địa điểm phỏng vấn |
| `type` | `InterviewType` \| null | `ONLINE` \| `OFFLINE` |
| `meetingLink` | string \| null | Link meeting (cho phỏng vấn online) |
| `notes` | string \| null | Ghi chú nội bộ. **`null` khi trả về cho ứng viên** — chỉ recruiter/admin mới thấy |
| `result` | `InterviewResult` | `PENDING` \| `INTERVIEWED` \| `PASSED` \| `FAILED` \| `CANCELLED`. Mặc định `PENDING` khi tạo |
| `createdAt` | number | epoch seconds |
| `updatedAt` | number \| null | |

> `notes` được ẩn khỏi response khi ứng viên xem lịch phỏng vấn — recruiter/admin có thể ghi chú nội bộ mà ứng viên không thấy.

### `InterviewFeedbackResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | |
| `interviewId` | number | ID buổi phỏng vấn |
| `interviewTitle` | string | Tiêu đề buổi phỏng vấn |
| `reviewerId` | number | ID user đã viết đánh giá |
| `reviewerName` | string | Tên người đánh giá (`user.fullname`) |
| `candidateName` | string | Tên ứng viên |
| `jobTitle` | string | Tên vị trí tuyển dụng |
| `overallRating` | number | 1–5 |
| `technicalRating` | number \| null | 1–5 |
| `communicationRating` | number \| null | 1–5 |
| `strengths` | string \| null | Điểm mạnh |
| `weaknesses` | string \| null | Điểm yếu |
| `comments` | string \| null | Nhận xét thêm |
| `recommendation` | `FeedbackRecommendation` | `STRONG_HIRE` \| `HIRE` \| `NEUTRAL` \| `NO_HIRE` \| `STRONG_NO_HIRE` |
| `createdAt` | number | epoch seconds |
| `updatedAt` | number \| null | |

> Đây là dữ liệu **nội bộ** — không có endpoint nào cho ứng viên.

### `AuditLogResponse`

| Field | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | |
| `action` | `AuditAction` | Loại hành động (xem mục 2) |
| `entityType` | `AuditEntityType` | `USER` \| `CANDIDATE` \| `JOB` \| `APPLICATION` |
| `entityId` | number \| null | ID đối tượng bị tác động |
| `actorId` | number \| null | ID user thực hiện. `null` nếu do luồng công khai (ví dụ tự đăng ký) |
| `actorName` | string \| null | Tên hiện tại của actor (join tới `users` lúc đọc). `null` nếu không có actor |
| `actorRole` | `Role` \| null | Vai trò của actor tại thời điểm thực hiện (lấy từ JWT) |
| `oldValue` | string \| null | Giá trị trước — chỉ có với thao tác đổi trạng thái (job/application) và khóa/mở user |
| `newValue` | string \| null | Giá trị sau |
| `description` | string | Mô tả tiếng Việt, dễ đọc |
| `createdAt` | number | epoch seconds |

> Dữ liệu **chỉ đọc, chỉ admin**. Không có endpoint tạo/sửa/xoá — log được ghi tự động ở tầng service.

### `LoginResponse`

| Field | Kiểu |
|---|---|
| `user` | `UserResponse` |
| `accessToken` | string |
| `refreshToken` | string |

### `AccessTokenResponse`

| Field | Kiểu |
|---|---|
| `accessToken` | string |

---

## 4. Bảng tổng hợp endpoint

Đã tách sang file riêng, nhóm theo controller/tính năng: **[GROUP_API.md](GROUP_API.md)**.

---

## 5. Auth API — `/api/auth`

### 5.1. `POST /api/auth/register` — Đăng ký ứng viên

**Quyền:** Public · **Success:** `201 Created`

**Request body — `CandidateRequest` (kế thừa `UserRequest`):**

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `fullname` | string | ✅ | Không rỗng, ≤ 100 ký tự. Nhận cả alias `fullName` |
| `email` | string | ✅ | Không rỗng, đúng định dạng email, ≤ 150 ký tự |
| `phone` | string | ❌ | ≤ 20 ký tự |
| `password` | string | ❌ | Nếu có: **≥ 6 ký tự** (message ghi nhầm là 8). Nếu bỏ trống → server tự đặt `"password123"` |
| `avatar` | string | ❌ | Tên file ảnh (lấy từ `POST /api/files/upload`). **Bị bỏ qua khi tạo mới** — luôn set `default-avatar.png` |
| `linkedinUrl` | string | ❌ | ≤ 255 ký tự |
| `githubUrl` | string | ❌ | ≤ 255 ký tự |
| `portfolioUrl` | string | ❌ | ≤ 255 ký tự |
| `currentPosition` | string | ❌ | ≤ 100 ký tự |
| `yearsOfExperience` | number | ❌ | ≥ 0 |

**Ví dụ request:**

```json
{
  "fullname": "Nguyen Van A",
  "email": "a.nguyen@example.com",
  "phone": "0900000001",
  "password": "secret123",
  "linkedinUrl": "https://linkedin.com/in/a-nguyen",
  "currentPosition": "Java Developer",
  "yearsOfExperience": 3
}
```

**Ví dụ response `201`:**

```json
{
  "message": "create success",
  "data": {
    "id": 12,
    "user": {
      "id": 12,
      "email": "a.nguyen@example.com",
      "fullname": "Nguyen Van A",
      "phone": "0900000001",
      "avatarUrl": "default-avatar.png",
      "role": "CANDIDATE"
    },
    "linkedinUrl": "https://linkedin.com/in/a-nguyen",
    "githubUrl": null,
    "portfolioUrl": null,
    "currentPosition": "Java Developer",
    "yearsOfExperience": 3,
    "createdAt": 1750598400.000000000,
    "updatedAt": null,
    "email": "a.nguyen@example.com",
    "fullname": "Nguyen Van A",
    "phone": "0900000001"
  }
}
```

> **Xác thực email bằng OTP:** Tài khoản mới tạo ở trạng thái **chưa xác thực email** (`emailVerified = false`, không hiển thị trong response). Ngay sau khi đăng ký, hệ thống tự sinh mã OTP và gửi tới email vừa đăng ký. **Người dùng phải xác thực OTP qua `POST /api/auth/verify-otp` (mục 5.6) trước khi có thể đăng nhập** — nếu đăng nhập khi chưa xác thực sẽ nhận `409 Email not verified...`. Nếu email gửi OTP thất bại, việc tạo tài khoản **vẫn thành công**; người dùng có thể yêu cầu gửi lại OTP qua `POST /api/auth/resend-otp` (mục 5.7).

**Lỗi nghiệp vụ (`409 Conflict`):**

| `message` | Điều kiện |
|---|---|
| `Email and password cannot be empty` | Email rỗng |
| `Email must start with a letter and contain a valid domain` | Email không khớp regex `^[A-Za-z][A-Za-z0-9._%+-]*@[A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)+$` (email bắt đầu bằng số/ký tự đặc biệt sẽ bị chặn dù `@Email` cho qua) |
| `Email already exists` | Email đã tồn tại |
| `Phone already exists` | Số điện thoại đã tồn tại. **Cảnh báo:** nếu không gửi `phone`, hệ thống kiểm tra `existsByPhone("")` → user thứ hai không gửi phone có thể bị 409 |

---

### 5.2. `POST /api/auth/register/recruiter` — Đăng ký nhà tuyển dụng

**Quyền:** Public · **Success:** `201 Created`

**Request body — `RecruiterRequest` (kế thừa `UserRequest`):**

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `fullname`, `email`, `phone`, `password`, `avatar` | | | Giống `UserRequest` ở mục 5.1 |
| `companyId` | number | ❌ | ID công ty. `null` → recruiter chưa gắn công ty |
| `position` | string | ❌ | ≤ 255 ký tự |

**Ví dụ request:**

```json
{
  "fullname": "Tran Thi B",
  "email": "b.tran@example.com",
  "phone": "0900000002",
  "password": "secret123",
  "companyId": 1,
  "position": "HR Manager"
}
```

**Ví dụ response `201`:**

```json
{
  "message": "create success",
  "data": {
    "id": 13,
    "user": {
      "id": 13,
      "email": "b.tran@example.com",
      "fullname": "Tran Thi B",
      "phone": "0900000002",
      "avatarUrl": "default-avatar.png",
      "role": "RECRUITER"
    },
    "company": {
      "id": 1,
      "name": "FPT Software",
      "logo": "logo.png",
      "email": "contact@fpt.com",
      "website": "https://fpt.com",
      "description": "Công ty phần mềm",
      "address": "Hà Nội",
      "createdAt": 1750598400.000000000,
      "updatedAt": null,
      "isActive": true
    },
    "position": "HR Manager"
  }
}
```

> **Xác thực email bằng OTP:** giống mục 5.1 — tài khoản recruiter mới tạo cũng ở trạng thái chưa xác thực, hệ thống tự gửi OTP và recruiter phải xác thực qua `POST /api/auth/verify-otp` (mục 5.6) trước khi đăng nhập.

**Lỗi:** giống mục 5.1, thêm `404` `Company not found` nếu `companyId` không tồn tại.

---

### 5.3. `POST /api/auth/login` — Đăng nhập

**Quyền:** Public · **Success:** `200 OK`

**Request body — `LoginRequest`:**

| Field | Kiểu | Bắt buộc |
|---|---|:---:|
| `email` | string | ✅ |
| `password` | string | ✅ |

> DTO này **không có Bean Validation** → sai/thiếu field sẽ báo lỗi ở tầng nghiệp vụ (409/500) chứ không phải 400.

```json
{ "email": "a.nguyen@example.com", "password": "secret123" }
```

**Response `200`:**

```json
{
  "message": "login success",
  "data": {
    "user": {
      "id": 12,
      "email": "a.nguyen@example.com",
      "fullname": "Nguyen Van A",
      "phone": "0900000001",
      "avatarUrl": "default-avatar.png",
      "role": "CANDIDATE"
    },
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
  }
}
```

**Lỗi:**

| Status | `message` | Điều kiện |
|---:|---|---|
| 404 | `user not found` | Email không tồn tại |
| 404 | `email or password incorrect` | Sai mật khẩu |
| 409 | `email or password not empty` | Email hoặc password là chuỗi rỗng |
| 409 | `User is inactive` | Tài khoản bị khoá (`active = false`) |
| 409 | `Email not verified. Please verify OTP before logging in` | Tài khoản chưa xác thực OTP (`emailVerified = false`) — cần xác thực qua mục 5.6 trước |

> FE nên gộp 404 (`user not found` / `email or password incorrect`) thành một thông báo chung "Email hoặc mật khẩu không đúng".

---

### 5.4. `POST /api/auth/refresh-token` — Cấp lại access token

**Quyền:** Public · **Success:** `200 OK`

**Request body — `RefreshTokenRequest`:**

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `refreshToken` | string | ✅ | `@NotBlank` → `refreshToken is required` |

```json
{ "refreshToken": "eyJhbGciOiJIUzI1NiJ9..." }
```

**Response `200`:**

```json
{
  "message": "refresh token success",
  "data": { "accessToken": "eyJhbGciOiJIUzI1NiJ9..." }
}
```

**Lỗi:**

| Status | `message` | Điều kiện |
|---:|---|---|
| 400 | `Request validation failed` | `refreshToken` rỗng |
| 409 | `Invalid refresh token` | Token sai chữ ký, hết hạn, sai `type`, hoặc đã bị revoke/không còn active trong DB |
| 409 | `User is inactive` | Tài khoản bị khoá |
| 409 | `Email not verified. Please verify OTP before logging in` | Tài khoản chưa xác thực OTP (`emailVerified = false`) |
| 404 | `User not found with id: {id}` | User trong token không còn tồn tại |

> Endpoint này **chỉ trả access token mới**, refresh token cũ vẫn giữ nguyên (không xoay vòng).

---

### 5.5. `POST /api/auth/logout` — Thu hồi refresh token

**Quyền:** **Cần `Authorization: Bearer <accessToken>`** · **Success:** `200 OK`

**Request body:** `RefreshTokenRequest` (giống 5.4)

**Response `200`:**

```json
{ "message": "logout success", "data": null }
```

**Lỗi:**

| Status | `message` | Điều kiện |
|---:|---|---|
| 401 | *(body rỗng)* | Thiếu/sai access token |
| 400 | `Request validation failed` | `refreshToken` rỗng |
| 409 | `Invalid refresh token` | Token không hợp lệ hoặc đã bị revoke trước đó |

---

### 5.6. `POST /api/auth/verify-otp` — Xác thực OTP kích hoạt tài khoản

**Quyền:** Public · **Success:** `200 OK`

Xác thực mã OTP đã gửi tới email khi đăng ký. Xác thực thành công sẽ đặt `emailVerified = true`, cho phép tài khoản đăng nhập. OTP được lưu trên Redis với TTL mặc định **5 phút** (`otp.expiration-minutes`), hết hạn sẽ tự bị xoá.

> 🔒 **Giới hạn số lần nhập sai:** mỗi mã OTP chỉ được nhập sai tối đa **5 lần** (`otp.max-attempts`). Vượt quá, mã bị **huỷ ngay lập tức** và phải xin mã mới qua mục 5.7 — chống dò hết 10⁶ tổ hợp trong thời gian mã còn sống. Bộ đếm được reset khi xác thực thành công hoặc khi có mã mới.

**Request body — `VerifyOtpRequest`:**

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `email` | string | ✅ | `@NotBlank`, đúng định dạng email |
| `otp` | string | ✅ | `@NotBlank`, đúng **6 chữ số** |

```json
{ "email": "a.nguyen@example.com", "otp": "123456" }
```

**Response `200`:**

```json
{ "message": "otp verified", "data": null }
```

**Lỗi:**

| Status | `message` | Điều kiện |
|---:|---|---|
| 400 | `Request validation failed` | `email`/`otp` rỗng hoặc sai định dạng |
| 409 | `OTP is invalid or expired` | OTP không đúng, không tồn tại, hoặc đã hết hạn (TTL) |
| 409 | `Too many incorrect attempts. Please request a new OTP` | Nhập sai quá `otp.max-attempts` (mặc định 5) — mã đã bị huỷ, phải xin mã mới |
| 404 | `user not found` | Email không tồn tại trong hệ thống |

---

### 5.7. `POST /api/auth/resend-otp` — Gửi lại mã OTP

**Quyền:** Public · **Success:** `200 OK`

Sinh và gửi lại mã OTP mới cho tài khoản chưa xác thực (ghi đè mã cũ trên Redis và reset TTL, đồng thời reset bộ đếm nhập sai).

> ⏱️ **Thời gian chờ giữa 2 lần gửi:** mỗi email chỉ được xin mã mới sau **60 giây** (`otp.resend-cooldown-seconds`) — chống spam hòm thư và cạn quota SMTP. Gọi sớm hơn sẽ nhận `409`. Lưu ý: lần gửi tự động lúc **đăng ký cũng tính**, nên ngay sau khi đăng ký phải chờ hết cooldown mới gọi được endpoint này.

**Request body — `ResendOtpRequest`:**

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `email` | string | ✅ | `@NotBlank`, đúng định dạng email |

```json
{ "email": "a.nguyen@example.com" }
```

**Response `200`:**

```json
{ "message": "otp resent", "data": null }
```

**Lỗi:**

| Status | `message` | Điều kiện |
|---:|---|---|
| 400 | `Request validation failed` | `email` rỗng hoặc sai định dạng |
| 404 | `user not found` | Email không tồn tại trong hệ thống |
| 409 | `Email is already verified` | Tài khoản đã xác thực OTP trước đó |
| 409 | `Please wait 60 seconds before requesting another OTP` | Còn trong thời gian chờ (`otp.resend-cooldown-seconds`) |
| 503 | `Could not send email. Please try again later` | Gửi mail thất bại (sai cấu hình SMTP, mất kết nối) |

---

## 6. User API — `/api/users`

### 6.1. `PATCH /api/users/password` — Đổi mật khẩu

**Quyền:** Cần đăng nhập · **Success:** `200 OK` · **User đích:** lấy từ claim `userId` trong access token.

**Request body — `ChangePasswordRequest`:**

| Field | Kiểu | Bắt buộc | Alias JSON được chấp nhận |
|---|---|:---:|---|
| `oldPassword` | string | ✅ | `oldpassword`, `old_password`, `currentPassword`, `currentpassword`, `current_password` |
| `newPassword` | string | ✅ | `newpassword`, `new_password` |
| `confirmPassword` | string | ✅ | `confirmpassword`, `confirm_password` |

```json
{
  "oldPassword": "secret123",
  "newPassword": "newSecret456",
  "confirmPassword": "newSecret456"
}
```

**Response `200`:**

```json
{ "message": "success", "data": null }
```

**Lỗi:**

| Status | `message` |
|---:|---|
| 400 | `Request validation failed` — `old password is required` / `new password is required` / `confirm password is required` |
| 409 | `Old password does not match` |
| 409 | `New password must be different from old password` |
| 409 | `Confirm password does not match` |
| 401 | *(body rỗng)* — chưa đăng nhập |

> Không có ràng buộc độ dài cho `newPassword` ở endpoint này — FE nên tự validate.

---

### 6.2. `PATCH /api/users` — Cập nhật thông tin user

**Quyền:** Cần đăng nhập · **Success:** `200 OK`

**Request body — `UserRequest`:**

| Field | Kiểu | Bắt buộc | Ghi chú |
|---|---|:---:|---|
| `fullname` | string | ✅ | ≤ 100 ký tự. Alias: `fullName` |
| `email` | string | ✅ | **Dùng để XÁC ĐỊNH user cần update** — không phải để đổi email |
| `phone` | string | ❌ | ≤ 20 ký tự |
| `password` | string | ❌ | **Bị bỏ qua** — không dùng để đổi mật khẩu (dùng `PATCH /api/users/password`) |
| `avatar` | string | ❌ | Nếu khác `null`/rỗng thì cập nhật `avatarUrl` |

> ⚠️ **Lưu ý quan trọng cho FE:** endpoint này tìm user theo `email` **trong body**, **không** theo token. Body `email` bắt buộc phải là email của chính user đang đăng nhập; endpoint hiện **không kiểm tra** quyền sở hữu. Ngoài ra `fullname` và `phone` luôn bị ghi đè (thiếu → thành chuỗi rỗng) nên **phải gửi đủ toàn bộ field**.

```json
{
  "fullname": "Nguyen Van A",
  "email": "a.nguyen@example.com",
  "phone": "0911111111",
  "avatar": "b3f1c2d4-....png"
}
```

**Response `200`:** `data` là `UserResponse`.

```json
{
  "message": "success",
  "data": {
    "id": 12,
    "email": "a.nguyen@example.com",
    "fullname": "Nguyen Van A",
    "phone": "0911111111",
    "avatarUrl": "b3f1c2d4-....png",
    "role": "CANDIDATE"
  }
}
```

**Lỗi:** `400` validation · `404` `user not found` (email không tồn tại) · `401` chưa đăng nhập.

---

## 7. File API — `/api/files` và `/uploads`

### 7.1. `POST /api/files/upload` — Upload file

**Quyền:** Public · **Success:** `201 Created` · **Content-Type:** `multipart/form-data`

| Form field | Kiểu | Bắt buộc |
|---|---|:---:|
| `file` | binary | ✅ (tên field **phải** là `file`) |

**Giới hạn:** `max-file-size` = `max-request-size` = **10MB** (env `MAX_UPLOAD_SIZE`).

**Response `201`:** `data` là **tên file đã lưu** (string), dạng `{uuid}{phần mở rộng}`.

```json
{
  "message": "create file success",
  "data": "b3f1c2d4-9a77-4e2f-9d3c-1a2b3c4d5e6f.pdf"
}
```

> - File rỗng → `data` là chuỗi rỗng `""` và vẫn trả `201`. FE nên tự chặn.
> - Không giới hạn loại file (mọi extension đều được chấp nhận).
> - Dùng giá trị `data` này gán cho `avatar` (user), `logo` (company), `fileUrl`/`fileName` (resume).
> - File được lưu vào **Cloudflare R2** (object storage), **không** còn lưu ở thư mục local. `data` là **object key** trong bucket, cách dùng ở FE **không đổi**.

**Lỗi:** `500` `Could not store uploaded file` (lỗi khi ghi lên R2 — sai credentials, bucket không tồn tại, hoặc mất kết nối).

**Ví dụ (FE):**

```js
const form = new FormData();
form.append("file", fileInput.files[0]);
const res = await fetch(`${BASE_URL}/api/files/upload`, { method: "POST", body: form });
const { data: storedName } = await res.json();
// URL hiển thị: `${BASE_URL}/uploads/${storedName}`
```

### 7.2. `GET /uploads/{fileName}` — Tải file

**Quyền:** Public · Trả về file nhị phân (không phải JSON). App đọc object từ **Cloudflare R2** rồi stream về — URL giữ nguyên `/uploads/{fileName}` như trước, FE **không cần đổi**.

- `Content-Type` lấy theo loại file đã lưu; kèm header `Content-Disposition: inline`.
- Không tìm thấy object → **`404`** `File not found`. Lỗi đọc R2 khác → `500` `Could not read uploaded file`.
- Bucket ở chế độ **private** — client không truy cập thẳng R2, luôn đi qua endpoint này.

---

## 8. Job API (Public / Ứng viên) — `/api/jobs`

Toàn bộ nhóm này **không cần token**, và **chỉ trả job có `status != CLOSED`** (tức `OPEN` hoặc `PAUSED`).

### 8.1. `GET /api/jobs` — Danh sách job chưa đóng

**📄 Đã phân trang.** Query params: `page` (mặc định `0`), `size` (mặc định `10`, tối đa `100`), `sort` (mặc định `id,asc`) — xem mục **1.8**.

**Response `200`:** `data` là `Page<JobResponse>` — mảng phần tử nằm trong `data.content`.

```json
{
  "message": "success",
  "data": {
    "content": [
      {
        "id": 5,
        "title": "Java Backend Developer",
        "description": "Phát triển hệ thống backend",
        "requirements": "3+ năm Spring Boot",
        "location": "Hà Nội",
        "employmentType": "FULLTIME",
        "company": {
          "id": 1,
          "name": "FPT Software",
          "logo": "logo.png",
          "email": "contact@fpt.com",
          "website": "https://fpt.com",
          "description": "Công ty phần mềm",
          "address": "Hà Nội",
          "createdAt": 1750598400.000000000,
          "updatedAt": null,
          "isActive": true
        },
        "salaryMin": 20000000,
        "salaryMax": 35000000,
        "status": "OPEN",
        "createdBy": {
          "id": 13,
          "email": "b.tran@example.com",
          "fullname": "Tran Thi B",
          "phone": "0900000002",
          "avatarUrl": "default-avatar.png",
          "active": true,
          "role": "RECRUITER"
        },
        "createdAt": 1750598400.000000000,
        "updatedAt": null
      }
    ],
    "totalElements": 42,
    "totalPages": 5,
    "number": 0,
    "size": 10,
    "numberOfElements": 1,
    "first": true,
    "last": false,
    "empty": false
  }
}
```

### 8.2. `GET /api/jobs/search?title={title}` — Tìm job theo tiêu đề

**📄 Đã phân trang.** Query bổ sung `page`, `size`, `sort` — xem mục **1.8**.

| Query param | Kiểu | Bắt buộc | Ghi chú |
|---|---|:---:|---|
| `title` | string | ✅ | Tìm gần đúng (`LIKE`), loại trừ job `CLOSED` |
| `page`, `size`, `sort` | | ❌ | Mặc định `page=0`, `size=10`, `sort=id,asc` |

> Thiếu `title` → `400` (`MissingServletRequestParameterException`, body mặc định của Spring, **không** theo `ApiError`).

**Response `200`:** `Page<JobResponse>` (mảng rỗng ở `data.content` nếu không khớp).

### 8.3. `GET /api/jobs/{id}` — Chi tiết job

| Path param | Kiểu |
|---|---|
| `id` | number |

**Response `200`:** `JobResponse`.

**Lỗi:** `404` `Job not found` — khi id không tồn tại **hoặc** job có `status = CLOSED` (cố tình trả 404 để không lộ sự tồn tại của job đã đóng).

### 8.4. `GET /api/jobs/category/{categoryId}` — Job theo ngành nghề

**📄 Đã phân trang** (`page`, `size`, `sort` — mặc định `id,asc`).

| Path param | Kiểu |
|---|---|
| `categoryId` | number |

**Response `200`:** `Page<JobResponse>`, chỉ gồm job có `status != CLOSED`.

> `categoryId` không tồn tại → trả **`Page` rỗng**, không phải `404` (endpoint lọc, không phải endpoint tra cứu category).
> Muốn lấy danh sách category để đổ dropdown/bộ lọc, dùng `GET /api/categories` (mục 22).

---

## 9. Company API (Public / Ứng viên) — `/api/companies`

Nhóm này dành cho ứng viên và trang public, **không cần token**, và **chỉ trả về công ty có `isActive = true`**.
Công ty đã bị ngưng hoạt động (`isActive = false`) hoàn toàn ẩn khỏi nhóm này — muốn xem cần dùng nhóm admin (mục 15).

### 9.1. `GET /api/companies` — Danh sách công ty đang hoạt động

**Quyền:** Public · **Success:** `200 OK` · **📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=id,asc`)

**Response `200`:** `data` là `Page<CompanyResponse>` — mảng phần tử ở `data.content` (rỗng nếu chưa có công ty nào hoạt động).

```json
{
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "FPT Software",
        "logo": "b3f1c2d4-9a77-4e2f-9d3c-1a2b3c4d5e6f.png",
        "email": "contact@fpt.com",
        "website": "https://fpt.com",
        "description": "Công ty phần mềm hàng đầu",
        "address": "Hà Nội",
        "createdAt": 1750598400.000000000,
        "updatedAt": null,
        "isActive": true
      }
    ],
    "totalElements": 1,
    "totalPages": 1,
    "number": 0,
    "size": 10,
    "first": true,
    "last": true,
    "empty": false
  }
}
```

> Mọi phần tử trả về luôn có `isActive: true`.

### 9.2. `GET /api/companies/search?name={name}` — Tìm công ty theo tên

**Quyền:** Public · **Success:** `200 OK`

| Query param | Kiểu | Bắt buộc | Ghi chú |
|---|---|:---:|---|
| `name` | string | ✅ | Tìm **gần đúng, không phân biệt hoa thường** (`LIKE name%`), chỉ trong các công ty `isActive = true` |

**Ví dụ:** `GET /api/companies/search?name=fpt` → khớp `"FPT Software"`, `"Fpt Telecom"`.

**📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=id,asc`).

**Response `200`:** `data` là `Page<CompanyResponse>` (cấu trúc trong `data.content` giống mục 9.1). Không khớp → `data.content = []`, `data.empty = true` (**không** phải `404`).

**Lỗi:**

| Status | Điều kiện |
|---:|---|
| 400 | Thiếu param `name` (`MissingServletRequestParameterException` — body mặc định của Spring, **không** theo `ApiError`) |

> Truyền `name=` (chuỗi rỗng) là hợp lệ và khớp **mọi** công ty đang hoạt động (`LIKE %%`) — FE nên chặn gọi khi ô tìm kiếm trống, hoặc dùng `GET /api/companies` thay thế.

### 9.3. `GET /api/companies/{id}` — Chi tiết công ty

**Quyền:** Public · **Success:** `200 OK`

| Path param | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | ID công ty |

**Response `200`:** `data` là `CompanyResponse`.

```json
{
  "message": "success",
  "data": {
    "id": 1,
    "name": "FPT Software",
    "logo": "b3f1c2d4-9a77-4e2f-9d3c-1a2b3c4d5e6f.png",
    "email": "contact@fpt.com",
    "website": "https://fpt.com",
    "description": "Công ty phần mềm hàng đầu",
    "address": "Hà Nội",
    "createdAt": 1750598400.000000000,
    "updatedAt": null,
    "isActive": true
  }
}
```

**Lỗi:**

| Status | `message` | Điều kiện |
|---:|---|---|
| 404 | `Company not found` | ID không tồn tại **hoặc** công ty có `isActive = false` |
| 400 | *(body mặc định Spring)* | `id` không phải số (ví dụ `/api/companies/abc`) |

> Giống cách `GET /api/jobs/{id}` xử lý job `CLOSED`: công ty đã ngưng hoạt động trả **404** thay vì 403, để không lộ sự tồn tại của bản ghi.

---

## 10. Candidate API — `/api/candidates`

**Quyền:** Cần đăng nhập (mọi role).

### 10.1. `POST /api/candidates` — Tạo ứng viên

**Success:** `201 Created` · Request/response **giống hệt** `POST /api/auth/register` (mục 5.1), khác là endpoint này yêu cầu token. Dùng cho admin tạo ứng viên từ trang quản trị.

### 10.2. `GET /api/candidates` — Danh sách ứng viên

**📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=id,asc`).

**Response `200`:** `data` là `Page<CandidateResponse>` — mảng ở `data.content` (mỗi phần tử đã kèm `user`).

### 10.3. `GET /api/candidates/profile` — Hồ sơ ứng viên đang đăng nhập

Lấy `userId` từ token (candidate dùng chung khoá chính với user).

**Response `200`:** `CandidateResponse`.

**Lỗi:** `404` `Candidate not found` — nếu user đang đăng nhập không phải ứng viên (ví dụ recruiter/admin gọi endpoint này) · `401` chưa đăng nhập.

### 10.4. `PATCH /api/candidates` — Cập nhật hồ sơ ứng viên đang đăng nhập

**Request body:** `CandidateRequest` (giống mục 5.1).

> ⚠️ Đây là **cập nhật toàn phần**: mọi field trong `CandidateRequest` đều bị ghi đè, field không gửi sẽ thành `null` (riêng `fullname`/`phone` thành chuỗi rỗng). FE **phải gửi đủ toàn bộ dữ liệu hồ sơ**, kể cả field không thay đổi.
> - `email` trong body **không** đổi được email tài khoản.
> - `avatar` chỉ được cập nhật khi khác `null` và khác rỗng.
> - `password` bị bỏ qua.

**Response `200`:** `CandidateResponse`.

**Lỗi:** `400` validation · `404` `Candidate not found` · `401`.

---

## 11. Resume API — `/api/resumes`

**Quyền:** Cần đăng nhập (mọi role).

> ⚠️ Các endpoint dưới đây **không kiểm tra quyền sở hữu**: `candidateId` lấy từ body/path chứ không từ token, nên bất kỳ user đăng nhập nào cũng đọc/sửa/xoá được CV của người khác. FE cần tự giới hạn theo `candidateId` của user hiện tại.

### 11.1. `POST /api/resumes` — Tạo CV

**Success:** `201 Created`

**Request body — `ResumeRequest`:**

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `candidateId` | number | ✅ | `Candidate id is required` |
| `fileName` | string | ✅ | `File name is required` — tên hiển thị cho người dùng |
| `fileUrl` | string | ✅ | `File url is required` — tên file trả về từ `POST /api/files/upload` |

```json
{
  "candidateId": 12,
  "fileName": "CV_NguyenVanA.pdf",
  "fileUrl": "b3f1c2d4-9a77-4e2f-9d3c-1a2b3c4d5e6f.pdf"
}
```

**Response `201`:**

```json
{
  "message": "create success",
  "data": {
    "id": 7,
    "candidateId": 12,
    "fileName": "CV_NguyenVanA.pdf",
    "fileUrl": "b3f1c2d4-9a77-4e2f-9d3c-1a2b3c4d5e6f.pdf",
    "createdAt": 1750598400.000000000
  }
}
```

**Lỗi:** `400` validation · `404` `Candidate not found`.

### 11.2. `GET /api/resumes` — Danh sách tất cả CV

**📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=id,asc`).

**Response `200`:** `Page<ResumeResponse>` — mảng ở `data.content`.

### 11.3. `GET /api/resumes/{id}` — Chi tiết CV

**Response `200`:** `ResumeResponse` · **Lỗi:** `404` `Resume not found`.

### 11.4. `GET /api/resumes/candidate/{candidateId}` — CV theo ứng viên

**📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=id,asc`).

**Response `200`:** `Page<ResumeResponse>` — mảng ở `data.content` · **Lỗi:** `404` `Candidate not found`.

### 11.5. `PATCH /api/resumes/{id}` — Cập nhật CV

**Request body:** `ResumeRequest` (cập nhật toàn phần — phải gửi đủ 3 field).

**Response `200`:** `ResumeResponse` · **Lỗi:** `400` validation · `404` `Resume not found` / `Candidate not found`.

### 11.6. `DELETE /api/resumes/{id}` — Xoá CV

**Response `200`:**

```json
{ "message": "delete success", "data": null }
```

**Lỗi:**

| Status | `message` | Điều kiện |
|---:|---|---|
| 404 | `Resume not found` | ID không tồn tại |
| 409 | `Cannot delete a resume that is attached to an application` | CV đang được đính kèm trong ít nhất một đơn ứng tuyển (`applications.resume_id`) |

> ⚠️ CV đã dùng để nộp đơn **không xoá được** — ràng buộc khoá ngoại bảo toàn lịch sử đơn ứng tuyển. Muốn xoá phải xử lý/xoá các đơn liên quan trước.

---

## 12. Recruiter API — `/api/recruiters`

**Quyền:** Cần đăng nhập (mọi role — **không** giới hạn `RECRUITER` vì path không khớp pattern `/api/recruiter/**`).

### 12.1. `GET /api/recruiters` — Danh sách recruiter

**📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=id,asc`).

**Response `200`:** `Page<RecruiterResponse>` — mảng ở `data.content` (mỗi phần tử kèm `user` và `company`).

### 12.2. `GET /api/recruiters/profile` — Hồ sơ recruiter đang đăng nhập

Lấy `userId` từ token (recruiter dùng chung khoá chính với user).

**Response `200`:** `RecruiterResponse` · **Lỗi:** `404` `Recruiter not found` nếu user không phải recruiter.

### 12.3. `PATCH /api/recruiters/{id}` — Cập nhật recruiter

| Path param | Kiểu | Ghi chú |
|---|---|---|
| `id` | number | Chính là `userId` của recruiter |

**Request body:** `RecruiterRequest` (mục 5.2) — **cập nhật toàn phần**, `companyId`/`position` không gửi sẽ bị set `null`.

**Response `200`:** `RecruiterResponse` · **Lỗi:** `400` validation · `404` `Recruiter not found` / `Company not found`.

> ⚠️ Không kiểm tra quyền sở hữu — id lấy từ path, FE nên chỉ truyền id của chính user đang đăng nhập.

---

## 13. Recruiter Job API — `/api/recruiter/jobs`

**Quyền:** `ROLE_RECRUITER` hoặc `ROLE_ADMIN`.

### 13.1. `POST /api/recruiter/jobs` — Tạo job

**Success:** `201 Created`

**Request body — `JobRequest`:**

| Field | Kiểu | Bắt buộc | Validation / Ghi chú |
|---|---|:---:|---|
| `title` | string | ✅ | Không rỗng, ≤ 150 ký tự |
| `description` | string | ❌ | Không giới hạn độ dài ở tầng DTO |
| `requirements` | string | ❌ | |
| `location` | string | ❌ | ≤ 100 ký tự |
| `employmentType` | `EmploymentType` | ❌ | `FULLTIME` \| `PARTTIME` |
| `companyId` | number | ✅ | `Company is required` |
| `categoryId` | number | ✅ | `Category is required`. Với recruiter phải là category **đang hoạt động** (`isActive = true`) — lấy từ `GET /api/categories` (mục 22) |
| `salaryMin` | number | ❌ | ≥ 0 |
| `salaryMax` | number | ❌ | ≥ 0 (**không** có ràng buộc `salaryMax >= salaryMin`) |
| `status` | `JobStatus` | ❌ | Mặc định `OPEN` khi tạo mới |
| `createdBy` | number | ❌ | **FE không cần gửi** — server luôn ghi đè bằng `userId` từ token |

```json
{
  "title": "Java Backend Developer",
  "description": "Phát triển hệ thống backend",
  "requirements": "3+ năm Spring Boot",
  "location": "Hà Nội",
  "employmentType": "FULLTIME",
  "companyId": 1,
  "categoryId": 3,
  "salaryMin": 20000000,
  "salaryMax": 35000000
}
```

**Response `201`:** `JobResponse` (xem mẫu ở mục 8.1, `message` = `"create success"`).

**Lỗi:** `400` validation / enum sai · `404` `Company not found with id: {id}` · `404` `Category not found` · `409` `Category is no longer available` · `403` sai role.

> ⚠️ **Breaking change:** `categoryId` là bắt buộc. Client cũ không gửi field này sẽ nhận `400` `Request validation failed` với `details.categoryId = "Category is required"`. FE cần gọi `GET /api/categories` để đổ dropdown trước khi submit form tạo/sửa job.

> 🔒 **Recruiter chỉ được chọn category `isActive = true`.** Gửi `categoryId` của category đã bị admin tắt → **`409` `Category is no longer available`**. Vì `GET /api/categories` vốn chỉ trả category đang hoạt động nên dropdown dựng từ đó luôn hợp lệ; lỗi này chỉ xảy ra khi admin tắt category ngay giữa lúc recruiter đang mở form. Ràng buộc này **không áp dụng cho admin** (mục 14).

### 13.2. `GET /api/recruiter/jobs` — Job do mình tạo

**📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=id,asc`).

Lọc theo `createdBy = userId` trong token. **Response `200`:** `Page<JobResponse>` — mảng ở `data.content` (gồm cả job `CLOSED`).

### 13.3. `GET /api/recruiter/jobs/search?title={title}` — Tìm job của mình

**📄 Đã phân trang** (`page`, `size`, `sort` bổ sung — xem mục 1.8).

| Query param | Kiểu | Bắt buộc |
|---|---|:---:|
| `title` | string | ✅ |
| `page`, `size`, `sort` | | ❌ |

Lọc theo `title LIKE` **và** `createdBy = userId` trong token. **Response `200`:** `Page<JobResponse>` — mảng ở `data.content`.

### 13.3b. `GET /api/recruiter/jobs/category/{categoryId}` — Job của mình theo ngành nghề

**📄 Đã phân trang** (mặc định `sort=id,asc`).

Lọc theo `category.id = categoryId` **và** `createdBy = userId` trong token (gồm cả job `CLOSED`).

**Response `200`:** `Page<JobResponse>` — `categoryId` không tồn tại thì trả `Page` rỗng, không phải `404`.

### 13.4. `PATCH /api/recruiter/jobs/{id}` — Cập nhật job

**Request body:** `JobRequest`.

> ⚠️ **Cập nhật toàn phần** — mọi field đều bị ghi đè, field không gửi thành `null`. Ngoại lệ: `status` chỉ đổi khi gửi khác `null`; `createdBy` không thay đổi.
> ⚠️ **Không kiểm tra quyền sở hữu**: recruiter có thể sửa job của recruiter khác nếu biết `id`.

**Response `200`:** `JobResponse` · **Lỗi:** `400` validation · `404` `Job not found` / `Company not found with id: {id}` / `Category not found with id: {id}`.

### 13.5. `PATCH /api/recruiter/jobs/{id}/active` — Mở job

Đặt `status = OPEN`. **Response `200`:** `JobResponse` · **Lỗi:** `404` `Job not found`.

### 13.6. `PATCH /api/recruiter/jobs/{id}/deactivate` — Đóng job

Đặt `status = CLOSED` (job sẽ biến mất khỏi các API public `/api/jobs`). **Response `200`:** `JobResponse` · **Lỗi:** `404` `Job not found`.

> Không có endpoint nào đặt `status = PAUSED` trực tiếp — muốn `PAUSED` phải dùng `PATCH .../{id}` với `"status": "PAUSED"`.

---

## 14. Admin Job API — `/api/admin/jobs`

**Quyền:** `ROLE_ADMIN`. Khác nhóm recruiter ở chỗ **thấy toàn bộ job của mọi người, kể cả `CLOSED`**.

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| POST | `/api/admin/jobs` | Tạo job (`createdBy` = admin đang đăng nhập) | `JobRequest` | `201` `JobResponse` |
| GET | `/api/admin/jobs` | Tất cả job · **📄 Page** | `page`, `size`, `sort` | `200` `Page<JobResponse>` |
| GET | `/api/admin/jobs/search?title=` | Tìm theo tiêu đề, không lọc `CLOSED` · **📄 Page** | query `title` (bắt buộc) + `page`, `size`, `sort` | `200` `Page<JobResponse>` |
| GET | `/api/admin/jobs/category/{categoryId}` | Job theo ngành nghề, không lọc `CLOSED` · **📄 Page** | `page`, `size`, `sort` | `200` `Page<JobResponse>` |
| PATCH | `/api/admin/jobs/{id}` | Cập nhật toàn phần | `JobRequest` | `200` `JobResponse` |
| PATCH | `/api/admin/jobs/{id}/active` | `status = OPEN` | — | `200` `JobResponse` |
| PATCH | `/api/admin/jobs/{id}/deactivate` | `status = CLOSED` | — | `200` `JobResponse` |

Chi tiết `JobRequest` và các lỗi: xem mục 13.1. Quy ước phân trang: xem mục **1.8**.

> 🔓 **Admin không bị giới hạn category.** Khác recruiter, admin gửi được `categoryId` của cả category đã tắt (`isActive = false`) — hữu ích khi cần sửa lại job cũ đang gắn category đã ngừng dùng mà không phải bật lại category đó.

> Nhóm admin **không có** `GET /api/admin/jobs/{id}` và **không có** `DELETE` (mặc dù `JobUseCase.delete()` tồn tại, chưa endpoint nào expose). Muốn xem chi tiết một job, dùng `GET /api/jobs/{id}` (chỉ với job chưa đóng).

---

## 15. Admin Company API — `/api/admin/companies`

**Quyền:** `ROLE_ADMIN`.

### 15.1. `POST /api/admin/companies` — Tạo công ty

**Success:** `201 Created`

**Request body — `CompanyRequest`:**

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `name` | string | ✅ | Không rỗng, ≤ 255 ký tự |
| `logo` | string | ❌ | ≤ 255 ký tự — tên file từ `POST /api/files/upload` |
| `email` | string | ✅ | Không rỗng, định dạng email, ≤ 255 ký tự |
| `website` | string | ❌ | ≤ 255 ký tự |
| `description` | string | ✅ | Không rỗng, **≤ 255 ký tự** |
| `address` | string | ✅ | Không rỗng, ≤ 255 ký tự |

```json
{
  "name": "FPT Software",
  "logo": "b3f1c2d4-....png",
  "email": "contact@fpt.com",
  "website": "https://fpt.com",
  "description": "Công ty phần mềm hàng đầu",
  "address": "Hà Nội"
}
```

**Response `201`:** `CompanyResponse`, `isActive` luôn = `true` khi mới tạo.

**Lỗi:** `400` validation.

> Không kiểm tra trùng tên hay email công ty — có thể tạo nhiều công ty giống nhau.

### 15.2. Các endpoint còn lại

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| GET | `/api/admin/companies` | Tất cả công ty · **📄 Page** | `page`, `size`, `sort` | `200` `Page<CompanyResponse>` |
| GET | `/api/admin/companies/active` | Chỉ công ty `isActive = true` · **📄 Page** | `page`, `size`, `sort` | `200` `Page<CompanyResponse>` |
| GET | `/api/admin/companies/{id}` | Chi tiết | — | `200` `CompanyResponse`, `404` `Company not found` |
| PATCH | `/api/admin/companies/{id}` | Cập nhật **toàn phần** | `CompanyRequest` | `200` `CompanyResponse` |
| PATCH | `/api/admin/companies/{id}/active` | `isActive = true` | — | `200` `CompanyResponse` |
| PATCH | `/api/admin/companies/{id}/deactivate` | `isActive = false` | — | `200` `CompanyResponse` |

Quy ước phân trang: xem mục **1.8**.

> ⚠️ `PATCH /api/admin/companies/{id}` ghi đè toàn bộ field (kể cả set `logo`/`website` thành `null` nếu không gửi) — FE phải gửi đủ dữ liệu.
> `deactivate` công ty **không** đóng các job thuộc công ty đó; job vẫn hiển thị ở `/api/jobs`.

---

## 16. Application API — Ứng tuyển

Một ứng viên ứng tuyển được nhiều job, một job nhận được nhiều đơn (quan hệ n–n qua bảng `applications`, có dữ liệu riêng cho từng đơn).

API tách theo vai trò: ứng viên dùng `/api/applications`, recruiter dùng `/api/recruiter/applications`, admin dùng `/api/admin/applications`.

### 16.1. Luồng trạng thái (state machine)

```
APPLICATION_CREATED ──► SCREENING ──► INTERVIEW ──► OFFER ──► HIRED
        │                   │             │           │
        └───────────────────┴─────────────┴───────────┴──────► REJECTED

(mọi trạng thái chưa kết thúc) ──► WITHDRAWN   ← chỉ ứng viên được thực hiện
```

| Trạng thái hiện tại | Được chuyển sang |
|---|---|
| `APPLICATION_CREATED` | `SCREENING`, `REJECTED`, `WITHDRAWN` |
| `SCREENING` | `INTERVIEW`, `REJECTED`, `WITHDRAWN` |
| `INTERVIEW` | `OFFER`, `REJECTED`, `WITHDRAWN` |
| `OFFER` | `HIRED`, `REJECTED`, `WITHDRAWN` |
| `HIRED`, `REJECTED`, `WITHDRAWN` | *(kết thúc — không chuyển được nữa)* |

- Chuyển sai bước → **409** `Invalid application status transition from X to Y`.
- Chuyển sang **chính trạng thái hiện tại** → **200**, không lỗi (idempotent).
- 🔒 **`OFFER` và `HIRED` yêu cầu đã phỏng vấn đạt:** đơn phải có **ít nhất một lịch phỏng vấn với `result = PASSED`** (xem mục 20). Nếu chưa → **409** `Application must have a passed interview before moving to OFFER` (hoặc `HIRED`).
- **`WITHDRAWN` chỉ ứng viên đặt được** qua endpoint `withdraw`. Recruiter/admin gửi `{"status":"WITHDRAWN"}` → **409** `Only the candidate can withdraw an application`.

### 16.2. Quy ước quyền sở hữu — luôn trả `404`, không phải `403`

Truy cập đơn không thuộc về mình trả về **`404` `Application not found`** — **giống hệt** khi đơn không tồn tại. Đây là chủ ý: không xác nhận sự tồn tại của đơn người khác.

| Vai trò | Phạm vi nhìn thấy |
|---|---|
| Ứng viên | Chỉ đơn do chính mình nộp |
| Recruiter | Chỉ đơn ứng tuyển vào job **do chính mình tạo** (`job.createdBy`) |
| Admin | Tất cả |

> Job có `createdBy = null` (job mồ côi) không thuộc recruiter nào → mọi recruiter đều nhận `404`.
> `GET /api/recruiter/applications/job/{jobId}` với job của người khác trả `200 []` (mảng rỗng), không phải `404`.

### 16.3. `POST /api/applications` — Ứng tuyển vào job

**Quyền:** `ROLE_CANDIDATE` · **Success:** `201 Created`

**Request body — `JobApplicationRequest`:**

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `jobId` | number | ✅ | `Job is required` |
| `resumeId` | number | ❌ | CV **phải thuộc về chính ứng viên đang đăng nhập** |
| `source` | string | ❌ | ≤ 100 ký tự |
| `expectedSalary` | number | ❌ | ≥ 0 |
| `note` | string | ❌ | — |

> ⚠️ **Không gửi `candidateId` / `status`** — hai field này không tồn tại trong request. Server tự lấy `candidateId` từ JWT và luôn đặt `status = APPLICATION_CREATED`. Gửi thừa sẽ bị bỏ qua.

**Ví dụ request:**

```json
{
  "jobId": 3,
  "resumeId": 1,
  "source": "web",
  "expectedSalary": 1500,
  "note": "Mong muốn làm việc tại HN"
}
```

**Ví dụ response `201`:**

```json
{
  "message": "create success",
  "data": {
    "id": 1,
    "candidate": {
      "id": 6,
      "user": {
        "id": 6, "email": "a.nguyen@example.com", "fullname": "Nguyen Van A",
        "phone": "0900000001", "avatarUrl": "default-avatar.png", "active": true, "role": "CANDIDATE"
      },
      "linkedinUrl": null, "githubUrl": null, "portfolioUrl": null,
      "currentPosition": "Java Developer", "yearsOfExperience": 3,
      "createdAt": 1750598400.000000000, "updatedAt": null,
      "email": "a.nguyen@example.com", "fullname": "Nguyen Van A", "phone": "0900000001"
    },
    "job": {
      "id": 3, "title": "Java Backend Developer", "description": "...", "requirements": "...",
      "location": "Hà Nội", "employmentType": "FULLTIME",
      "company": { "id": 1, "name": "FPT Software", "logo": "logo.png", "email": "contact@fpt.com", "website": "https://fpt.com", "description": "Công ty phần mềm", "address": "Hà Nội", "createdAt": 1750598400.000000000, "updatedAt": null, "isActive": true },
      "salaryMin": 20000000, "salaryMax": 35000000, "status": "OPEN",
      "createdBy": { "id": 13, "email": "b.tran@example.com", "fullname": "Tran Thi B", "phone": "0900000002", "avatarUrl": "default-avatar.png", "active": true, "role": "RECRUITER" },
      "createdAt": 1750598400.000000000, "updatedAt": null
    },
    "resume": {
      "id": 1, "candidateId": 6, "fileName": "CV_NguyenVanA.pdf",
      "fileUrl": "b3f1c2d4-....pdf", "createdAt": 1750598400.000000000
    },
    "status": "APPLICATION_CREATED",
    "source": "web",
    "expectedSalary": 1500,
    "note": "Mong muốn làm việc tại HN",
    "appliedAt": 1784211852.801741600,
    "updatedAt": null
  }
}
```

**Lỗi:**

| Status | Message | Khi nào |
|---|---|---|
| `400` | `Job is required` | Thiếu `jobId` |
| `403` | *(body rỗng)* | Token không phải `ROLE_CANDIDATE` |
| `404` | `Job not found` | `jobId` không tồn tại |
| `404` | `Resume not found` | CV không tồn tại **hoặc** là CV của ứng viên khác |
| `409` | `Candidate has already applied to this job` | Đã ứng tuyển job này rồi |
| `409` | `Candidate can only apply to an open job` | Job đang `PAUSED` / `CLOSED` |

> **Không apply lại được sau khi đã rút đơn** — ràng buộc trùng tính trên cặp `(candidateId, jobId)` bất kể trạng thái.

### 16.4. `GET /api/applications` — Đơn của chính mình

**Quyền:** `ROLE_CANDIDATE` · **Success:** `200` `Page<JobApplicationResponse>` · **📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8).

Sắp xếp mặc định: `sort=appliedAt,desc` (mới nhất trước). Mảng phần tử ở `data.content`.

### 16.5. `GET /api/applications/{id}` — Chi tiết đơn của chính mình

**Quyền:** `ROLE_CANDIDATE` · **Success:** `200` `JobApplicationResponse` · **Lỗi:** `404` `Application not found` (không tồn tại **hoặc** không phải đơn của mình)

### 16.6. `PATCH /api/applications/{id}/withdraw` — Rút đơn

**Quyền:** `ROLE_CANDIDATE` · **Success:** `200` `JobApplicationResponse` (`status = WITHDRAWN`) · **Không có request body.**

| Status | Message | Khi nào |
|---|---|---|
| `404` | `Application not found` | Không tồn tại hoặc không phải đơn của mình |
| `409` | `Invalid application status transition from HIRED to WITHDRAWN` | Đơn đã `HIRED` / `REJECTED` |

> Rút đơn đã `WITHDRAWN` → `200` (idempotent), không lỗi.

### 16.7. Recruiter — `/api/recruiter/applications`

**Quyền:** `ROLE_RECRUITER` hoặc `ROLE_ADMIN`. Mọi endpoint chỉ thấy đơn của job do chính mình tạo (mục 16.2).

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| GET | `/api/recruiter/applications` | Đơn vào mọi job của mình · **📄 Page** | `page`, `size`, `sort` | `200` `Page<JobApplicationResponse>` |
| GET | `/api/recruiter/applications/job/{jobId}` | Đơn theo một job của mình · **📄 Page** | `page`, `size`, `sort` | `200` `Page<JobApplicationResponse>` (job người khác → `content = []`) |
| GET | `/api/recruiter/applications/{id}` | Chi tiết một đơn | — | `200` `JobApplicationResponse`, `404` |
| PATCH | `/api/recruiter/applications/{id}/status` | Chuyển trạng thái | `ApplicationStatusRequest` | `200` `JobApplicationResponse` |

Quy ước phân trang: mặc định `sort=appliedAt,desc` — xem mục **1.8**.

**`ApplicationStatusRequest`:**

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `status` | `ApplicationStatus` | ✅ | `Status is required`. Không nhận `WITHDRAWN` |

**Ví dụ:** `PATCH /api/recruiter/applications/1/status` với `{"status":"SCREENING"}` → `200`, `status = SCREENING`, `updatedAt` được cập nhật.

**Lỗi:** `400` `Status is required` · `400` `Malformed request or unsupported enum value` · `404` `Application not found` · `409` sai bước chuyển · `409` `Only the candidate can withdraw an application` · `409` `Application must have a passed interview before moving to OFFER/HIRED`

### 16.8. Admin — `/api/admin/applications`

**Quyền:** `ROLE_ADMIN`. Không giới hạn phạm vi.

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| GET | `/api/admin/applications` | Tất cả đơn · **📄 Page** | `page`, `size`, `sort` | `200` `Page<JobApplicationResponse>` |
| GET | `/api/admin/applications/{id}` | Chi tiết đơn bất kỳ | — | `200`, `404` `Application not found` |
| GET | `/api/admin/applications/job/{jobId}` | Đơn theo job bất kỳ · **📄 Page** | `page`, `size`, `sort` | `200` `Page<JobApplicationResponse>` |
| GET | `/api/admin/applications/candidate/{candidateId}` | Đơn theo ứng viên · **📄 Page** | `page`, `size`, `sort` | `200` `Page<JobApplicationResponse>` |
| PATCH | `/api/admin/applications/{id}/status` | Chuyển trạng thái | `ApplicationStatusRequest` | `200` `JobApplicationResponse` |
| DELETE | `/api/admin/applications/{id}` | Xoá đơn | — | `200` `{"message":"delete success","data":null}`, `404` |

Quy ước phân trang: mặc định `sort=appliedAt,desc` — xem mục **1.8**.

> Admin cũng **không** đặt được `WITHDRAWN` và **vẫn** phải tuân thủ state machine — không có đường vòng.

---

## 17. Admin User API — `/api/admin/users`

Xem danh sách và bật/tắt tài khoản người dùng. **Quyền: `ROLE_ADMIN`** cho mọi endpoint.

Cờ trạng thái là `User.active` kiểu **`Boolean`** (cột `users.is_active`): kích hoạt → `true`, vô hiệu hoá → `false`.

### 17.1. `GET /api/admin/users` — Danh sách tất cả người dùng

**Quyền:** `ROLE_ADMIN` · **Success:** `200` `Page<UserResponse>` · **📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=id,asc`).

Trả về **mọi** user thuộc mọi role (`ADMIN`, `RECRUITER`, `CANDIDATE`), cả đang hoạt động lẫn đã bị vô hiệu hoá.

**Ví dụ response:**

```json
{
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "email": "admin@example.com",
        "fullname": "Admin",
        "phone": "0900000000",
        "avatarUrl": "default-avatar.jpg",
        "active": true,
        "role": "ADMIN"
      },
      {
        "id": 6,
        "email": "a.nguyen@example.com",
        "fullname": "Nguyen Van A",
        "phone": "0900000001",
        "avatarUrl": "default-avatar.jpg",
        "active": false,
        "role": "CANDIDATE"
      }
    ],
    "totalElements": 2,
    "totalPages": 1,
    "number": 0,
    "size": 10,
    "first": true,
    "last": true,
    "empty": false
  }
}
```

**Lỗi:** `401` *(body rỗng — thiếu token)* · `403` *(body rỗng — không phải ADMIN)*

> Response **không** chứa thông tin hồ sơ Candidate/Recruiter — muốn lấy cần gọi `/api/candidates` hoặc `/api/recruiters`.

**Ghi chú hiệu năng (cho người bảo trì):** `UserEntity.candidate` và `UserEntity.recruiter` là `@OneToOne(mappedBy = ...)` nên mặc định **EAGER** và phía nghịch của `@OneToOne` không lazy-proxy được — nếu dùng `findAll()` thuần sẽ tốn **2N+1 query**. Repository dùng `@EntityGraph(attributePaths = {"candidate", "recruiter"})` trên `Page<UserEntity> findAll(Pageable)` để Hibernate tách 1 truy vấn count + 1 truy vấn data với fetch join, vừa giữ đúng `Page<T>` vừa gỡ được 2N+1.

### 17.1a. `GET /api/admin/users/{id}` — Chi tiết user theo id

**Quyền:** `ROLE_ADMIN` · **Success:** `200` `UserResponse` · **Lỗi:** `404` `User not found with id: {id}`

### 17.1b. `GET /api/admin/users/search?keyword=&role=` — Tìm user theo fullname/email + role

**Quyền:** `ROLE_ADMIN` · **Success:** `200` `Page<UserResponse>` · **📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=id,asc`).

| Query param | Kiểu | Bắt buộc | Ghi chú |
|---|---|:---:|---|
| `keyword` | string | ❌ | Tìm gần đúng theo `fullname` **hoặc** `email` (LIKE, prefix). Bỏ trống → khớp mọi user thoả `role`. |
| `role` | `Role` | ❌ | Lọc theo `ADMIN` \| `RECRUITER` \| `CANDIDATE`. **Bỏ trống hoặc gửi sai enum → 400** — endpoint hiện không hỗ trợ tìm "mọi role". |
| `page`, `size`, `sort` | | ❌ | Mặc định `page=0`, `size=10`, `sort=id,asc` |

**Ví dụ:** `GET /api/admin/users/search?keyword=nguy&role=CANDIDATE&page=0&size=20`

### 17.2. Vô hiệu hoá tài khoản có tác dụng gì?

Đây **không chỉ là đổi cờ hiển thị** — `AuthService` chặn thật:

| Hành động của user đã bị `active = false` | Kết quả |
|---|---|
| `POST /api/auth/login` | **409** `User is inactive` |
| `POST /api/auth/refresh-token` | **409** `User is inactive` |
| Gọi API bằng access token **đã cấp trước đó** | ⚠️ **Vẫn chạy được cho tới khi token hết hạn (tối đa 5 phút)** |

> ⚠️ Hệ thống **không** kiểm tra `active` trên từng request (chỉ kiểm tra lúc login/refresh). Vô hiệu hoá **không** đá user ra ngay lập tức — họ vẫn dùng được access token cũ đến khi hết hạn, sau đó không refresh được nữa. Cần chặn tức thì thì phải thêm kiểm tra `active` ở tầng filter.

### 17.3. `PATCH /api/admin/users/{id}/active` — Kích hoạt tài khoản

**Quyền:** `ROLE_ADMIN` · **Success:** `200` · **Không có request body.**

Đặt `active = true` và cập nhật `updatedAt`. Gọi trên tài khoản đang active → vẫn `200` (idempotent).

**Response:**

```json
{
  "message": "success",
  "data": {
    "id": 6,
    "email": "a.nguyen@example.com",
    "fullname": "Nguyen Van A",
    "phone": "0900000001",
    "avatarUrl": "default-avatar.jpg",
    "active": true,
    "role": "CANDIDATE"
  }
}
```

**Lỗi:** `401` *(body rỗng — thiếu token)* · `403` *(body rỗng — không phải ADMIN)* · `404` `User not found with id: {id}`

### 17.4. `PATCH /api/admin/users/{id}/deactivate` — Vô hiệu hoá tài khoản

**Quyền:** `ROLE_ADMIN` · **Success:** `200` (`active = false`) · **Không có request body.**

Đặt `active = false` và cập nhật `updatedAt`. Idempotent như trên.

**Lỗi:**

| Status | Message | Khi nào |
|---|---|---|
| `401` | *(body rỗng)* | Thiếu token |
| `403` | *(body rỗng)* | Không phải `ROLE_ADMIN` |
| `404` | `User not found with id: {id}` | `id` không tồn tại |
| `409` | `Cannot deactivate your own account` | Admin tự vô hiệu hoá chính mình |

> 🔒 **Admin không tự vô hiệu hoá mình được.** Vì user inactive không đăng nhập lại được, admin tự tắt tài khoản mình sẽ **tự khoá vĩnh viễn** và chỉ sửa được bằng cách can thiệp trực tiếp vào DB. Muốn tắt tài khoản một admin thì cần **một admin khác** thực hiện.

---

## 18. Notification API — `/api/notifications`

**Quyền:** Cần đăng nhập (mọi role). Mỗi user chỉ thấy thông báo gửi cho chính mình.

### 18.1. `GET /api/notifications` — Danh sách thông báo của tôi

**📄 Đã phân trang** (`page`, `size`, `sort` — xem mục 1.8, mặc định `sort=createdAt,desc`).

**Response `200`:** `Page<NotificationResponse>` — mảng ở `data.content`.

```json
{
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "type": "APPLICATION_RECEIVED",
        "title": "Đơn ứng tuyển mới",
        "content": "Nguyen Van A đã ứng tuyển vào job: Java Backend Developer",
        "referenceId": 42,
        "read": false,
        "createdAt": 1750598400.000000000
      }
    ],
    "totalElements": 5,
    "totalPages": 1,
    "number": 0,
    "size": 10,
    "first": true,
    "last": true,
    "empty": false
  }
}
```

### 18.2. `GET /api/notifications/unread-count` — Số thông báo chưa đọc

**Response `200`:**

```json
{
  "message": "success",
  "data": { "count": 3 }
}
```

### 18.3. `PATCH /api/notifications/{id}/read` — Đánh dấu đã đọc

**Response `200`:** `NotificationResponse` với `read = true`.

**Lỗi:** `404` `Notification not found` — id không tồn tại hoặc không phải thông báo của mình.

### 18.4. `PATCH /api/notifications/read-all` — Đánh dấu tất cả đã đọc

**Response `204 No Content`** — không có body.

### 18.5. Loại thông báo và `referenceId`

| `type` | Ai nhận | `referenceId` trỏ tới | Mô tả |
|---|---|---|---|
| `JOB_CREATED` | Admin | Job ID | Recruiter tạo job mới |
| `APPLICATION_RECEIVED` | Recruiter (chủ job) + Admin | Application ID | Ứng viên ứng tuyển |
| `APPLICATION_STATUS_CHANGED` | Candidate | Application ID | Recruiter/admin đổi trạng thái đơn |
| `APPLICATION_WITHDRAWN` | Recruiter (chủ job) + Admin | Application ID | Ứng viên rút đơn |
| `INTERVIEW_SCHEDULED` | Candidate | Interview ID | Recruiter/admin tạo lịch phỏng vấn |
| `INTERVIEW_UPDATED` | Candidate | Interview ID | Recruiter/admin cập nhật lịch phỏng vấn |

> FE dùng `type` + `referenceId` để điều hướng khi user click vào thông báo.

---

## 19. WebSocket — Thông báo realtime

### 19.1. Kết nối

| Thuộc tính | Giá trị |
|---|---|
| Endpoint | `/ws` (STOMP over WebSocket + SockJS fallback) |
| CORS | `http://localhost:3000`, `http://127.0.0.1:3000` |
| Xác thực | STOMP CONNECT header: `Authorization: Bearer <accessToken>` |

### 19.2. Subscribe

| Destination | Mô tả |
|---|---|
| `/user/queue/notifications` | Nhận `NotificationResponse` realtime cho user đang đăng nhập |

### 19.3. Ví dụ kết nối FE (với `@stomp/stompjs`)

```javascript
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const client = new Client({
  webSocketFactory: () => new SockJS('http://localhost:8080/ws'),
  connectHeaders: {
    Authorization: `Bearer ${accessToken}`
  },
  onConnect: () => {
    client.subscribe('/user/queue/notifications', (message) => {
      const notification = JSON.parse(message.body);
      // notification: NotificationResponse
      // { id, type, title, content, referenceId, read, createdAt }
    });
  },
  onStompError: (frame) => {
    console.error('STOMP error:', frame.headers.message);
  }
});

client.activate();

// Ngắt kết nối khi unmount
// client.deactivate();
```

> ⚠️ Token hết hạn → kết nối STOMP bị từ chối. FE nên refresh token trước khi reconnect.
> ⚠️ Thông báo vẫn được **lưu vào DB** dù user không online — khi mở app, gọi `GET /api/notifications` để lấy thông báo đã bỏ lỡ.

---

## 20. Interview API — Lịch phỏng vấn

Quản lý lịch phỏng vấn cho ứng viên. Mỗi lịch phỏng vấn gắn với một đơn ứng tuyển (`applicationId`).

API tách theo vai trò: ứng viên dùng `/api/interviews` (chỉ xem), recruiter dùng `/api/recruiter/interviews`, admin dùng `/api/admin/interviews`.

### 20.1. Quy ước quyền sở hữu

| Vai trò | Phạm vi |
|---|---|
| Ứng viên | Chỉ xem lịch phỏng vấn của đơn do chính mình nộp. **Không** thấy `notes` |
| Recruiter | Chỉ CRUD lịch phỏng vấn thuộc đơn ứng tuyển vào job **do chính mình tạo** |
| Admin | Toàn quyền CRUD trên mọi lịch phỏng vấn |

Truy cập lịch không thuộc phạm vi → **`404` `Interview not found`**.

### 20.2. `InterviewRequest`

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `applicationId` | number | ✅ | `Application is required` |
| `title` | string | ✅ | Không rỗng, ≤ 200 ký tự |
| `scheduledAt` | number | ✅ | `Scheduled time is required` (epoch seconds) |
| `endAt` | number | ❌ | Phải **sau** `scheduledAt` nếu có |
| `location` | string | ❌ | ≤ 255 ký tự |
| `type` | `InterviewType` | ❌ | `ONLINE` \| `OFFLINE` |
| `meetingLink` | string | ❌ | ≤ 500 ký tự |
| `notes` | string | ❌ | Ghi chú nội bộ (ứng viên không thấy) |

> **Không gửi `result`** — server tự đặt `PENDING` khi tạo. Dùng `PATCH .../interviews/{id}/result` để cập nhật kết quả.
> `endAt` trước `scheduledAt` → **400** `End time must be after scheduled time`.

**Ví dụ request:**

```json
{
  "applicationId": 1,
  "title": "Phỏng vấn vòng 1 — Technical",
  "scheduledAt": 1753190400,
  "endAt": 1753194000,
  "location": "Phòng họp A3",
  "type": "OFFLINE",
  "notes": "Chuẩn bị bài test coding"
}
```

### 20.2b. `InterviewResultRequest`

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `result` | `InterviewResult` | ✅ | `Result is required` |

**Ví dụ:** `PATCH /api/recruiter/interviews/5/result`

```json
{ "result": "PASSED" }
```

> Chỉ recruiter (chủ job) và admin được cập nhật kết quả. Ứng viên nhận **thông báo realtime** (`INTERVIEW_UPDATED`) khi kết quả thay đổi.
> 🔗 **Liên kết với luồng trạng thái đơn ứng tuyển:** đơn chỉ chuyển sang `OFFER` / `HIRED` khi có **ít nhất một** lịch phỏng vấn `result = PASSED` (mục 16.1). Vì vậy phải cập nhật `result` thành `PASSED` **trước** khi đổi trạng thái đơn sang `OFFER`.

### 20.3. Candidate — `/api/interviews`

**Quyền:** `ROLE_CANDIDATE`. Chỉ xem, không tạo/sửa/xoá. Response **không** chứa `notes`.

| Method | Path | Mô tả | Response |
|---|---|---|---|
| GET | `/api/interviews` | Lịch phỏng vấn của tôi · 📄 Page | `200` `Page<InterviewResponse>` |
| GET | `/api/interviews/{id}` | Chi tiết lịch phỏng vấn | `200` `InterviewResponse`, `404` |

Sắp xếp mặc định: `sort=scheduledAt,desc`.

### 20.4. Recruiter — `/api/recruiter/interviews`

**Quyền:** `ROLE_RECRUITER` hoặc `ROLE_ADMIN`. Chỉ thấy/thao tác lịch phỏng vấn thuộc job do chính mình tạo.

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| POST | `/api/recruiter/interviews` | Tạo lịch phỏng vấn | `InterviewRequest` | `201` `InterviewResponse` |
| GET | `/api/recruiter/interviews` | Tất cả lịch phỏng vấn (job của mình) · 📄 Page | `page`, `size`, `sort` | `200` `Page<InterviewResponse>` |
| GET | `/api/recruiter/interviews/{id}` | Chi tiết | — | `200` `InterviewResponse`, `404` |
| GET | `/api/recruiter/interviews/application/{applicationId}` | Lịch theo đơn ứng tuyển (job của mình) · 📄 Page | `page`, `size`, `sort` | `200` `Page<InterviewResponse>` |
| PATCH | `/api/recruiter/interviews/{id}` | Cập nhật lịch phỏng vấn | `InterviewRequest` | `200` `InterviewResponse` |
| PATCH | `/api/recruiter/interviews/{id}/result` | Cập nhật kết quả phỏng vấn | `InterviewResultRequest` | `200` `InterviewResponse` |
| DELETE | `/api/recruiter/interviews/{id}` | Xoá | — | `200` `{"message":"delete success","data":null}`, `404` |

Sắp xếp mặc định: `sort=scheduledAt,desc`.

**Lỗi tạo/cập nhật:**

| Status | Message | Khi nào |
|---|---|---|
| `400` | Validation errors | Thiếu field bắt buộc, sai format |
| `400` | `End time must be after scheduled time` | `endAt` < `scheduledAt` |
| `400` | `Cannot schedule interview for application with status X` | Application không ở trạng thái `SCREENING` hoặc `INTERVIEW` |
| `404` | `Application not found` | `applicationId` không tồn tại hoặc không thuộc job của mình |

> Khi tạo/cập nhật, ứng viên nhận **thông báo realtime** (`INTERVIEW_SCHEDULED` / `INTERVIEW_UPDATED`).

### 20.5. Admin — `/api/admin/interviews`

**Quyền:** `ROLE_ADMIN`. Không giới hạn phạm vi.

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| POST | `/api/admin/interviews` | Tạo lịch phỏng vấn | `InterviewRequest` | `201` `InterviewResponse` |
| GET | `/api/admin/interviews` | Tất cả lịch phỏng vấn · 📄 Page | `page`, `size`, `sort` | `200` `Page<InterviewResponse>` |
| GET | `/api/admin/interviews/{id}` | Chi tiết | — | `200` `InterviewResponse`, `404` |
| GET | `/api/admin/interviews/application/{applicationId}` | Lịch theo đơn ứng tuyển · 📄 Page | `page`, `size`, `sort` | `200` `Page<InterviewResponse>` |
| PATCH | `/api/admin/interviews/{id}` | Cập nhật lịch phỏng vấn | `InterviewRequest` | `200` `InterviewResponse` |
| PATCH | `/api/admin/interviews/{id}/result` | Cập nhật kết quả phỏng vấn | `InterviewResultRequest` | `200` `InterviewResponse` |
| DELETE | `/api/admin/interviews/{id}` | Xoá | — | `200` `{"message":"delete success","data":null}`, `404` |

Sắp xếp mặc định: `sort=scheduledAt,desc`.

---

## 21. Interview Feedback API — Đánh giá phỏng vấn

### 21.1. Tổng quan

Sau khi buổi phỏng vấn diễn ra, recruiter (chủ job) ghi lại đánh giá ứng viên: điểm số, điểm mạnh/yếu, nhận xét và đề xuất tuyển dụng.

Đây là **dữ liệu nội bộ** — ứng viên **không có endpoint nào** để xem đánh giá về mình.

**Phân quyền:**

| Vai trò | Phạm vi |
|---|---|
| Recruiter (`/api/recruiter/interview-feedbacks`) | Chỉ đánh giá thuộc buổi phỏng vấn của **job do mình tạo** |
| Admin (`/api/admin/interview-feedbacks`) | Toàn bộ, chỉ đọc + xoá |

Truy cập đánh giá ngoài phạm vi → **`404` `Interview feedback not found`**.

**Quy tắc nghiệp vụ:**

| Quy tắc | Mô tả |
|---|---|
| Mỗi người 1 đánh giá / buổi phỏng vấn | Unique `(interview_id, reviewer_id)` — POST lần 2 → `409` |
| Chỉ tác giả mới sửa/xoá được | Recruiter khác cùng job vẫn xem được nhưng không sửa được |
| Không đánh giá phỏng vấn đã huỷ | `result = CANCELLED` → `409`. Áp dụng cho cả POST lẫn PATCH |
| Không đánh giá trước giờ phỏng vấn | `scheduledAt` còn ở tương lai → `409`. Áp dụng cho cả POST lẫn PATCH |
| Không đổi được `interviewId` | PATCH gửi `interviewId` khác record hiện tại → `409` |

### 21.2. `InterviewFeedbackRequest`

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `interviewId` | number | ✅ | `Interview is required` |
| `overallRating` | number | ✅ | 1–5 · `Overall rating must be between 1 and 5` |
| `technicalRating` | number | ❌ | 1–5 · `Technical rating must be between 1 and 5` |
| `communicationRating` | number | ❌ | 1–5 · `Communication rating must be between 1 and 5` |
| `strengths` | string | ❌ | ≤ 2000 ký tự |
| `weaknesses` | string | ❌ | ≤ 2000 ký tự |
| `comments` | string | ❌ | ≤ 2000 ký tự |
| `recommendation` | `FeedbackRecommendation` | ✅ | `Recommendation is required` |

**Ví dụ:** `POST /api/recruiter/interview-feedbacks`

```json
{
  "interviewId": 5,
  "overallRating": 4,
  "technicalRating": 5,
  "communicationRating": 3,
  "strengths": "Nền tảng thuật toán tốt, giải quyết bài toán nhanh.",
  "weaknesses": "Diễn đạt còn lúng túng khi trình bày kiến trúc.",
  "comments": "Phù hợp vị trí Backend Middle.",
  "recommendation": "HIRE"
}
```

> `reviewerId` **không gửi lên** — server lấy từ claim `userId` trong JWT.
> `PATCH` dùng cùng schema và cũng yêu cầu đủ các field bắt buộc (ghi đè toàn bộ).

### 21.3. Recruiter — `/api/recruiter/interview-feedbacks`

**Quyền:** `ROLE_RECRUITER`, `ROLE_ADMIN`. Phạm vi giới hạn theo job do mình tạo.

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| POST | `/api/recruiter/interview-feedbacks` | Tạo đánh giá | `InterviewFeedbackRequest` | `201` `InterviewFeedbackResponse` |
| GET | `/api/recruiter/interview-feedbacks` | Đánh giá thuộc job của mình · 📄 Page | `page`, `size`, `sort` | `200` `Page<InterviewFeedbackResponse>` |
| GET | `/api/recruiter/interview-feedbacks/{id}` | Chi tiết | — | `200` `InterviewFeedbackResponse`, `404` |
| GET | `/api/recruiter/interview-feedbacks/interview/{interviewId}` | Đánh giá theo buổi phỏng vấn · 📄 Page | `page`, `size`, `sort` | `200` `Page<InterviewFeedbackResponse>` |
| PATCH | `/api/recruiter/interview-feedbacks/{id}` | Cập nhật (chỉ tác giả) | `InterviewFeedbackRequest` | `200` `InterviewFeedbackResponse` |
| DELETE | `/api/recruiter/interview-feedbacks/{id}` | Xoá (chỉ tác giả) | — | `200` `{"message":"delete success","data":null}`, `404` |

**Lỗi thường gặp:**

| Mã | Message | Nguyên nhân |
|---|---|---|
| `404` | `Interview not found` | Buổi phỏng vấn không tồn tại hoặc không thuộc job của mình |
| `404` | `Interview feedback not found` | Đánh giá không tồn tại hoặc ngoài phạm vi |
| `409` | `Feedback for this interview has already been submitted` | Đã đánh giá buổi phỏng vấn này rồi |
| `409` | `Cannot give feedback for a cancelled interview` | `result = CANCELLED` |
| `409` | `Cannot give feedback before the interview takes place` | `scheduledAt` còn ở tương lai |
| `409` | `Only the reviewer can modify this feedback` | Sửa/xoá đánh giá của người khác |
| `409` | `Interview cannot be changed on an existing feedback` | PATCH gửi `interviewId` khác record hiện tại |
| `409` | `Duplicate or invalid data submission` | Hai request tạo đánh giá chạy đua cùng lúc (vi phạm unique constraint) |

Sắp xếp mặc định: `sort=createdAt,desc`.

> Các lỗi nghiệp vụ ở module này trả **`409 Conflict`** (`BusinessRuleException`), thống nhất với Application/Auth/User API — khác với Interview API (mục 20) vốn dùng `IllegalArgumentException` → `400`.

### 21.4. Admin — `/api/admin/interview-feedbacks`

**Quyền:** `ROLE_ADMIN`. Không giới hạn phạm vi, chỉ đọc và xoá (admin không tự viết đánh giá).

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| GET | `/api/admin/interview-feedbacks` | Tất cả đánh giá · 📄 Page | `page`, `size`, `sort` | `200` `Page<InterviewFeedbackResponse>` |
| GET | `/api/admin/interview-feedbacks/{id}` | Chi tiết | — | `200` `InterviewFeedbackResponse`, `404` |
| GET | `/api/admin/interview-feedbacks/interview/{interviewId}` | Đánh giá theo buổi phỏng vấn · 📄 Page | `page`, `size`, `sort` | `200` `Page<InterviewFeedbackResponse>` |
| DELETE | `/api/admin/interview-feedbacks/{id}` | Xoá | — | `200` `{"message":"delete success","data":null}`, `404` |

Sắp xếp mặc định: `sort=createdAt,desc`.

---

## 22. Category API — Ngành nghề của job

### 22.1. Tổng quan

`categories` là bảng riêng trong database. Mỗi job thuộc **tối đa 1 category** (`jobs.category_id` → `categories.id`, quan hệ ManyToOne).

Category do **admin tạo trước**; recruiter/admin khi tạo job chỉ **chọn từ danh sách có sẵn** bằng `categoryId` — đúng cơ chế đang dùng cho `companyId`. Gửi `categoryId` không tồn tại → **`404` `Category not found with id: X`**.

| Vai trò | Phạm vi |
|---|---|
| Ứng viên (`/api/categories`) | Chỉ đọc, **chỉ thấy category `isActive = true`** |
| Recruiter | Dùng chung `/api/categories` (không có endpoint riêng, giống cách recruiter dùng `/api/companies`) → cũng **chỉ thấy và chỉ chọn được category `isActive = true`** khi tạo/sửa job |
| Admin (`/api/admin/categories`) | CRUD đầy đủ, thấy cả category đã ngừng dùng, và **gắn được category đã tắt vào job** |

> Recruiter vẫn **đọc** được job cũ của mình đang gắn category đã tắt — `JobResponse.category` trả đầy đủ, và `GET /api/recruiter/jobs/category/{categoryId}` vẫn lọc được theo category đã tắt. Giới hạn `isActive` chỉ áp cho việc **chọn category khi tạo/sửa job**, không làm mất dữ liệu đã có.

**Quy tắc nghiệp vụ:**

| Quy tắc | Mô tả |
|---|---|
| Tên category là unique | Không phân biệt hoa thường. Trùng → `409` `Category name already exists` |
| Không xoá cứng | Chỉ bật/tắt qua `isActive` — tránh làm mồ côi job đang trỏ tới |
| Recruiter chỉ chọn được category đang mở | `isActive = false` → `409` `Category is no longer available`. Admin không bị chặn |
| Job cũ không có category | `jobs.category_id` nullable, job tạo trước khi có bảng này trả `category: null` |

### 22.2. `CategoryRequest`

| Field | Kiểu | Bắt buộc | Validation |
|---|---|:---:|---|
| `name` | string | ✅ | `Category name is required`, ≤ 100 ký tự |
| `description` | string | ❌ | ≤ 255 ký tự |

```json
{
  "name": "Công nghệ thông tin",
  "description": "Lập trình, hạ tầng, dữ liệu"
}
```

> Không gửi `isActive` — server tự đặt `true` khi tạo. Dùng `PATCH .../{id}/active` hoặc `.../{id}/deactivate` để đổi.

### 22.3. Public / Ứng viên — `/api/categories`

**Quyền:** Public (nằm trong whitelist của `SecurityConfig`), chỉ trả category `isActive = true`.

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| GET | `/api/categories` | Danh sách ngành nghề đang dùng · 📄 Page | `page`, `size`, `sort` | `200` `Page<CategoryResponse>` |
| GET | `/api/categories/search?name=` | Tìm theo tên (khớp chuỗi con, bỏ qua hoa thường) · 📄 Page | `name`, `page`, `size`, `sort` | `200` `Page<CategoryResponse>` |
| GET | `/api/categories/{id}` | Chi tiết | — | `200` `CategoryResponse`, `404` |

```json
{
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "Công nghệ thông tin",
        "description": "Lập trình, hạ tầng, dữ liệu",
        "createdAt": 1750598400.000000000,
        "updatedAt": null,
        "isActive": true
      }
    ],
    "totalElements": 1
  }
}
```

**Lỗi:** `404` `Category not found` — id không tồn tại **hoặc** category có `isActive = false` (trả 404 để không lộ sự tồn tại của category đã ngừng dùng, giống cách xử lý của Company và Job).

Sắp xếp mặc định: `sort=id,asc`.

### 22.4. Admin — `/api/admin/categories`

**Quyền:** `ROLE_ADMIN`.

| Method | Path | Mô tả | Request | Response |
|---|---|---|---|---|
| POST | `/api/admin/categories` | Tạo ngành nghề | `CategoryRequest` | `201` `CategoryResponse` |
| GET | `/api/admin/categories` | Tất cả (kể cả đã ngừng dùng) · 📄 Page | `page`, `size`, `sort` | `200` `Page<CategoryResponse>` |
| GET | `/api/admin/categories/active` | Chỉ category đang dùng · 📄 Page | `page`, `size`, `sort` | `200` `Page<CategoryResponse>` |
| GET | `/api/admin/categories/{id}` | Chi tiết (kể cả đã ngừng dùng) | — | `200` `CategoryResponse`, `404` |
| PATCH | `/api/admin/categories/{id}` | Cập nhật tên/mô tả | `CategoryRequest` | `200` `CategoryResponse` |
| PATCH | `/api/admin/categories/{id}/deactivate` | Ngừng dùng | — | `200` `CategoryResponse` |
| PATCH | `/api/admin/categories/{id}/active` | Dùng lại | — | `200` `CategoryResponse` |

**Lỗi thường gặp:**

| Mã | Message | Nguyên nhân |
|---|---|---|
| `404` | `Category not found` | id không tồn tại |
| `409` | `Category name already exists` | Trùng tên với category khác (không phân biệt hoa thường) |

Sắp xếp mặc định: `sort=id,asc`.

> Ngừng dùng một category **không** ảnh hưởng job đang trỏ tới nó — job vẫn trả về `category` đầy đủ trong `JobResponse`. Category đó chỉ biến mất khỏi `/api/categories` và recruiter không chọn được nữa (`409` `Category is no longer available`); admin vẫn gắn được.

---

## 23. Audit Log API — Nhật ký hệ thống

### 23.1. Tổng quan

Hệ thống tự ghi log mỗi khi có thao tác quản trị quan trọng. Log là **bảng riêng** `audit_logs`, **chỉ ghi** (không sửa/xoá qua API) và **chỉ ADMIN đọc được**.

**Cách ghi:** tầng service gọi `AuditLogUseCase.log(...)` **sau khi** thao tác thành công — nếu nghiệp vụ rollback thì log cũng rollback (nằm chung transaction), nên log luôn phản ánh đúng việc đã thực sự xảy ra. Chỉ ghi hành động **thành công**; các lần gọi thất bại (validation, vi phạm quyền) không tạo log.

**Actor** (ai thực hiện) lấy từ JWT của request hiện tại (`userId` + `role`). Thao tác qua luồng công khai không có token (ví dụ tự đăng ký ứng viên) → `actorId`/`actorRole` = `null`. `actorName` được join tới bảng `users` **lúc đọc** nên luôn là tên hiện tại.

**Các hành động được ghi:**

| Nhóm | Hành động | `action` | Nguồn |
|---|---|---|---|
| Người dùng | Tạo tài khoản (mọi vai trò, kể cả khi đăng ký) | `USER_CREATED` | `UserService.create` |
| | Cập nhật thông tin user | `USER_UPDATED` | `UserService.update` |
| | Mở khóa / khóa tài khoản | `USER_ACTIVATED` / `USER_DEACTIVATED` | `PATCH /api/admin/users/{id}/active` \| `/deactivate` |
| Ứng viên | Tạo / cập nhật hồ sơ ứng viên | `CANDIDATE_CREATED` / `CANDIDATE_UPDATED` | `CandidateService` |
| Đơn ứng tuyển | Ứng viên nộp đơn | `APPLICATION_CREATED` | `POST /api/applications` |
| | Đổi trạng thái đơn (Applied→Screening→…) | `APPLICATION_STATUS_CHANGED` | recruiter/admin đổi status, ứng viên rút đơn |
| | Xóa vĩnh viễn đơn | `APPLICATION_DELETED` | `DELETE /api/admin/applications/{id}` |
| Tin tuyển dụng | Tạo / sửa job | `JOB_CREATED` / `JOB_UPDATED` | recruiter & admin |
| | Đổi trạng thái job (OPEN/PAUSED/CLOSED) | `JOB_STATUS_CHANGED` | `active` / `deactivate`, hoặc khi `PATCH .../jobs/{id}` đổi luôn `status` (khi đó ghi cả `JOB_UPDATED` lẫn `JOB_STATUS_CHANGED`) |
| | Xóa job | `JOB_DELETED` | `JobUseCase.delete` (chưa có endpoint — xem mục 24) |

> `oldValue`/`newValue` chỉ có với thao tác đổi trạng thái (job, application) và khóa/mở user. Đổi trạng thái mà giá trị không thay đổi (gửi lại đúng status hiện tại) → **không** tạo log.
> `USER_ROLE_CHANGED` có trong enum nhưng chưa dùng — chưa có endpoint đổi vai trò sau khi tạo user.

### 23.2. `GET /api/admin/audit-logs` — Tra cứu log

**Quyền:** `ROLE_ADMIN` · **📄 Đã phân trang** (mặc định `sort=createdAt,desc`).

| Query param | Kiểu | Bắt buộc | Ghi chú |
|---|---|:---:|---|
| `actorId` | number | ❌ | Lọc theo user thực hiện |
| `entityType` | `AuditEntityType` | ❌ | `USER` \| `CANDIDATE` \| `JOB` \| `APPLICATION` |
| `action` | `AuditAction` | ❌ | Một giá trị enum action |
| `from` | number | ❌ | Mốc thời gian bắt đầu — **epoch seconds** (`createdAt >= from`) |
| `to` | number | ❌ | Mốc thời gian kết thúc — **epoch seconds** (`createdAt <= to`) |
| `page`, `size`, `sort` | | ❌ | Xem mục 1.8 |

Tất cả filter đều **tùy chọn** và **kết hợp AND**. Không truyền gì → trả toàn bộ log mới nhất trước.

**Response `200`:** `Page<AuditLogResponse>`.

```json
{
  "message": "success",
  "data": {
    "content": [
      {
        "id": 1024,
        "action": "APPLICATION_STATUS_CHANGED",
        "entityType": "APPLICATION",
        "entityId": 57,
        "actorId": 3,
        "actorName": "Trần Thị Recruiter",
        "actorRole": "RECRUITER",
        "oldValue": "SCREENING",
        "newValue": "INTERVIEW",
        "description": "Đổi trạng thái đơn #57 từ SCREENING sang INTERVIEW",
        "createdAt": 1753238400.000000000
      }
    ],
    "totalElements": 1
  }
}
```

> `from`/`to` dùng **epoch seconds** cho khớp định dạng `createdAt` trong response. Ví dụ lọc log trong ngày: `?from=1753228800&to=1753315200`.

### 23.3. `GET /api/admin/audit-logs/{id}` — Chi tiết một dòng log

**Response `200`:** `AuditLogResponse` · **Lỗi:** `404` `Audit log not found`.

### 23.4. `GET /api/admin/audit-logs/entity/{entityType}/{entityId}` — Lịch sử một đối tượng

Xem toàn bộ thao tác đã xảy ra trên một đối tượng cụ thể (ví dụ tất cả thay đổi của job #5).

| Path param | Kiểu |
|---|---|
| `entityType` | `AuditEntityType` |
| `entityId` | number |

**📄 Đã phân trang** (mặc định `sort=createdAt,desc`). **Response `200`:** `Page<AuditLogResponse>` — rỗng nếu đối tượng chưa có log nào.

---

## 24. Chức năng có model nhưng CHƯA có API

Các thành phần sau đã tồn tại trong code nhưng **chưa được expose thành endpoint** — FE chưa thể tích hợp:

| Thành phần | Trạng thái |
|---|---|
| `JobUseCase.delete(Long id)` | Có ở service (đã ghi audit log `JOB_DELETED`), **chưa có** endpoint `DELETE /api/…/jobs/{id}` |
| `CompanyUseCase.findById(Long id)` | Vẫn dùng nội bộ (`RecruiterService`, admin) — bản public dùng `findActiveById` (mục 9.3) |
| `AuditAction.USER_ROLE_CHANGED` | Enum dành sẵn — **chưa có** endpoint đổi vai trò user sau khi tạo |
