package com.example.movieapp.model

data class Credits(
    val cast: List<Cast>
)

data class Cast(
    val id: Int,
    val name: String,
    val profile_path: String?
)
