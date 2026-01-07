package com.example.movieapp.activity

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movieapp.BuildConfig
import com.example.movieapp.R
import com.example.movieapp.adapter.InfoAdapter
import com.example.movieapp.adapter.ActorAdapter
import com.example.movieapp.api.RetrofitClient
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {

    private val api = RetrofitClient.instance
    private val API_KEY = BuildConfig.TMDB_API_KEY

    // Views
    private lateinit var imgPoster: ImageView
    private lateinit var btnBack: ImageView
    private lateinit var btnFavorite: ImageView
    private lateinit var tvRating: TextView
    private lateinit var tvMovieTitle: TextView
    private lateinit var rvInfo: RecyclerView
    private lateinit var tvSummaryContent: TextView
    private lateinit var tvActorsContent: TextView
    private lateinit var rvActors: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        bindViews()
        setupRecyclerViews()

        val movieId = intent.getIntExtra("movie_id", -1)
        if (movieId != -1) {
            fetchMovieDetail(movieId)
            fetchCredits(movieId)
        }

        btnBack.setOnClickListener { finish() }
    }

    private fun bindViews() {
        imgPoster = findViewById(R.id.imgPoster)
        btnBack = findViewById(R.id.btnBack)
        btnFavorite = findViewById(R.id.btnFavorite)
        tvRating = findViewById(R.id.tvRating)
        tvMovieTitle = findViewById(R.id.tvMovieTitle)
        rvInfo = findViewById(R.id.rvInfo)
        tvSummaryContent = findViewById(R.id.tvSummaryContent)
        tvActorsContent = findViewById(R.id.tvActorsContent)
        rvActors = findViewById(R.id.rvActors)
    }

    private fun setupRecyclerViews() {
        rvInfo.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        rvActors.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
    }


    private fun fetchMovieDetail(movieId: Int) {
        lifecycleScope.launch {
            try {
                val movie = api.getMovieDetail(movieId, API_KEY)

                tvMovieTitle.text = movie.title
                tvRating.text = movie.vote_average.toString()
                tvSummaryContent.text = movie.overview

                Glide.with(this@DetailActivity)
                    .load("https://image.tmdb.org/t/p/w500${movie.poster_path}")
                    .into(imgPoster)

                // Genres / Info
                rvInfo.adapter = InfoAdapter(movie.genres)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun fetchCredits(movieId: Int) {
        lifecycleScope.launch {
            try {
                val credits = api.getMovieCredits(movieId, API_KEY)

                // Text actors
                tvActorsContent.text = credits.cast
                    .take(5)
                    .joinToString(", ") { it.name }

                // Recycler actors
                rvActors.adapter = ActorAdapter(credits.cast)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
