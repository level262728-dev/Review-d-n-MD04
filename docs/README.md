# Library Management API

RESTful API quản lý sách và ảnh bìa sách, xây dựng bằng **Spring Boot 3.3.x**, **Java 17** và **MySQL 8.0** theo kiến trúc phân lớp rõ ràng (`Controller` → `Service` / `ServiceImpl` → `Repository` → `Entity`, kèm `DTO` và `Mapper`).

## Công nghệ sử dụng
* Java 17
* Spring Boot 3.3.x (Spring Web, Spring Data JPA, Validation)
* MySQL 8.0
* Lombok
* Gradle

## Cấu trúc thư mục chính
```text
src/main/java/com/example/library/
├── controller/
│   └── BookController.java
├── dto/
│   ├── request/BookRequest.java
│   └── response/
│       ├── BookResponse.java
│       ├── ErrorResponse.java
│       └── FieldErrorResponse.java
├── entity/
│   └── Book.java
├── exception/
│   ├── DuplicateResourceException.java
│   ├── FileStorageException.java
│   ├── GlobalExceptionHandler.java
│   ├── InvalidFileException.java
│   └── ResourceNotFoundException.java
├── mapper/
│   └── BookMapper.java
├── repository/
│   └── BookRepository.java
└── service/
    ├── BookService.java
    ├── FileStorageService.java
    └── impl/
        └── BookServiceImpl.java