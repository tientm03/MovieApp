package com.example.movieapp.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.movieapp.BuildConfig
import com.example.movieapp.R
import com.example.movieapp.model.SlideItem
import com.example.movieapp.adapter.BestMovieAdapter
import com.example.movieapp.adapter.CategoryAdapter
import com.example.movieapp.adapter.SlideAdapter
import com.example.movieapp.api.RetrofitClient
import com.example.movieapp.model.Movie
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

class MainActivity : AppCompatActivity() {
    private lateinit var viewPager2: ViewPager2
    private lateinit var slideAdapter: SlideAdapter
    private lateinit var bestMovieAdapter: BestMovieAdapter
    private val API_KEY = BuildConfig.TMDB_API_KEY
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewPager2 = findViewById(R.id.sliderViewPager)

        val slideItems = mutableListOf(
            SlideItem(R.drawable.wide),
            SlideItem(R.drawable.wide1),
            SlideItem(R.drawable.wide3)
        )

        slideAdapter = SlideAdapter(slideItems, viewPager2)
        viewPager2.adapter = slideAdapter

        // cho hiệu ứng giống carousel
        viewPager2.setPageTransformer { page, position ->
            val scale = 0.85f + (1 - abs(position)) * 0.15f
            page.scaleY = scale
        }
        viewPager2.clipToPadding = false
        viewPager2.clipChildren = false
        viewPager2.offscreenPageLimit = 3
        viewPager2.getChildAt(0).overScrollMode = View.OVER_SCROLL_NEVER

        fetchPopularMovies()
        fetchUpcomingMovies()
        fetchCategories()
    }

    private fun fetchPopularMovies() {
        val recyclerView = findViewById<RecyclerView>(R.id.rvBestMovies)
        val progressBar = findViewById<ProgressBar>(R.id.progressBestMovies)

        recyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        progressBar.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance
                    .getPopularMovies(API_KEY)

                val movies = response.results.map {
                    Movie(
                        id = it.id,
                        title = it.title,
                        poster_path = it.poster_path?.let { path ->
                            "https://image.tmdb.org/t/p/w500$path"
                        },
                        vote_average = it.vote_average
                    )
                }

                withContext(Dispatchers.Main) {
                    recyclerView.adapter = BestMovieAdapter(movies) { movie ->
                        openDetail(movie.id)
                    }
                    progressBar.visibility = View.GONE
                }


            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        "Popular Movies error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun fetchUpcomingMovies() {
        val recyclerView = findViewById<RecyclerView>(R.id.rvUpcomingMovies)
        val progressBar = findViewById<ProgressBar>(R.id.progressUpcomingMovies)

        recyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        progressBar.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance
                    .getUpcomingMovies(API_KEY)

                val movies = response.results.map {
                    Movie(
                        id = it.id,
                        title = it.title,
                        poster_path = it.poster_path?.let { path ->
                            "https://image.tmdb.org/t/p/w500$path"
                        },
                        vote_average = it.vote_average
                    )
                }

                withContext(Dispatchers.Main) {
                    recyclerView.adapter = BestMovieAdapter(movies) { movie ->
                        openDetail(movie.id)
                    }
                    progressBar.visibility = View.GONE
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        "Upcoming error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun fetchCategories() {
        val recyclerView = findViewById<RecyclerView>(R.id.rvCategory)
        val progressBar = findViewById<ProgressBar>(R.id.progressCategory)

        recyclerView.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        progressBar.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance
                    .getMovieGenres(API_KEY)

                withContext(Dispatchers.Main) {
                    recyclerView.adapter = CategoryAdapter(response.genres) { genre ->
                        fetchMoviesByGenre(genre.id)
                    }
                    progressBar.visibility = View.GONE
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        "Category error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun fetchMoviesByGenre(genreId: Int) {
        val recyclerView = findViewById<RecyclerView>(R.id.rvBestMovies)
        val progressBar = findViewById<ProgressBar>(R.id.progressBestMovies)

        progressBar.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.instance
                    .getMoviesByGenre(API_KEY, genreId)

                val movies = response.results.map {
                    Movie(
                        id = it.id,
                        title = it.title,
                        poster_path = it.poster_path?.let { path ->
                            "https://image.tmdb.org/t/p/w500$path"
                        },
                        vote_average = it.vote_average
                    )
                }

                withContext(Dispatchers.Main) {
                    recyclerView.adapter = BestMovieAdapter(movies) { movie ->
                        openDetail(movie.id)
                    }
                    progressBar.visibility = View.GONE
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        "Filter error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun openDetail(movieId: Int) {
        val intent = Intent(this, DetailActivity::class.java)
        intent.putExtra("movie_id", movieId)
        startActivity(intent)
    }

}