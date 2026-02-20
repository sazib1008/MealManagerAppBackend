package com.example.holl_sazib.database.model

enum class Role {
    STUDENT, MEAL_MANAGER, CHEF, PROVOST, ASSISTANT_PROVOST,
    HALL_OFFICER, ACCOUNTANT, SECURITY, CLEANER, ELECTRICIAN,
    PLUMBER, GENERAL_WORKER
}

enum class Permission {
    MEAL_CREATE, MEAL_UPDATE, MEAL_DELETE, MEAL_VIEW,
    BILL_VIEW, USER_MANAGE
}

enum class Gender { MALE, FEMALE, OTHER }
enum class DutyShift { MORNING, DAY, NIGHT, ROTATIONAL }
enum class AuthProvider { LOCAL, GOOGLE, FACEBOOK }