# Android App Development Prompt for Hall Meal Management System

## Project Overview

Develop a native Android application in Kotlin for a **Hall Meal Management System** that connects to an existing Spring Boot backend API. The app manages student hall memberships, meal preferences, transactions, and hall administration with role-based access control.

## Backend API Base URL
- **Base URL**: `http://localhost:8080/api` (configurable)
- **Authentication**: JWT Bearer tokens
- **OAuth2 Providers**: Google, GitHub (via backend redirect flow)

## Technology Stack Requirements

### Core Libraries
- **Navigation**: Jetpack Navigation Component 3.x
- **JSON Parsing**: Moshi with KSP (Kotlin Symbol Processing)
- **Dependency Injection**: Hilt
- **Architecture**: MVVM with ViewModel
- **Networking**: Retrofit 2.x with OkHttp
- **Coroutines**: Kotlin Coroutines + Flow
- **UI**: Material Design 3 (Material You)
- **Image Loading**: Coil
- **Data Storage**: DataStore (for tokens, preferences)

### Build Configuration
- **Language**: Kotlin 100%
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Build Tool**: Gradle with Kotlin DSL
- **KSP Version**: Latest stable

## Project Structure

```
app/
├── data/
│   ├── local/
│   │   ├── dao/
│   │   └── database/
│   ├── remote/
│   │   ├── api/
│   │   ├── dto/
│   │   └── interceptor/
│   └── repository/
├── domain/
│   ├── model/
│   ├── usecase/
│   └── repository/
├── presentation/
│   ├── ui/
│   │   ├── auth/
│   │   ├── student/
│   │   ├── manager/
│   │   ├── provost/
│   │   └── common/
│   ├── viewmodel/
│   └── navigation/
└── di/
```

## Authentication & Registration Flow

### 1. Registration Screen
- **Fields**: Email, Password, First Name, Last Name, Phone (optional), Gender, Roles (multi-select)
- **Role Options**: STUDENT, PROVOST, CHEF, ADMIN (based on backend enum)
- **Validation**: Email format, password strength, required fields
- **API**: `POST /api/auth/register`
- **Request DTO**:
```kotlin
data class RegisterRequest(
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val phone: String?,
    val gender: Gender, // MALE, FEMALE, OTHER
    val roles: Set<Role> // STUDENT, PROVOST, CHEF, etc.
)
```

### 2. Login Screen
- **Fields**: Email, Password
- **OAuth2 Buttons**: Google, GitHub (redirects to backend OAuth endpoints)
- **API**: `POST /api/auth/login`
- **Response**: JWT tokens (accessToken, refreshToken)
- **Token Storage**: Secure DataStore

### 3. OAuth2 Flow
- **Google OAuth**: Use backend redirect URL `/oauth2/authorization/google`
- **GitHub OAuth**: Use backend redirect URL `/oauth2/authorization/github`
- **Profile Completion**: If OAuth user needs to complete profile, show completion screen
- **API**: `POST /api/auth/oauth2/complete-profile`

### 4. Token Management
- Store accessToken and refreshToken securely in DataStore
- Auto-refresh token when expired (intercept 401 responses)
- Logout clears tokens and navigates to login

## Role-Based Navigation & Features

### Student Role Features

#### 1. Hall Membership
- **Request Membership**: `POST /api/halls/{hallId}/memberships/apply`
- **View Status**: Check pending/approved membership
- **Screen**: List available halls, request membership, view status

#### 2. Meal Management
- **Toggle Meal**: `POST /api/me/meal-preferences/toggle` (body: `{ "date": "YYYY-MM-DD" }`)
- **Set Meal Status**: `PUT /api/me/meal-preferences` (body: `{ "date": "YYYY-MM-DD", "mealStatus": "ON" | "OFF" }`)
- **View Preferences**: `GET /api/me/meal-preferences?start=YYYY-MM-DD&end=YYYY-MM-DD`
- **Guest Meals**: `POST /api/meals/guest` (body: `{ "date": "YYYY-MM-DD", "guestCount": Int }`)
  - **Rule**: Can only add guest meals if own meal is ON
- **Screen**: Calendar view with meal status, toggle buttons, guest meal input

#### 3. Balance & Transactions
- **Check Balance**: `GET /api/me/balance`
- **Create Payment Request**: `POST /api/halls/{hallId}/payment-requests`
- **View Fines**: `GET /api/me/fines`
- **Screen**: Balance display, payment request form, transaction history

#### 4. Meal Manager Request (if student wants to become manager)
- **Request**: `POST /api/halls/{hallId}/meal-manager-requests`
- **View Status**: Check pending/approved/rejected requests
- **Screen**: Request form, status display

### Meal Manager Role Features (Additional to Student)

#### 1. Dining Lock Control
- **Lock Dining**: `POST /api/halls/{hallId}/dining-locks` (body: `{ "lockDate": "YYYY-MM-DD", "reason": String }`)
- **Unlock Dining**: `POST /api/halls/{hallId}/dining-locks/unlock?date=YYYY-MM-DD`
- **Check Lock Status**: `GET /api/halls/{hallId}/dining-locks?date=YYYY-MM-DD`
- **Screen**: Lock/unlock controls, lock history

#### 2. Meal Analytics
- **Grocery Estimation**: `GET /api/grocery/estimate?hallId={uuid}&date=YYYY-MM-DD`
- **Monthly Expense**: `GET /api/analytics/monthly-expense?hallId={uuid}&month=Int&year=Int`
- **Meal Trends**: `GET /api/analytics/meal-trends?hallId={uuid}&month=Int&year=Int`
- **Screen**: Charts, statistics, meal counts

#### 3. Payment Requests Management
- **View Pending**: `GET /api/halls/{hallId}/payment-requests/pending`
- **Accept**: `POST /api/payment-requests/{id}/accept`
- **Reject**: `POST /api/payment-requests/{id}/reject`
- **Screen**: List of pending requests, approve/reject actions

#### 4. Refunds & Fines
- **Issue Refund**: `POST /api/students/{studentId}/refund?amount=BigDecimal&reason=String`
- **View Transactions by Term**: `GET /api/manager-terms/{termId}/payment-requests`
- **Screen**: Refund form, transaction history by manager term

#### 5. Inventory & Expenses
- **Add Inventory**: `POST /api/inventory`
- **Add Bazar Expense**: `POST /api/bazar-expenses`
- **Screen**: Inventory list, expense entry forms

### Provost Role Features (Hall Authority)

#### 1. Hall Management
- **Create Hall**: `POST /api/halls` (body: CreateHallRequest)
- **Screen**: Hall creation form, hall list

#### 2. Membership Approval
- **View Pending**: `GET /api/halls/{hallId}/memberships/pending`
- **Approve**: `POST /api/memberships/{membershipId}/approve`
- **Reject**: `POST /api/memberships/{membershipId}/reject`
- **Screen**: List of pending memberships, approve/reject actions

#### 3. Meal Manager Appointment
- **View Requests**: `GET /api/halls/{hallId}/meal-manager-requests/pending`
- **Approve Request**: `POST /api/meal-manager-requests/{requestId}/approve` (body: `{ "termWorkingDays": Int? }`)
- **Reject Request**: `POST /api/meal-manager-requests/{requestId}/reject`
- **Direct Appointment**: `POST /api/halls/{hallId}/meal-managers` (body: `{ "studentId": UUID, "termWorkingDays": Int? }`)
- **Screen**: Manager requests list, appointment form

#### 4. All Manager Features
- Provost has access to all Meal Manager features

## Data Models (Moshi DTOs)

### Authentication
```kotlin
@JsonClass(generateAdapter = true)
data class RegisterRequest(
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val phone: String?,
    val gender: String, // "MALE", "FEMALE", "OTHER"
    val roles: Set<String> // "STUDENT", "PROVOST", etc.
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class JwtResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val id: String,
    val email: String,
    val roles: List<String>
)
```

### Meal Preferences
```kotlin
@JsonClass(generateAdapter = true)
data class MealPreferenceDto(
    val id: String,
    val studentId: String,
    val date: String, // ISO date format
    val mealStatus: String, // "ON", "OFF"
    val guestCount: Int,
    val updatedAt: String // ISO datetime
)

@JsonClass(generateAdapter = true)
data class ToggleMealRequest(
    val date: String
)

@JsonClass(generateAdapter = true)
data class SetMealRequest(
    val date: String,
    val mealStatus: String // "ON" or "OFF"
)

@JsonClass(generateAdapter = true)
data class GuestMealRequest(
    val date: String,
    val guestCount: Int
)
```

### Hall & Membership
```kotlin
@JsonClass(generateAdapter = true)
data class HallDto(
    val id: String,
    val name: String,
    val uniqueUsername: String,
    val campusName: String?,
    val description: String?,
    val address: String?,
    val contactEmail: String?,
    val contactPhone: String?,
    val maxCapacity: Int?
)

@JsonClass(generateAdapter = true)
data class HallMembershipDto(
    val id: String,
    val hallId: String,
    val studentId: String,
    val status: String, // "PENDING", "APPROVED", "REJECTED"
    val joinedAt: String?
)
```

### Transactions
```kotlin
@JsonClass(generateAdapter = true)
data class PaymentRequestDto(
    val id: String,
    val fromStudentId: String,
    val toManagerId: String,
    val hallId: String,
    val amount: String, // BigDecimal as string
    val status: String, // "PENDING", "ACCEPTED", "REJECTED"
    val requestDate: String,
    val responseDate: String?,
    val note: String?
)

@JsonClass(generateAdapter = true)
data class BalanceResponse(
    val balance: String // BigDecimal as string
)
```

## UI/UX Requirements

### Design System
- **Theme**: Material Design 3 (Material You)
- **Color Scheme**: Support light/dark mode
- **Typography**: Material Typography scale
- **Icons**: Material Icons
- **Components**: Material 3 components (Cards, Chips, FABs, etc.)

### Navigation Structure
```
Main Navigation (Bottom Navigation for Student/Manager):
├── Home (Dashboard)
├── Meals (Calendar view)
├── Transactions
└── Profile

Provost Navigation:
├── Halls
├── Memberships (Pending approvals)
├── Managers
└── Analytics
```

### Key Screens

1. **Splash Screen**: Check authentication, navigate to login or home
2. **Login/Register**: Material Design forms with validation
3. **Dashboard**: Role-specific dashboard with quick actions
4. **Meal Calendar**: Calendar view with meal status indicators, toggle buttons
5. **Transaction History**: List of transactions with filters
6. **Settings**: Profile, logout, theme toggle

## Error Handling

- **Network Errors**: Show user-friendly messages
- **401 Unauthorized**: Auto-refresh token or redirect to login
- **403 Forbidden**: Show "Access Denied" message
- **Validation Errors**: Show field-specific errors
- **Generic Errors**: Show toast/snackbar with error message

## Security Requirements

1. **Token Storage**: Use EncryptedSharedPreferences or DataStore with encryption
2. **Certificate Pinning**: Implement for production (optional)
3. **Biometric Auth**: Optional biometric login for convenience
4. **Secure Logout**: Clear all tokens and cached data

## Testing Requirements

- **Unit Tests**: ViewModels, UseCases, Repositories
- **UI Tests**: Critical user flows (login, meal toggle, etc.)
- **Integration Tests**: API calls with mock server

## Additional Features

1. **Offline Support**: Cache meal preferences locally, sync when online
2. **Push Notifications**: For payment approvals, membership status changes (future)
3. **QR Code**: Generate/scan meal QR codes (backend has endpoint: `GET /api/meals/qr`)
4. **Date Formatting**: Use proper locale-aware date formatting
5. **Loading States**: Show loading indicators for async operations
6. **Pull to Refresh**: Implement for lists and data screens

## Implementation Checklist

- [ ] Setup project with Hilt, Navigation, Moshi, KSP
- [ ] Implement authentication flow (login, register, OAuth2)
- [ ] Create data layer (API interfaces, DTOs, repositories)
- [ ] Implement token management and refresh logic
- [ ] Build student screens (meal management, transactions)
- [ ] Build manager screens (dining lock, analytics)
- [ ] Build provost screens (hall management, approvals)
- [ ] Implement role-based navigation
- [ ] Add error handling and loading states
- [ ] Implement offline caching
- [ ] Add unit and UI tests
- [ ] Polish UI/UX with Material Design 3

## Notes

- All dates should be in ISO format (YYYY-MM-DD) for API calls
- Use Kotlin Coroutines Flow for reactive data streams
- Implement proper ViewModel state management (StateFlow/State)
- Use sealed classes for UI states (Loading, Success, Error)
- Follow Android Architecture Guidelines
- Use Compose if preferred (optional, but recommended for modern Android)

---

**Start by creating the project structure, setting up dependencies, and implementing the authentication flow first. Then proceed with role-specific features based on the user's role.**
