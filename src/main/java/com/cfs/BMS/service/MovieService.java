package com.cfs.BMS.service;

import com.cfs.BMS.entity.Movie;
import com.cfs.BMS.repository.MovieRepository;
import com.cfs.BMS.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;

    public Movie addMove(Movie movie)
    {
        if(movie.getTitle()==null || movie.getTitle().isBlank())
        {
            throw new RuntimeException("Movie title is required");
        }
        movie.setId(null);   // never let the client choose/overwrite an id
        movie.setTitle(movie.getTitle().trim());
        return movieRepository.save(movie);
    }

    public List<Movie> getAllMovies()
    {
        return movieRepository.findAll();
    }

    public Movie getMovieById(Long id)
    {
        return movieRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Movie not found with id: "+id));
    }

    public List<Movie> searchByTitle(String title){
        return movieRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<Movie> getByGenre(String genre){
        return movieRepository.findByGenre(genre);
    }

    public List<Movie> getByLanguage(String language){
        return movieRepository.findByLanguage(language);
    }

    public Movie updateMovie(Long id, Movie updated)
    {
        Movie movie=getMovieById(id);
        if(updated.getTitle()==null || updated.getTitle().isBlank())
        {
            throw new RuntimeException("Movie title is required");
        }
        movie.setTitle(updated.getTitle().trim());
        movie.setDescription(updated.getDescription());
        movie.setGenre(updated.getGenre());
        movie.setLanguage(updated.getLanguage());
        movie.setDurationMinutes(updated.getDurationMinutes());
        movie.setRating(updated.getRating());
        movie.setReleaseDate(updated.getReleaseDate());
        movie.setPosterUrl(updated.getPosterUrl());
        return movieRepository.save(movie);
    }

    public void deleteMovie(Long id)
    {
        Movie movie=getMovieById(id);
        if(showRepository.existsByMovieId(id))
        {
            throw new RuntimeException("Cannot delete '"+movie.getTitle()+"' because it has shows scheduled");
        }
        movieRepository.delete(movie);
    }
}
