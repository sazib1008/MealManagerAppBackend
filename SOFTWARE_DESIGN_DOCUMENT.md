# Hall Meal Management System
## Software Design Document

**Version:** 1.0  
**Date:** 2024  
**Technology Stack:** Spring Boot 4.0.1, Kotlin 2.2.21, PostgreSQL, Spring Security + JWT

---

## 1. Project Purpose

The Hall Meal Management System is a comprehensive backend platform designed to digitize and automate daily meal operations in student halls (hostels). The system replaces manual meal sheets, cash handling, and paper-based record keeping with a secure, auditable, role-based digital solution.

**Primary Objectives:**
- Eliminate manual meal tracking errors
- Provide real-time financial transparency
- Ensure accurate meal count for kitchen planning
- Automate manager reward calculations
- Maintain complete audit trails for all operations
- Enforce strict access control and data integrity

**Target Users:** University administrators, hall authorities (teachers), students, meal managers, and hall workers (chefs).

---

## 2. Core Problems & Solutions

| Problem | Current State | Solution | Impact |
|---------|--------------|----------|--------|
| **Manual Meal Sheets** | Paper-based tracking, prone to errors, lost records | Digital meal entries with validation rules | 100% accuracy, no lost data |
| **Cash Handling** | Physical cash, no audit trail, security risks | Digital transactions with approval workflow | Full transparency, secure |
| **Meal Count Accuracy** | Manual counting, discrepancies with kitchen | Real-time meal aggregation, immutable snapshots | Perfect alignment with kitchen needs |
| **Manager Compensation** | Manual calculation, disputes, delays | Automated reward system (5 TK/meal) | Fair, timely, dispute-free |
| **Access Control** | No role separation, unauthorized access | RBAC with JWT + OAuth2 | Secure, controlled access |
| **Data Loss** | Paper records can be lost/damaged | Database with soft deletes, audit logs | Zero data loss |
| **Cut-off Time Management** | No enforcement, late entries | Automated locking at cut-off time | Prevents food waste |
| **Guest Meal Tracking** | Not properly tracked | Separate guest count field | Accurate cost calculation |

---

## 3. System Actors & Roles

### 3.1 Admin
**Responsibilities:**
- System-wide configuration and management
- User account creation and role assignment
- Hall creation and configuration
- View system-wide reports and analytics
- Manage OAuth2 provider settings
- Access all audit logs

**Key Permissions:**
- Full CRUD on all entities
- Override any restrictions
- View all halls and users
- System configuration changes

### 3.2 Hall Authority (Teacher)
**Responsibilities:**
- Manage their assigned hall(s)
- Approve/reject student membership requests
- Assign/revoke meal manager roles
- Lock/unlock dining for their hall
- Approve financial transactions
- View hall-specific reports

**Key Permissions:**
- Hall configuration (meal price, capacity)
- Membership approval workflow
- Manager assignment (30-day term)
- Dining lock/unlock
- Transaction approval
- View hall audit logs

### 3.3 Student
**Responsibilities:**
- Request hall membership
- Mark daily meal attendance
- Add guest meals (up to limit)
- View personal balance and transaction history
- Request balance deposits

**Key Permissions:**
- Read own data only
- Create meal entries (before cut-off)
- Create deposit transactions (pending approval)
- View own balance and history

### 3.4 Meal Manager (Temporary Dual Role)
**Responsibilities:**
- All student permissions
- Lock/unlock dining for their hall (with priority rules)
- View hall meal summaries
- Receive automated rewards (5 TK per meal)

**Key Permissions:**
- Student permissions +
- Dining lock/unlock (lower priority than Authority)
- View hall meal statistics
- Auto-expires after 30 days

**Important:** Manager is a temporary role assigned to students. A user can be both STUDENT and MEAL_MANAGER simultaneously.

### 3.5 Hall Worker (Chef)
**Responsibilities:**
- View daily meal counts for kitchen planning
- View guest meal counts
- Access meal summaries (read-only)

**Key Permissions:**
- Read-only access to meal data
- View daily summaries
- No write permissions

---

## 4. Authentication & Security Model

### 4.1 JWT Authentication
- **Token Type:** Bearer JWT
- **Token Lifetime:** 24 hours (configurable)
- **Refresh Token:** Supported (optional implementation)
- **Claims:** User ID, email, roles, provider
- **Storage:** HTTP-only cookies (recommended) or Authorization header

### 4.2 OAuth2 Integration
**Supported Providers:**
- Google OAuth2
- GitHub OAuth2

**Flow:**
1. User initiates OAuth login
2. System redirects to provider
3. Provider callback with authorization code
4. System exchanges code for user info
5. System creates/updates user account
6. System issues JWT token

### 4.3 Provider Immutability
**Critical Rule:** Once a user account is created with a specific `AuthProvider` (LOCAL, GOOGLE, GITHUB), the provider cannot be changed. This prevents account hijacking and maintains audit integrity.

**Implementation:**
- `provider` field is immutable after first save
- OAuth login attempts on existing LOCAL accounts are rejected
- Local password reset requires email verification

### 4.4 Role-Based Access Control (RBAC)
**Role Hierarchy:**
```
ADMIN > HALL_AUTHORITY > MEAL_MANAGER > STUDENT > HALL_WORKER
```

**Permission Model:**
- Roles are stored as a Set in User entity
- Users can have multiple roles (e.g., STUDENT + MEAL_MANAGER)
- Method-level security using `@PreAuthorize`
- Endpoint-level security in SecurityConfig

**Role Assignment Rules:**
- Only ADMIN can assign ADMIN role
- Only ADMIN and HALL_AUTHORITY can assign HALL_AUTHORITY
- Only HALL_AUTHORITY can assign MEAL_MANAGER (to students in their hall)
- Students are assigned STUDENT role during membership approval
- HALL_WORKER role assigned by ADMIN or HALL_AUTHORITY

---

## 5. Hall Lifecycle

### Step 1: Hall Creation
1. **Admin creates hall** with:
   - Name, code (unique), description
   - Address, contact information
   - Max capacity, initial meal price
   - Assigns Hall Authority (teacher)

2. **System Actions:**
   - Creates Hall record
   - Links Authority user
   - Initializes with `isActive = true`
   - Sets `currentStudents = 0`

### Step 2: Student Membership Request
1. **Student requests membership:**
   - Student selects hall
   - System creates HallMembership with status = PENDING

2. **System Validations:**
   - Hall must be active
   - Hall must have capacity
   - Student must not already be a member
   - Student must have STUDENT role

### Step 3: Authority Approval
1. **Hall Authority reviews request:**
   - Views pending memberships
   - Approves or rejects

2. **On Approval:**
   - Sets status = APPROVED
   - Sets `joinedAt = now()`
   - Increments `hall.currentStudents`
   - Creates StudentBalance record (balance = 0)
   - Sends notification (future enhancement)

3. **On Rejection:**
   - Sets status = REJECTED
   - Records reason (optional field)

### Step 4: Active Membership
- Student can now:
  - Mark daily meals
  - Request balance deposits
  - View hall information
  - Be assigned as manager (if selected)

### Step 5: Membership Termination
1. **Student leaves hall:**
   - Authority sets status = SUSPENDED or marks as left
   - Sets `leftAt = now()`
   - Decrements `hall.currentStudents`
   - Balance remains (for historical records)
   - Meal entries become read-only

---

## 6. Meal Management Logic

### 6.1 Daily Meal Rules

**Core Rule:** One meal entry per student per day.

**Entry Structure:**
- `mealStatus`: Enum (ON=1 meal unit, DOUBLE=2 meal units, OFF=0)
- `guestCount`: Integer (0-10, configurable limit)
- `totalMeals`: Calculated as `mealUnits + guestCount`
- `mealDate`: LocalDate (immutable after creation)

**Meal Unit Definition:**
- 1 meal unit = lunch + dinner combined
- ON = 1 meal unit (student eats both lunch and dinner)
- DOUBLE = 2 meal units (student eats both meals twice, or special arrangement)
- OFF = 0 meal units (student doesn't eat)

**Business Rules:**
1. Student can only create one MealPreference per day for their hall
2. Entry must be created before cut-off time (unless dining is locked)
3. Once locked (after cut-off), entry becomes immutable
4. Guest count has maximum limit (e.g., 10 per day)
5. Guest meals are charged at same rate as student meals

### 6.2 Guest Meals

**Purpose:** Track meals for visitors (family, friends) to ensure accurate kitchen planning and billing.

**Rules:**
- Guest count is separate from student's own meal
- Each guest meal is charged at full meal price
- Guest meals count toward total meal count for kitchen
- Guest meals are included in manager reward calculation

**Example:**
- Student meal units: 1 (ON status)
- Guest meals: 2
- Total meals: 3
- Charge: 3 × mealPrice

**Manager Reward Calculation:**
- Reward = Total meal units × 5.00 TK
- Each meal unit (lunch+dinner) = 1 reward unit
- DOUBLE status = 2 reward units

### 6.3 Immutable Meal Snapshots

**Why Snapshots?**
- Prevents retroactive changes that would affect financial calculations
- Ensures manager rewards are based on finalized data
- Maintains audit integrity

**Locking Mechanism:**
1. **Individual Entry Lock:**
   - `DailyMeal.isLocked = true` after cut-off time
   - Set by scheduled job or manual lock
   - Once locked, entry cannot be modified

2. **Hall-Level Lock:**
   - `DiningLock` entity prevents all meal entries for a date
   - Overrides individual student settings
   - Can be set by Authority or Manager (with priority)

3. **Snapshot Creation:**
   - `DailySummary` is created after cut-off time
   - Aggregates all meal data for the day
   - Calculates manager rewards
   - Once finalized, becomes immutable

---

## 7. Cut-off Time Rules

### 7.1 Locking Behavior

**Cut-off Time:** Configurable per hall (default: 10:00 AM for breakfast, 2:00 PM for lunch, 8:00 PM for dinner, or single daily cut-off).

**Automated Process:**
1. **Scheduled Job runs at cut-off time:**
   - Finds all unlocked DailyMeal entries for previous day
   - Locks each entry (`isLocked = true`, `lockedAt = now()`)
   - Creates DailySummary if not exists
   - Triggers reward calculation

2. **Manual Locking:**
   - Authority or Manager can lock dining before cut-off
   - Creates DiningLock record
   - Prevents new meal entries
   - Existing entries remain editable until cut-off

### 7.2 Reward Calculation Trigger

**When Rewards are Calculated:**
1. After cut-off time (automated)
2. When DailySummary is finalized
3. When manager term expires (retroactive calculation)

**Calculation Logic:**
- Iterate through all DailyMeal entries for the date
- Count total meals (student + guest)
- For each active manager during that date:
  - Reward = totalMeals × 5.00 TK
  - Split equally if multiple managers active
- Store in DailySummary.managerReward
- Create Transaction records (type = MANAGER_REWARD)

**Important:** Rewards are calculated from snapshot data, never recalculated from live data to ensure consistency.

---

## 8. Dining Lock System

### 8.1 Who Can Lock

**Priority Order (Highest to Lowest):**
1. **Hall Authority:** Can lock/unlock anytime, overrides all
2. **Meal Manager:** Can lock, but Authority can override
3. **System:** Automatic lock at cut-off time

**Lock Types (DiningStatus enum):**
- `OPEN`: Normal operation
- `LOCKED_BY_SYSTEM`: Cut-off time passed
- `LOCKED_BY_AUTHORITY`: Manual lock by Authority
- `LOCKED_BY_MANAGER`: Manual lock by Manager

### 8.2 Priority Rules

**Conflict Resolution:**
- If Authority locks, Manager cannot unlock
- If Manager locks, Authority can unlock or override
- System lock cannot be manually unlocked (only by Authority override)
- Multiple locks on same date: Highest priority wins

**Implementation:**
- `DiningLock` entity tracks who locked and when
- `DailyMeal` entries check DiningLock before allowing edits
- Lock status checked in service layer before meal operations

---

## 9. Financial System

### 9.1 Student Balance

**Balance Management:**
- Each StudentBalance record is unique per (student, hall) pair
- Balance is updated only through Transaction approval
- Balance cannot go negative (enforced in service layer)
- Balance is stored with currency (default: BDT)

**Balance Operations:**
- **Deposit:** Increases balance (requires approval)
- **Meal Deduction:** Decreases balance (automatic on meal entry, if enabled)
- **Manager Reward:** Not deducted from balance (separate payment)

### 9.2 Transaction Approval Workflow

**Transaction States:**
1. **PENDING:** Created by student, awaiting approval
2. **APPROVED:** Approved by Authority, balance updated
3. **REJECTED:** Rejected by Authority, no balance change
4. **CANCELLED:** Cancelled by student or system

**Approval Process:**
1. Student creates transaction (type = CASH_DEPOSIT, amount, description)
2. System generates unique `transactionCode`
3. Authority reviews pending transactions
4. Authority approves/rejects with optional reason
5. On approval:
   - Updates StudentBalance
   - Sets `approvedBy` and `approvedAt`
   - Creates audit log entry
6. On rejection:
   - Sets `rejectionReason`
   - No balance change
   - Creates audit log entry

**Transaction Types:**
- `CASH_DEPOSIT`: Student adds money (requires approval)
- `MEAL_DEDUCTION`: Automatic deduction for meals (system-generated)
- `MANAGER_REWARD`: Payment to manager (system-generated, separate account)

### 9.3 Audit Safety

**Audit Requirements:**
- All financial transactions are logged in AuditLog
- Transaction records are never deleted (soft delete only)
- Balance changes are traceable through Transaction history
- DailySummary provides immutable snapshot for reconciliation

**AuditLog Fields:**
- Entity type and ID
- Action (CREATE, UPDATE, DELETE, APPROVE, REJECT)
- Performed by (user)
- Old values and new values (JSON)
- IP address and user agent
- Timestamp

---

## 10. Manager Reward System

### 10.1 5 TK Per Meal

**Reward Formula:**
```
Reward = Total Meals (for the day) × 5.00 TK
```

**Distribution:**
- If single manager active: Full reward
- If multiple managers active: Split equally
- Example: 100 meals, 2 managers → 50 TK each

**Payment Timing:**
- Calculated after cut-off time
- Stored in DailySummary
- Transaction records created (type = MANAGER_REWARD)
- Paid separately from student balance system

### 10.2 Snapshot-Based Calculation

**Why Snapshots?**
- Prevents disputes from data changes
- Ensures consistency across reports
- Allows historical recalculation if needed (from snapshots)

**Calculation Process:**
1. After cut-off time, DailySummary is created
2. System aggregates all DailyMeal entries for the date
3. Identifies active managers (managerUntil > date)
4. Calculates reward per manager
5. Stores in DailySummary.managerReward
6. Creates Transaction records for each manager
7. Marks DailySummary as finalized

**Important:** Once finalized, DailySummary is immutable. Rewards are calculated from this snapshot, not from live DailyMeal data.

---

## 11. Manager Lifecycle

### 11.1 Assignment

**Assignment Process:**
1. Hall Authority selects a student from approved members
2. System calls `makeManager(termDays = 30)`
3. Sets `HallMembership.isManager = true`
4. Sets `managerFrom = now()`
5. Sets `managerUntil = now() + 30 days`
6. Adds MEAL_MANAGER role to User
7. Creates audit log entry

**Validation:**
- Student must be approved member of the hall
- Student must have STUDENT role
- Cannot assign if already a manager (unless expired)
- Hall must be active

### 11.2 30-Day Auto-Expiry

**Expiry Mechanism:**
1. Scheduled job runs daily (e.g., midnight)
2. Finds all HallMembership records where:
   - `isManager = true`
   - `managerUntil < now()`
3. For each expired manager:
   - Sets `isManager = false`
   - Removes MEAL_MANAGER role from User
   - Creates audit log entry
   - Sends notification (future enhancement)

**Important:** Expired managers retain their reward history. Only active managers receive new rewards.

**Manual Revocation:**
- Authority can revoke manager role before expiry
- Calls `revokeManager()` method
- Sets `managerUntil = now()`
- Removes role immediately

---

## 12. Data Integrity Rules

### 12.1 Soft Delete Only

**Rule:** No hard deletes in the system. All entities extend BaseEntity with `deletedAt` field.

**Implementation:**
- `BaseEntity.deletedAt` is nullable
- Queries filter out deleted records (`WHERE deletedAt IS NULL`)
- Soft delete sets `deletedAt = now()`
- Restore sets `deletedAt = null`

**Entities with Soft Delete:**
- User (account deactivation)
- Hall (hall closure)
- HallMembership (membership termination)
- DailyMeal (correction entries, but rare)
- Transaction (cancellation)
- AuditLog (never deleted, but can be archived)

### 12.2 Immutability Rules

**Immutable After Lock:**
- DailyMeal (after cut-off or manual lock)
- DailySummary (after finalization)
- Transaction (after approval/rejection)

**Immutable After Creation:**
- AuditLog (never modified)
- BaseEntity.id (UUID, never changes)
- BaseEntity.createdAt (never changes)
- User.provider (never changes after first save)

### 12.3 Referential Integrity

**Cascade Rules:**
- Deleting Hall: Soft delete only, memberships remain (historical)
- Deleting User: Soft delete, but transactions/meals remain (audit)
- Deleting HallMembership: Soft delete, historical meals remain

**Foreign Key Constraints:**
- All foreign keys are enforced at database level
- Cascade delete is NOT used (soft delete only)
- Orphaned records are prevented by application logic

### 12.4 Validation Rules

**Application-Level:**
- Meal price must be positive
- Guest count must be non-negative and within limit
- Balance cannot go negative
- Capacity cannot exceed maxCapacity
- Transaction amount must be positive
- Dates must be valid (no future meal dates beyond today)

**Database-Level:**
- Unique constraints: email, hall code, transaction code
- Not null constraints on required fields
- Check constraints: balance >= 0, guestCount >= 0

---

## 13. Scheduling & Automation

| Scheduled Task | Frequency | Time | Purpose | Priority |
|----------------|-----------|------|---------|----------|
| **Lock Daily Meals** | Daily | Cut-off time (configurable) | Lock all meal entries for previous day | High |
| **Create Daily Summary** | Daily | After cut-off time | Aggregate meal data, calculate rewards | High |
| **Expire Managers** | Daily | 00:00 (midnight) | Remove expired manager roles | Medium |
| **Calculate Manager Rewards** | Daily | After summary creation | Generate reward transactions | High |
| **Archive Old Audit Logs** | Monthly | 1st day, 02:00 | Move logs older than 1 year to archive | Low |
| **Send Daily Reports** | Daily | 08:00 | Email summary to Authority | Low |
| **Balance Reconciliation** | Weekly | Sunday, 03:00 | Verify balance consistency | Medium |

**Implementation:**
- Spring `@Scheduled` annotations
- Configurable via `application.properties`
- Timezone-aware (use server timezone or configurable)
- Error handling and retry logic
- Logging for all scheduled operations

---

## 14. API Design Philosophy

### 14.1 RESTful Principles

**Endpoint Structure:**
```
/api/v1/{resource}/{id}/{sub-resource}
```

**HTTP Methods:**
- `GET`: Read operations (list, detail)
- `POST`: Create operations
- `PUT`: Full update (replace)
- `PATCH`: Partial update
- `DELETE`: Soft delete

**Response Format:**
- Success: 200 (OK), 201 (Created), 204 (No Content)
- Client Error: 400 (Bad Request), 401 (Unauthorized), 403 (Forbidden), 404 (Not Found)
- Server Error: 500 (Internal Server Error)

### 14.2 API Versioning

**Strategy:** URL-based versioning (`/api/v1/`)

**Rationale:**
- Clear and explicit
- Allows multiple versions to coexist
- Easy to deprecate old versions

### 14.3 Pagination & Filtering

**Pagination:**
- Default page size: 20
- Max page size: 100
- Query params: `?page=0&size=20&sort=createdAt,desc`

**Filtering:**
- Query params for common filters
- Example: `?hallId=xxx&status=APPROVED&dateFrom=2024-01-01`

### 14.4 Error Handling

**Error Response Format:**
```json
{
  "timestamp": "2024-01-01T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/meals",
  "details": [
    {
      "field": "guestCount",
      "message": "Guest count cannot exceed 10"
    }
  ]
}
```

**Exception Hierarchy:**
- `ValidationException`: 400
- `UnauthorizedException`: 401
- `ForbiddenException`: 403
- `NotFoundException`: 404
- `ConflictException`: 409
- `InternalServerException`: 500

### 14.5 OpenAPI/Swagger Documentation

**Implementation:**
- SpringDoc OpenAPI 3
- Auto-generated from annotations
- Available at `/swagger-ui.html`
- Includes authentication options
- Example requests/responses

---

## 15. Scalability & Future Growth

### 15.1 Current Design Assumptions

**Initial Scale:**
- 10-50 halls
- 100-500 students per hall
- 5,000-25,000 total students
- 1,000-5,000 daily meal entries
- 100-500 daily transactions

### 15.2 Scalability Considerations

**Database:**
- Indexes on foreign keys and frequently queried fields
- Partitioning for DailyMeal by date (future)
- Read replicas for reporting (future)
- Connection pooling (HikariCP)

**Application:**
- Stateless design (JWT, no server-side sessions)
- Horizontal scaling ready (multiple instances)
- Caching for frequently accessed data (Redis, future)
- Async processing for heavy operations (future)

**Performance Optimizations:**
- Lazy loading for relationships
- Batch operations for bulk updates
- Pagination for large result sets
- Query optimization (avoid N+1 queries)

### 15.3 Future Enhancements

**Phase 2:**
- Real-time notifications (WebSocket)
- Mobile app (React Native/Flutter)
- Payment gateway integration
- Advanced analytics dashboard
- Email/SMS notifications

**Phase 3:**
- Multi-tenant support (multiple institutions)
- Machine learning for meal prediction
- Integration with university ERP
- Barcode/QR code meal scanning
- Automated inventory management

---

## 16. Why This Design Works

### 16.1 Addresses Core Problems

✅ **Accuracy:** Immutable snapshots prevent retroactive changes  
✅ **Transparency:** Complete audit trail for all operations  
✅ **Security:** RBAC + JWT + OAuth2 ensures controlled access  
✅ **Automation:** Scheduled jobs eliminate manual work  
✅ **Fairness:** Automated reward calculation prevents disputes  
✅ **Scalability:** Stateless design allows horizontal scaling  
✅ **Maintainability:** Clear separation of concerns, well-documented  

### 16.2 Design Principles Applied

**SOLID Principles:**
- Single Responsibility: Each entity/service has one purpose
- Open/Closed: Extensible via interfaces, closed for modification
- Liskov Substitution: Proper inheritance hierarchy
- Interface Segregation: Focused service interfaces
- Dependency Inversion: Depend on abstractions

**Domain-Driven Design:**
- Rich domain models (entities with business logic)
- Aggregate roots (Hall, User, DailyMeal)
- Value objects (Money, Date ranges)
- Domain events (future: event sourcing)

**Security by Design:**
- Defense in depth (multiple security layers)
- Principle of least privilege (role-based access)
- Audit everything (comprehensive logging)
- Input validation (at multiple layers)

---

## 17. Technology Summary

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| **Framework** | Spring Boot | 4.0.1 | Application framework |
| **Language** | Kotlin | 2.2.21 | Primary programming language |
| **Database** | PostgreSQL | Latest | Relational database |
| **ORM** | Hibernate/JPA | (via Spring Boot) | Object-relational mapping |
| **Security** | Spring Security | (via Spring Boot) | Authentication & authorization |
| **JWT** | JJWT | 0.11.5 | Token generation & validation |
| **OAuth2** | Spring OAuth2 | (via Spring Boot) | Social login integration |
| **API Docs** | SpringDoc OpenAPI | (to be added) | API documentation |
| **Scheduling** | Spring Scheduler | (via Spring Boot) | Cron jobs & scheduled tasks |
| **Migration** | Flyway | (to be added) | Database version control |
| **Build Tool** | Maven | (via pom.xml) | Dependency management |
| **Testing** | JUnit 5, Kotlin Test | (via Spring Boot) | Unit & integration tests |

**Additional Libraries:**
- Jackson (JSON serialization)
- Kotlin Coroutines (async operations, future)
- Reactor (reactive programming, future)

---

## 18. What Comes Next (Development Roadmap)

### Phase 1: Foundation (Weeks 1-2)
- [x] Entity models (User, Hall, DailyMeal, etc.)
- [ ] Repository layer (JPA repositories)
- [ ] DTOs and mappers
- [ ] Exception handling framework
- [ ] Security configuration (JWT + OAuth2)
- [ ] Basic API endpoints (CRUD)

### Phase 2: Core Features (Weeks 3-4)
- [ ] Meal management (create, lock, unlock)
- [ ] Dining lock system
- [ ] Transaction approval workflow
- [ ] Manager assignment and expiry
- [ ] Daily summary generation
- [ ] Reward calculation

### Phase 3: Automation (Week 5)
- [ ] Scheduled jobs (lock meals)
- [ ] Scheduled jobs (expire managers)
- [ ] Scheduled jobs (generate summaries)
- [ ] Scheduled jobs (calculate rewards)

### Phase 4: Security & Validation (Week 6)
- [ ] Complete RBAC implementation
- [ ] Input validation (Bean Validation)
- [ ] Audit logging (all operations)
- [ ] OAuth2 provider integration
- [ ] Provider immutability enforcement

### Phase 5: Testing & Documentation (Week 7)
- [ ] Unit tests (services, utilities)
- [ ] Integration tests (API endpoints)
- [ ] Security tests
- [ ] OpenAPI/Swagger documentation
- [ ] API documentation completion

### Phase 6: Deployment Preparation (Week 8)
- [ ] Flyway migrations
- [ ] Environment configuration
- [ ] Docker containerization
- [ ] Production-ready logging
- [ ] Performance optimization
- [ ] Security hardening

### Phase 7: Future Enhancements (Post-MVP)
- [ ] Real-time notifications
- [ ] Advanced reporting
- [ ] Payment gateway
- [ ] Mobile app backend
- [ ] Analytics dashboard

---

## Conclusion

This design document serves as the **single source of truth** for the Hall Meal Management System. It provides a comprehensive blueprint for building a secure, scalable, and maintainable backend platform that addresses all core business requirements while maintaining flexibility for future growth.

The system's architecture emphasizes:
- **Data Integrity:** Immutable snapshots, soft deletes, audit trails
- **Security:** Multi-layer security with RBAC and OAuth2
- **Automation:** Scheduled jobs eliminate manual processes
- **Transparency:** Complete auditability and financial tracking
- **Scalability:** Stateless design ready for horizontal scaling

All development should align with this document, and any deviations should be documented and approved through the appropriate channels.

---

**Document Status:** ✅ Complete  
**Last Updated:** 2024  
**Next Review:** After Phase 1 completion

