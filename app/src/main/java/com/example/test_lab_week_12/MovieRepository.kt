package com.example.test_lab_week_12

import com.example.test_lab_week_12.api.MovieService
import com.example.test_lab_week_12.model.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.util.Calendar

class MovieRepository(private val movieService: MovieService) {
    private val apiKey = "d6ad53778ab201308fde910a4c339adf"

    fun fetchMovies(): Flow<List<Movie>> {
        return flow {
            val currentYear = Calendar.getInstance().get(Calendar.YEAR).toString()

            val allMovies = movieService.getPopularMovies(apiKey).results

            // Filter movies released in current year and sort by popularity descending
            val filteredMovies = allMovies
                .filter { movie ->
                    movie.releaseDate?.startsWith(currentYear) == true
                }
                .sortedByDescending { it.popularity }

            emit(filteredMovies)
        }.flowOn(Dispatchers.IO)
    }
}