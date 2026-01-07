package com.example.movieapp.model

data class Movie(
    val id: Int,
    val title: String,
    val poster_path: String?,
    val vote_average: Float
)

data class PopularMovies(
    val page: Int,
    val results: List<Movie>
)