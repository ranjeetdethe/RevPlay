# RevPlay - Production-Quality Music Streaming Platform

## 📋 Table of Contents
1. [Architecture Overview](#architecture-overview)
2. [Technology Stack](#technology-stack)
3. [Folder Structure](#folder-structure)
4. [Entity Relationship Diagram](#entity-relationship-diagram)
5. [API Documentation](#api-documentation)
6. [Security Implementation](#security-implementation)
7. [File Management](#file-management)
8. [Setup Instructions](#setup-instructions)

---

## 🏗 Architecture Overview

RevPlay follows a **Layered Monolithic Architecture** with clear separation of concerns:

```
┌─────────────────────────────────────────────────┐
│             Presentation Layer                   │
│  (Thymeleaf Templates + REST Controllers)       │
├─────────────────────────────────────────────────┤
│              Security Layer                      │
│  (JWT Filter, Authentication Manager)           │
├─────────────────────────────────────────────────┤
│              Service Layer                       │
│  (Business Logic, DTOs, Transactions)           │
├─────────────────────────────────────────────────┤
│            Repository Layer                      │
│  (Spring Data JPA, Query Methods)               │
├─────────────────────────────────────────────────┤
│              Entity Layer                        │
│  (JPA Entities, Relationships)                  │
├─────────────────────────────────────────────────┤
│              Database Layer                      │
│  (MySQL)                                        │
└─────────────────────────────────────────────────┘
```

### Design Principles Applied:
- **Single Responsibility**: Each class has one reason to change
- **Open/Closed**: Extensible through interfaces
- **Dependency Inversion**: Depend on abstractions (interfaces)
- **Separation of Concerns**: Clear layer boundaries
- **DRY (Don't Repeat Yourself)**: Reusable components

---

## 💻 Technology Stack

### Backend
- **Java 17** - LTS version for stability
- **Spring Boot 3.4.2** - Application framework
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - ORM and data access
- **Hibernate** - JPA implementation
- **MySQL** - Relational database
- **JWT (io.jsonwebtoken)** - Token-based authentication
- **Lombok** - Reduce boilerplate code
- **Bean Validation** - Input validation

### Frontend
- **Thymeleaf** - Server-side templating
- **Bootstrap 5** - UI framework
- **Vanilla JavaScript** - Client-side logic
- **HTML5 Audio API** - Music player
- **Font Awesome** - Icons

### Build & Development
- **Maven** - Dependency management
- **Spring Boot DevTools** - Hot reload

---

## 📂 Folder Structure

```
RevPlay/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/revplay/project/revplay/
│   │   │       ├── RevPlayApplication.java
│   │   │       ├── config/
│   │   │       │   ├── SecurityConfig.java
│   │   │       │   ├── JwtConfig.java
│   │   │       │   └── FileStorageConfig.java
│   │   │       ├── controller/
│   │   │       │   ├── AuthController.java
│   │   │       │   ├── HomeController.java
│   │   │       │   ├── ProfileController.java
│   │   │       │   ├── SongController.java
│   │   │       │   ├── AlbumController.java
│   │   │       │   ├── PlaylistController.java
│   │   │       │   ├── ArtistController.java
│   │   │       │   ├── SearchController.java
│   │   │       │   └── AnalyticsController.java
│   │   │       ├── dto/
│   │   │       │   ├── request/
│   │   │       │   │   ├── LoginRequest.java
│   │   │       │   │   ├── RegisterRequest.java
│   │   │       │   │   ├── SongUploadRequest.java
│   │   │       │   │   ├── AlbumCreateRequest.java
│   │   │       │   │   └── PlaylistCreateRequest.java
│   │   │       │   └── response/
│   │   │       │       ├── JwtResponse.java
│   │   │       │       ├── SongResponse.java
│   │   │       │       ├── AlbumResponse.java
│   │   │       │       ├── PlaylistResponse.java
│   │   │       │       └── AnalyticsResponse.java
│   │   │       ├── entity/
│   │   │       │   ├── User.java
│   │   │       │   ├── Role.java
│   │   │       │   ├── Song.java
│   │   │       │   ├── Album.java
│   │   │       │   ├── Playlist.java
│   │   │       │   ├── PlaylistSong.java
│   │   │       │   ├── ListeningHistory.java
│   │   │       │   ├── Favorite.java
│   │   │       │   └── FollowedPlaylist.java
│   │   │       ├── exception/
│   │   │       │   ├── GlobalExceptionHandler.java
│   │   │       │   ├── ResourceNotFoundException.java
│   │   │       │   ├── UnauthorizedException.java
│   │   │       │   └── FileStorageException.java
│   │   │       ├── repository/
│   │   │       │   ├── UserRepository.java
│   │   │       │   ├── SongRepository.java
│   │   │       │   ├── AlbumRepository.java
│   │   │       │   ├── PlaylistRepository.java
│   │   │       │   ├── ListeningHistoryRepository.java
│   │   │       │   ├── FavoriteRepository.java
│   │   │       │   └── FollowedPlaylistRepository.java
│   │   │       ├── security/
│   │   │       │   ├── JwtAuthenticationFilter.java
│   │   │       │   ├── JwtTokenProvider.java
│   │   │       │   └── CustomUserDetailsService.java
│   │   │       └── service/
│   │   │           ├── AuthService.java
│   │   │           ├── UserService.java
│   │   │           ├── SongService.java
│   │   │           ├── AlbumService.java
│   │   │           ├── PlaylistService.java
│   │   │           ├── HistoryService.java
│   │   │           ├── FavoriteService.java
│   │   │           ├── FileStorageService.java
│   │   │           └── AnalyticsService.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/
│   │       │   ├── css/
│   │       │   │   └── styles.css
│   │       │   ├── js/
│   │       │   │   ├── player.js
│   │       │   │   ├── main.js
│   │       │   │   └── analytics.js
│   │       │   └── images/
│   │       └── templates/
│   │           ├── index.html
│   │           ├── login.html
│   │           ├── register.html
│   │           ├── browse.html
│   │           ├── search.html
│   │           ├── song-details.html
│   │           ├── album-details.html
│   │           ├── artist-profile.html
│   │           ├── playlist.html
│   │           ├── profile.html
│   │           ├── artist-dashboard.html
│   │           └── fragments/
│   │               ├── header.html
│   │               ├── sidebar.html
│   │               ├── player.html
│   │               └── footer.html
│   └── test/
│       └── java/
│           └── org/revplay/project/revplay/
│               ├── RevPlayApplicationTests.java
│               ├── service/
│               └── controller/
├── uploads/
│   ├── audio/
│   └── images/
├── pom.xml
└── README.md
```

---

## 🗂 Entity Relationship Diagram

### Core Entities and Relationships

```
┌─────────────────┐         ┌─────────────────┐
│      User       │         │      Song       │
├─────────────────┤         ├─────────────────┤
│ id (PK)         │1      *│ id (PK)         │
│ username        │────────┤ title           │
│ email           │ uploads│ genre           │
│ password        │        │ duration        │
│ role (enum)     │        │ audioUrl        │
│ bio             │        │ coverArt        │
│ profilePicture  │        │ isPublic        │
│ createdAt       │        │ artistId (FK)   │
└─────────────────┘        │ albumId (FK)    │
        │                   │ playCount       │
        │                   │ uploadedAt      │
        │1                  └─────────────────┘
        │                           │
        │                           │*
        │                   ┌───────┴──────────┐
        │                   │      Album       │
        │                   ├──────────────────┤
        │1                *│ id (PK)          │
        └──────────────────┤ name             │
               creates     │ description      │
                          │ coverArt         │
                          │ artistId (FK)    │
                          │ releaseDate      │
                          └──────────────────┘

┌─────────────────┐         ┌─────────────────┐
│    Playlist     │         │  PlaylistSong   │
├─────────────────┤         ├─────────────────┤
│ id (PK)         │1      *│ id (PK)         │
│ name            │────────┤ playlistId (FK) │
│ description     │        │ songId (FK)     │
│ isPublic        │        │ orderIndex      │
│ ownerId (FK)    │        │ addedAt         │
│ createdAt       │        └─────────────────┘
└─────────────────┘                │
        │                           │*
        │                           │
        │                   ┌───────┴──────────┐
        │                   │      Song        │
        │                   │ (referenced)    │
        │                   └──────────────────┘

┌─────────────────────┐    ┌─────────────────────┐
│ ListeningHistory    │    │     Favorite        │
├─────────────────────┤    ├─────────────────────┤
│ id (PK)             │    │ id (PK)             │
│ userId (FK)         │    │ userId (FK)         │
│ songId (FK)         │    │ songId (FK)         │
│ playedAt            │    │ addedAt             │
└─────────────────────┘    └─────────────────────┘

┌──────────────────────┐
│  FollowedPlaylist    │
├──────────────────────┤
│ id (PK)              │
│ userId (FK)          │
│ playlistId (FK)      │
│ followedAt           │
└──────────────────────┘
```

### Key Relationships Explained:

1. **User → Song** (One-to-Many)
   - Artists upload multiple songs
   - Cascade: DELETE removes artist's songs

2. **User → Album** (One-to-Many)
   - Artists create multiple albums
   - Cascade: DELETE removes artist's albums

3. **Album → Song** (One-to-Many)
   - Albums contain multiple songs
   - Songs can exist without albums (singles)

4. **User → Playlist** (One-to-Many)
   - Users create multiple playlists
   - Cascade: DELETE removes user's playlists

5. **Playlist ↔ Song** (Many-to-Many through PlaylistSong)
   - Junction table maintains order
   - Allows same song in multiple playlists

6. **User ↔ Song** (Many-to-Many through Favorite)
   - Track user favorites
   - Quick access to liked songs

7. **User → ListeningHistory** (One-to-Many)
   - Track every song play
   - Used for analytics and recommendations

8. **User ↔ Playlist** (Many-to-Many through FollowedPlaylist)
   - Users follow public playlists
   - Separate from playlist ownership

---

## 🔐 Security Implementation

### JWT Authentication Flow

```
1. User Login
   ├── POST /api/auth/login
   ├── Validate credentials
   ├── Generate JWT token
   └── Return token + user info

2. Protected Request
   ├── Client sends: Authorization: Bearer <token>
   ├── JwtAuthenticationFilter intercepts
   ├── JwtTokenProvider validates token
   ├── SecurityContext populated
   └── Request proceeds

3. Role-Based Access
   ├── @PreAuthorize("hasRole('ARTIST')")
   ├── Method-level security
   └── URL pattern security
```

### Security Configuration
- BCrypt password hashing (strength 12)
- JWT expiry: 24 hours (configurable)
- CORS enabled for API access
- CSRF disabled for stateless API
- Role-based authorization (LISTENER, ARTIST, ADMIN)

---

## 📊 API Documentation

### Authentication Endpoints
```
POST /api/auth/register
POST /api/auth/login
POST /api/auth/refresh
```

### Song Endpoints
```
GET    /api/songs              - Browse all songs
GET    /api/songs/{id}         - Song details
POST   /api/songs              - Upload song (ARTIST)
PUT    /api/songs/{id}         - Update song (ARTIST)
DELETE /api/songs/{id}         - Delete song (ARTIST)
GET    /api/songs/search?q=... - Search songs
GET    /api/songs/genre/{genre}- Filter by genre
```

### Album Endpoints
```
GET    /api/albums
GET    /api/albums/{id}
POST   /api/albums             (ARTIST)
PUT    /api/albums/{id}        (ARTIST)
DELETE /api/albums/{id}        (ARTIST)
```

### Playlist Endpoints
```
GET    /api/playlists
GET    /api/playlists/{id}
POST   /api/playlists
PUT    /api/playlists/{id}
DELETE /api/playlists/{id}
POST   /api/playlists/{id}/songs
DELETE /api/playlists/{id}/songs/{songId}
```

### Analytics Endpoints (ARTIST)
```
GET /api/analytics/overview
GET /api/analytics/songs/{id}/stats
GET /api/analytics/trending
```

---

## 📁 File Management

### Storage Strategy
- **Audio files**: `uploads/audio/{userId}/{songId}.mp3`
- **Images**: `uploads/images/{userId}/{type}/{id}.jpg`
- **Validation**: File type, size, virus scan (future)
- **Access**: Authenticated streaming endpoint

### Example Upload Flow
```java
1. Validate file (type, size)
2. Generate unique filename
3. Store in filesystem
4. Save metadata to database
5. Return file URL
```

---

## 🚀 Setup Instructions

### Prerequisites
- Java 17 or higher
- MySQL 8.0+
- Maven 3.6+
- IDE (IntelliJ IDEA recommended)

### Database Setup
```sql
CREATE DATABASE revplay CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'revuser'@'localhost' IDENTIFIED BY 'rev123';
GRANT ALL PRIVILEGES ON revplay.* TO 'revuser'@'localhost';
FLUSH PRIVILEGES;
```

### Application Setup
```bash
# Clone repository
git clone <repository-url>

# Navigate to project
cd RevPlay

# Update application.properties with your DB credentials

# Create upload directories
mkdir -p uploads/audio uploads/images

# Build project
mvn clean install

# Run application
mvn spring-boot:run
```

### Access Application
- **URL**: http://localhost:8080
- **Default Admin**: Will be seeded on first run

---

## 🎯 Key Features Implemented

### For Listeners
✅ User registration & login  
✅ Browse songs & albums  
✅ Search functionality  
✅ Music player with controls  
✅ Create & manage playlists  
✅ Favorite songs  
✅ Listening history  
✅ Follow public playlists  

### For Artists
✅ Artist profile management  
✅ Upload songs & albums  
✅ Manage uploaded content  
✅ Analytics dashboard  
✅ View play counts  
✅ Track engagement  

---

## 📝 Development Notes

### Code Standards
- Use DTOs for data transfer (never expose entities)
- Always validate input (@Valid)
- Handle exceptions gracefully
- Write meaningful commit messages
- Document complex business logic

### Performance Optimizations
- Lazy loading for relationships
- Batch insert/update (Hibernate)
- Database indexing on frequently queried columns
- Pagination for large result sets

### Security Best Practices
- Never log sensitive data
- Sanitize user input
- Use parameterized queries
- Implement rate limiting (future)
- Regular dependency updates

---

## 🛠 Future Enhancements
- Recommendation engine
- Real-time notifications
- Social features (comments, shares)
- Cloud storage integration (AWS S3)
- CDN for media delivery
- Redis caching
- Elasticsearch for advanced search
- Mobile app (React Native)

---

**Built with ❤️ by RevPlay Team**
