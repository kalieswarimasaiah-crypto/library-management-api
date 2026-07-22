# 📚 Library Management System API

A production-quality REST API for managing
Physical and Digital Books, Members and
Borrowing built with Spring Boot and JPA.

---

## 🛠️ Tech Stack

| Technology | Version |
|---|---|
| Java | 21 |
| Spring Boot | 3.4.x |
| Spring Data JPA | - |
| H2 Database | In-Memory (Dev) |
| PostgreSQL | (Production) |
| Swagger/OpenAPI | 2.8.0 |
| Docker | Latest |

---

## ✨ Features

- ✅ Full CRUD for Books and Members
- ✅ Physical and Digital book support
- ✅ Borrow and Return management
- ✅ Available copies tracking
- ✅ Due date calculation by book type
- ✅ Overdue detection and tracking
- ✅ Member borrow limit enforcement
- ✅ Search and filter with pagination
- ✅ JPA Specification for dynamic queries
- ✅ Global exception handling
- ✅ Input validation
- ✅ Swagger UI documentation
- ✅ Docker support
- ✅ PostgreSQL production profile

---

## 📋 Business Rules

```
Physical Books:
→ Available copies tracked ✅
→ Due date: 14 days ✅
→ Copies decrease on borrow ✅
→ Copies increase on return ✅

Digital Books:
→ No copy limit ✅
→ Due date: 7 days ✅

Both Types:
→ Max 5 books per member ✅
→ Cannot borrow same book twice ✅
→ Member must be ACTIVE to borrow ✅
→ Overdue auto detection ✅
```

---

## 🚀 How to Run Locally (H2)

### Prerequisites
- Java 21
- Maven 3.9+

```bash
git clone https://github.com/kalieswarimasaiah-crypto/library-management.git
cd library-management
./mvnw spring-boot:run
```

App starts at: `http://localhost:8080`

---

## 🐳 Run with Docker (H2)

```bash
git clone https://github.com/kalieswarimasaiah-crypto/library-management.git
cd library-management
docker-compose up --build
```

---

## 🐘 Run with PostgreSQL

```bash
# Start with PostgreSQL profile
./mvnw spring-boot:run \
  -Dspring-boot.run.profiles=postgres
```

Or with Docker Compose (PostgreSQL):

```bash
docker-compose -f docker-compose-postgres.yml up --build
```

---

## 📄 API Documentation

Swagger UI:
```
http://localhost:8080/swagger-ui/index.html
```

![Swagger UI](docs/Swagger_screenshot.png)

---

## 📌 API Endpoints

### 📖 Books

| Method | Endpoint | Description |
|---|---|---|
| POST | `/books` | Add new book |
| GET | `/books` | Get all books |
| GET | `/books/{id}` | Get book by ID |
| PUT | `/books/{id}` | Update book |
| DELETE | `/books/{id}` | Delete book |

**Search & Filter:**
```
GET /books?keyword=atomic
GET /books?category=SELF_HELP
GET /books?type=PHYSICAL
GET /books?availableOnly=true
GET /books?keyword=habits&category=SELF_HELP&type=PHYSICAL
```

---

### 👤 Members

| Method | Endpoint | Description |
|---|---|---|
| POST | `/members` | Register member |
| GET | `/members` | Get all members |
| GET | `/members/{id}` | Get member by ID |
| PUT | `/members/{id}` | Update member |
| DELETE | `/members/{id}` | Delete member |
| PATCH | `/members/{id}/status` | Update status |

**Search & Filter:**
```
GET /members?keyword=kalieswari
GET /members?status=ACTIVE
```

---

### 📋 Borrows

| Method | Endpoint | Description |
|---|---|---|
| POST | `/borrows` | Borrow a book |
| PUT | `/borrows/{id}/return` | Return book |
| GET | `/borrows` | All records |
| GET | `/borrows/member/{id}` | By member |
| GET | `/borrows/book/{id}` | By book |
| GET | `/borrows/overdue` | Overdue list |
| POST | `/borrows/update-overdue` | Update overdue |

**Filter by status:**
```
GET /borrows/member/{id}?status=BORROWED
GET /borrows/member/{id}?status=RETURNED
GET /borrows/member/{id}?status=OVERDUE
```

---

## 🧪 Sample Requests

### Add Book
```json
POST /books
{
    "title": "Atomic Habits",
    "author": "James Clear",
    "isbn": "978-0735211292",
    "category": "SELF_HELP",
    "type": "PHYSICAL",
    "totalCopies": 5,
    "publisher": "Penguin",
    "publishedYear": 2018,
    "description": "Build good habits"
}
```

### Register Member
```json
POST /members
{
    "firstName": "Kalieswari",
    "lastName": "M",
    "email": "kalieswari@gmail.com",
    "phone": "9876543210"
}
```

### Borrow Book
```json
POST /borrows
{
    "bookId": 1,
    "memberId": 1
}
```

### Return Book
```
PUT /borrows/1/return
```

---

## 📁 Project Structure

```
src/main/java/com/springboot/library/
├── controller/
│   ├── BookController.java
│   ├── MemberController.java
│   └── BorrowController.java
├── service/
│   ├── BookService.java
│   ├── BookServiceImpl.java
│   ├── MemberService.java
│   ├── MemberServiceImpl.java
│   ├── BorrowService.java
│   └── BorrowServiceImpl.java
├── repository/
│   ├── BookRepository.java
│   ├── MemberRepository.java
│   └── BorrowRecordRepository.java
├── entity/
│   ├── Book.java
│   ├── Member.java
│   ├── BorrowRecord.java
│   ├── BookCategory.java
│   ├── BookType.java
│   ├── BorrowStatus.java
│   └── MemberStatus.java
├── dto/book
│   ├── BookRequestDTO.java
│   ├── BookResponseDTO.java
├── dto/member
│   ├── MemberRequestDTO.java
│   ├── MemberResponseDTO.java
├── dto/borrow
│   ├── BorrowRequestDTO.java
│   └── BorrowResponseDTO.java
├── mapper/
│   ├── BookMapper.java
│   ├── MemberMapper.java
│   └── BorrowMapper.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ErrorResponse.java
│   ├── BookNotFoundException.java
│   ├── MemberNotFoundException.java
│   ├── BookNotAvailableException.java
│   ├── BorrowLimitExceededException.java
│   ├── BorrowRecordNotFoundException.java
│   ├── DuplicateIsbnException.java
│   ├── DuplicateEmailException.java
│   ├── AlreadyBorrowedException.java
│   └── BookAlreadyReturnedException.java
└── config/
    └── OpenApiConfig.java
```

---

## 🗄️ H2 Console (Dev)

```
URL: http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:librarydb
Username: sa
Password: (empty)
```

---

## 🔖 Book Categories

```
HISTORICAL_FICTION,CONTEMPORARY_FICTION,
LITERARY_FICTION,TAMIL_LITERATURE,
FANTASY,MYSTERY,ROMANCE,SCIENCE_FICTION,
YOUNG_ADULT,TECHNOLOGY,SCIENCE,
HISTORY,BIOGRAPHY,BUSINESS,SELF_HELP,
EDUCATION,CHILDREN,PHILOSOPHY,MAGAZINE
```

## 📱 Book Types

```
PHYSICAL — tracked copies, 14 day due
DIGITAL  — unlimited, 7 day due
BOTH     — available as both formats
```

## 👤 Member Status

```
ACTIVE    — can borrow books
INACTIVE  — cannot borrow
SUSPENDED — cannot borrow
```

---

## 👩‍💻 Author

**Kalieswari M**
- Email: kalieswarimasaiah@gmail.com
- GitHub: https://github.com/kalieswarimasaiah-crypto
- LinkedIn: https://www.linkedin.com/in/kalieswari-masaiah-85724bab/