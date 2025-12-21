package com.example.test_lab_week_12

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.test_lab_week_12.model.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Calendar

class MovieViewModel(private val movieRepository: MovieRepository) : ViewModel() {
    init {
        fetchPopularMovies()
    }

    private val _popularMovies = MutableStateFlow(emptyList<Movie>())
    val popularMovies: StateFlow<List<Movie>> = _popularMovies.asStateFlow()

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error.asStateFlow()

    private fun fetchPopularMovies() {
        viewModelScope.launch(Dispatchers.IO) {
            movieRepository.fetchMovies()
                .map { movies -> filterAndSortMovies(movies) }
                .catch { exception ->
                    _error.value = "An exception occurred: ${exception.message}"
                }
                .collect { filteredMovies ->
                    _popularMovies.value = filteredMovies
                }
        }
    }

    private fun filterAndSortMovies(movies: List<Movie>): List<Movie> {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR).toString()

        return movies
            .filter { movie ->
                movie.releaseDate?.startsWith(currentYear) == true
            }
            .sortedByDescending { it.popularity }
    }
}