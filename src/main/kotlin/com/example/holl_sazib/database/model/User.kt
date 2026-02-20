// file: com/example/holl_sazib/database/model/User.kt
package com.example.holl_sazib.database.model

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "users")
class User(

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    val id: UUID? = null,

    @Column(unique = true, nullable = false)
    var email: String,

    @Column(name = "password_hash")
    var passwordHash: String? = null,      // null for OAuth2 users

    @ElementCollection(targetClass = Role::class, fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = [JoinColumn(name = "user_id")])
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    var roles: MutableSet<Role> = mutableSetOf(Role.STUDENT),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var provider: AuthProvider = AuthProvider.LOCAL,

    @Column(name = "provider_id")
    var providerId: String? = null,

    @Column(name = "is_active", nullable = false)
    var isActive: Boolean = true,

    @Column(name = "is_email_verified", nullable = false)
    var isEmailVerified: Boolean = false,

    @Column(name = "last_login_at")
    var lastLoginAt: LocalDateTime? = null,

    @Column(name = "failed_login_attempts", nullable = false)
    var failedLoginAttempts: Int = 0,

    @Column(name = "account_locked_until")
    var accountLockedUntil: LocalDateTime? = null,

    @Column(name = "hall_id")
    var hallId: String? = null

) : UserDetails {

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    lateinit var createdAt: LocalDateTime

    @UpdateTimestamp
    @Column(nullable = false)
    lateinit var updatedAt: LocalDateTime

    // -------------------------------------------------------------------------
    // UserDetails implementation
    // -------------------------------------------------------------------------
    override fun getAuthorities(): MutableCollection<out GrantedAuthority> {
        val authorities = getPermissions().map { SimpleGrantedAuthority(it.name) }.toMutableSet()
        authorities.addAll(roles.map { SimpleGrantedAuthority("ROLE_${it.name}") })
        return authorities
    }

    override fun getPassword(): String? = passwordHash
    override fun getUsername(): String = email
    override fun isAccountNonExpired(): Boolean = true
    override fun isAccountNonLocked(): Boolean = !isAccountLocked
    override fun isCredentialsNonExpired(): Boolean = true
    override fun isEnabled(): Boolean = isActive

    // -------------------------------------------------------------------------
    // Role helpers
    // -------------------------------------------------------------------------
    fun hasRole(role: Role) = roles.contains(role)
    fun isStudent() = hasRole(Role.STUDENT)
    fun isMealManager() = hasRole(Role.MEAL_MANAGER)
    fun isChef() = hasRole(Role.CHEF)
    fun isProvost() = hasRole(Role.PROVOST)
    fun isStaff() = roles.any { it != Role.STUDENT }

    // -------------------------------------------------------------------------
    // Account locking
    // -------------------------------------------------------------------------
    val isAccountLocked: Boolean
        get() = accountLockedUntil?.isAfter(LocalDateTime.now()) ?: false

    fun incrementFailedLoginAttempts() {
        failedLoginAttempts++
    }

    fun resetFailedLoginAttempts() {
        failedLoginAttempts = 0
        accountLockedUntil = null
    }

    fun lockAccount(durationMinutes: Long) {
        accountLockedUntil = LocalDateTime.now().plusMinutes(durationMinutes)
    }

    fun unlockAccount() {
        failedLoginAttempts = 0
        accountLockedUntil = null
    }

    // -------------------------------------------------------------------------
    // Permission mapping (static for now)
    // -------------------------------------------------------------------------
    fun getPermissions(): Set<Permission> {
        val rolePermissions = mapOf(
            Role.STUDENT to setOf(Permission.MEAL_VIEW),
            Role.MEAL_MANAGER to setOf(Permission.MEAL_CREATE, Permission.MEAL_UPDATE, Permission.MEAL_DELETE, Permission.MEAL_VIEW),
            Role.CHEF to setOf(Permission.MEAL_CREATE, Permission.MEAL_UPDATE, Permission.MEAL_VIEW),
            Role.PROVOST to Permission.values().toSet(),
            Role.ASSISTANT_PROVOST to setOf(Permission.MEAL_VIEW, Permission.USER_MANAGE),
            Role.HALL_OFFICER to setOf(Permission.MEAL_VIEW, Permission.USER_MANAGE),
            Role.ACCOUNTANT to setOf(Permission.BILL_VIEW),
            Role.SECURITY to emptySet(),
            Role.CLEANER to emptySet(),
            Role.ELECTRICIAN to emptySet(),
            Role.PLUMBER to emptySet(),
            Role.GENERAL_WORKER to emptySet()
        )
        return roles.flatMap { rolePermissions[it] ?: emptySet() }.toSet()
    }

    fun hasPermission(permission: Permission) = getPermissions().contains(permission)
    
    // -------------------------------------------------------------------------
    // Hall creation helper
    // -------------------------------------------------------------------------
    fun hasCreatedHall(): Boolean = hallId != null
    fun isHallCreator(): Boolean = isProvost() && hasCreatedHall()

    // -------------------------------------------------------------------------
    // OAuth helper
    // -------------------------------------------------------------------------
    fun isOAuthUser() = provider != AuthProvider.LOCAL
}