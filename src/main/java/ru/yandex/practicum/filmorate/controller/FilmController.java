package ru.yandex.practicum.filmorate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.service.FilmService;
import ru.yandex.practicum.filmorate.exception.ValidationException;

import java.util.List;

@RestController
@RequestMapping("/films")
@RequiredArgsConstructor
public class FilmController {
    private final FilmService filmService;

    @GetMapping
    public List<Film> getAll() {
        return filmService.getAll();
    }

    @GetMapping("/{id}")
    public Film getById(@PathVariable Long id) {
        return filmService.getById(id);
    }

    @PostMapping
    public Film create(@Valid @RequestBody Film film) {
        return filmService.create(film);
    }

    @PutMapping
    public Film update(@Valid @RequestBody Film film) {
        return filmService.update(film);
    }

    @PutMapping("/{id}/like/{userId}")
    public void addLike(@PathVariable Long id,
                        @PathVariable Long userId,
                        @RequestParam(required = false) String rate,
                        @RequestParam(required = false) String mark,
                        @RequestParam(required = false) String rating) {
        String rawRating = resolveRawRating(rate, mark, rating);
        filmService.addRating(id, userId, parseRating(rawRating));
    }

    @DeleteMapping("/{id}/like/{userId}")
    public void removeLike(@PathVariable Long id, @PathVariable Long userId) {
        filmService.removeRating(id, userId);
    }

    @GetMapping("/popular")
    public List<Film> getPopular(
            @RequestParam(defaultValue = "10") Integer count,
            @RequestParam(required = false) Integer genreId,
            @RequestParam(required = false) Integer year) {
        return filmService.getPopular(count, genreId, year);
    }

    @GetMapping("/director/{directorId}")
    public List<Film> getDirectorFilms(@PathVariable Long directorId,
                                       @RequestParam(defaultValue = "likes") String sortBy) {
        return filmService.getDirectorFilms(directorId, sortBy);
    }

    @DeleteMapping("/{filmId}")
    public void deleteFilm(@PathVariable Long filmId) {
        filmService.delete(filmId);
    }

    @GetMapping("/search")
    public List<Film> search(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "title,director") String by) {
        return filmService.search(query, by);
    }

    @GetMapping("/common")
    public List<Film> getCommon(@RequestParam Long userId, @RequestParam Long friendId) {
        return filmService.getCommonFilms(userId, friendId);
    }

    @PutMapping("/{id}/like/{userId}/{mark}")
    public void addLikeWithMark(@PathVariable Long id,
                                @PathVariable Long userId,
                                @PathVariable String mark) {
        filmService.addRating(id, userId, parseRating(mark));
    }

    private String resolveRawRating(String rate, String mark, String rating) {
        if (rate != null && !rate.isBlank()) {
            return rate;
        }
        if (mark != null && !mark.isBlank()) {
            return mark;
        }
        if (rating != null && !rating.isBlank()) {
            return rating;
        }
        return "10";
    }

    private double parseRating(String rawRating) {
        try {
            double rating = Double.parseDouble(rawRating.trim());
            if (Double.isNaN(rating) || Double.isInfinite(rating) || rating < 1.0 || rating > 10.0) {
                throw new ValidationException("Оценка должна быть числом от 1 до 10");
            }
            return rating;
        } catch (NumberFormatException e) {
            throw new ValidationException("Оценка должна быть числом от 1 до 10");
        }
    }

}