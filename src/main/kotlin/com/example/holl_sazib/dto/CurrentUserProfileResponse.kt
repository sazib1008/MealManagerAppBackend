package com.example.holl_sazib.dto

data class CurrentUserProfileResponse(
    val studentProfile: StudentProfileResponse?,
    val staffProfile: StaffProfileResponse?
)