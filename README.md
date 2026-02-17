# RevPlay - Music Streaming Platform 🎵

## 📖 Overview

**RevPlay** is a production-quality, full-stack monolithic web application for music streaming, built with Spring Boot 3.x and modern frontend technologies. It enables users to discover, stream, and organize music while allowing artists to upload content and track engagement.

---

## 🔥 Key Features

### For Listeners
- ✅ **User Registration & Login** with JWT Authentication
- ✅ **Browse & Search** songs, artists, albums, and playlists
- ✅ **Music Player** with play/pause, next/previous, progress control
- ✅ **Favorites** - Mark songs as favorites
- ✅ **Playlists** - Create, edit, delete custom playlists
- ✅ **Listening History** - Track recently played songs
- ✅ **Follow Playlists** - Follow public playlists from other users

### For Artists (inherits all Listener features)
- ✅ **Artist Profile** management with bio and social links
- ✅ **Upload Songs** with metadata and cover art
- ✅ **Create Albums** and organize songs
- ✅ **Analytics Dashboard** - View play counts, favorites, trends
- ✅ **Manage Content** - Edit or delete uploaded songs/albums

---

## 💻 Technology Stack

### Backend
| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 17 | Programming language |
| Spring Boot | 3.4.2 | Application framework |
| Spring Security | 6.x | Authentication & Authorization |
| Spring Data JPA | 3.x | Data persistence |
| Hibernate | 6.x | ORM |
| JWT (JJWT) | 0.12.3 | Token-based auth |
| MySQL | 8.0+ | Database |
| Lombok | Latest | Reduce boilerplate |
| Bean Validation | 3.x | Input validation |

### Frontend
- **Thymeleaf** - Server-side templating
- **Bootstrap 5** - UI framework
- **JavaScript** - Client-side logic
- **HTML5 Audio API** - Music player

### Build Tools
- **Maven** 3.6+
- **Spring Boot DevTools** (for hot reload)

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────┐
│         Presentation Layer                   │
│  (REST Controllers + Thymeleaf Templates)   │
├─────────────────────────────────────────────┤
│         Security Layer                       │
│  (JWT Filter + Authentication Manager)      │
├─────────────────────────────────────────────┤
│         Service Layer                        │
│  (Business Logic + Transactions)            │
├─────────────────────────────────────────────┤
│         Repository Layer                     │
│  (Spring Data JPA Repositories)             │
├─────────────────────────────────────────────┤
│         Entity Layer                         │
│  (JPA Entities + Relationships)             │
└─────────────────────────────────────────────┘
```

---

## 📊 Database Schema (ERD)

### Core Entities
1. **User** - Stores listener and artist accounts
2. **Song** - Music tracks with metadata
3. **Album** - Collections of songs by artists
4. **Playlist** - User-created song collections
5. **PlaylistSong** - Junction table for playlists
6. **Favorite** - User favorites
7. **ListeningHistory** - Playback tracking
8. **FollowedPlaylist** - Playlist follows

### Key Relationships
- `User` → `Song` (One-to-Many): Artists upload songs
- `User` → `Album` (One-to-Many): Artists create albums
- `User` → `Playlist` (One-to-Many): Users create playlists
- `Playlist` ↔ `Song` (Many-to-Many via PlaylistSong)
- `User` ↔ `Song` (Many-to-Many via Favorite)

---

## 🚀 Installation & Setup

### Prerequisites
```bash
✓ Java 17 or higher
✓ MySQL 8.0+
✓ Maven 3.6+
✓ Git
```

### 1. Clone the Repository
```bash
git clone <repository-url>
cd RevPlay
```

### 2. Configure Database

**Create MySQL Database:**
```sql
CREATE DATABASE revplay CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'revuser'@'localhost' IDENTIFIED BY 'rev123';
GRANT ALL PRIVILEGES ON revplay.* TO 'revuser'@'localhost';
FLUSH PRIVILEGES;
```

**Update `application.properties`:**
If your MySQL is on a different port or you want different credentials, update:
```properties
spring.datasource.url=jdbc:mysql://localhost:3307/revplay?createDatabaseIfNotExist=true
spring.datasource.username=revuser
spring.datasource.password=rev123
```

### 3. Create Upload Directories
```bash
mkdir uploads
mkdir uploads\audio
mkdir uploads\images
```

### 4. Build the Project
```bash
mvn clean install
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

The application will start at: **http://localhost:8080**

---

## 🧪 API Documentation

### Authentication Endpoints

#### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "role": "LISTENER",
  "bio": "Music lover"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "johndoe",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "id": 1,
  "username": "johndoe",
  "email": "john@example.com",
  "role": "LISTENER"
}
```

### Using JWT Token
For protected endpoints, include the token in the Authorization header:
```http
Authorization: Bearer <your-jwt-token>
```

### Song Endpoints
```http
GET    /api/songs              - Browse songs (public)
GET    /api/songs/{id}         - Song details (public)
POST   /api/songs              - Upload song (ARTIST only, needs token)
PUT    /api/songs/{id}         - Update song (ARTIST only)
DELETE /api/songs/{id}         - Delete song (ARTIST only)
GET    /api/songs/search?q=... - Search songs
```

### Album Endpoints
```http
GET    /api/albums             - Browse albums
GET    /api/albums/{id}        - Album details
POST   /api/albums             - Create album (ARTIST only)
```

### Playlist Endpoints
```http
GET    /api/playlists          - User's playlists (needs token)
POST   /api/playlists          - Create playlist (needs token)
PUT    /api/playlists/{id}     - Update playlist
DELETE /api/playlists/{id}     - Delete playlist
```

---

## 🗂️ Project Structure

```
src/main/java/org/revplay/project/revplay/
├── config/
│   └── SecurityConfig.java          # JWT Security configuration
├── controller/
│   ├── AuthController.java          # Login/Register API
│   ├── HomeController.java          # Landing page
│   ├── SongController.java          # Song CRUD (to be implemented)
│   ├── AlbumController.java         # Album CRUD (to be implemented)
│   └── PlaylistController.java      # Playlist CRUD (to be implemented)
├── dto/
│   ├── request/
│   │   ├── LoginRequest.java
│   │   └── RegisterRequest.java
│   └── response/
│       ├── JwtResponse.java
│       └── MessageResponse.java
├── entity/
│   ├── User.java
│   ├── Role.java
│   ├── Song.java
│   ├── Album.java
│   ├── Playlist.java
│   ├── PlaylistSong.java
│   ├── ListeningHistory.java
│   ├── Favorite.java
│   └── FollowedPlaylist.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   ├── UnauthorizedException.java
│   └── FileStorageException.java
├── repository/
│   ├── UserRepository.java
│   ├── SongRepository.java
│   ├── AlbumRepository.java
│   ├── PlaylistRepository.java
│   ├── ListeningHistoryRepository.java
│   ├── FavoriteRepository.java
│   └── FollowedPlaylistRepository.java
├── security/
│   ├── JwtTokenProvider.java
│   ├── JwtAuthenticationFilter.java
│   └── CustomUserDetailsService.java
├── service/
│   ├── AuthService.java
│   ├── UserService.java (interface)
│   └── impl/
│       └── UserServiceImpl.java
└── RevPlayApplication.java
```

---

## 🔐 Security Features

### JWT Authentication
- Stateless authentication using JSON Web Tokens
- Token expiry: 24 hours (configurable)
- BCrypt password hashing (strength 12)
- Role-based access control (LISTENER, ARTIST, ADMIN)

### Security Best Practices
✅ CORS enabled for API access  
✅ Method-level security with `@PreAuthorize`  
✅ Global exception handling  
✅ Input validation with Bean Validation  
✅ SQL injection prevention (Parameterized queries)  

---

## 🎨 Frontend (Planned)

### Pages
- ✅ Landing Page (`index.html`)
- ✅ Login Page (`login.html`)
- ✅ Register Page (`register.html`)
- ⏳ Browse Page (songs, albums, artists)
- ⏳ Search Results
- ⏳ Song Details
- ⏳ Album Details
- ⏳ Artist Profile
- ⏳ User Dashboard
- ⏳ Artist Dashboard (with analytics)

### UI/UX Features (Planned)
- Dark theme by default
- Integrated music player (sticky bottom bar)
- Responsive design (mobile & desktop)
- Smooth transitions and hover effects
- Loading states and empty state illustrations

---

## 📈 Next Steps (Roadmap)

### Phase 1: Core Functionality ✅ (Current)
- [x] Project setup
- [x] Database entities
- [x] JWT authentication
- [x] User registration/login API
- [x] Security configuration

### Phase 2: Song Management (In Progress)
- [ ] Song upload API with file storage
- [ ] Album creation and management
- [ ] Song listing and details endpoints
- [ ] Search functionality

### Phase 3: Playlists & Favorites
- [ ] Playlist CRUD operations
- [ ] Add/remove songs from playlists
- [ ] Favorite/unfavorite songs
- [ ] Listening history tracking

### Phase 4: Music Player
- [ ] Integrated HTML5 audio player
- [ ] Play/pause, next/previous controls
- [ ] Queue management
- [ ] Shuffle and repeat modes

### Phase 5: Artist Features
- [ ] Artist profile page
- [ ] Analytics dashboard
- [ ] Play count tracking
- [ ] Top songs/trending

### Phase 6: UI/UX Enhancement
- [ ] Modern dark theme CSS
- [ ] Responsive layouts
- [ ] Animations and transitions
- [ ] Mobile optimization

---

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AuthServiceTest

# Skip tests during build
mvn install -DskipTests
```

---

## 🛠️ Troubleshooting

### Common Issues

**1. `Dialect implementation must be provided` error**
```properties
# Add to application.properties:
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

**2. Database connection failed**
- Check MySQL is running
- Verify credentials in `application.properties`
- Ensure database `revplay` exists

**3. Port 8080 already in use**
```properties
# Change port in application.properties:
server.port=8081
```

**4. Lombok not working in IDE**
- Install Lombok plugin for your IDE
- Enable annotation processing in IDE settings

---

## 👥 Contributors

Built by RevPlay Team

---

## 📄 License

This project is for educational purposes.

---

## 📞 Support

For issues and questions, please create an issue in the repository.

---

**Happy Streaming! 🎶**
#   R e v P l a y  
 