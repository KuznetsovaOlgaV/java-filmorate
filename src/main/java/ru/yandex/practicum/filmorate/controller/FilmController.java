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
                        @RequestParam(required = false, defaultValue = "10") String rate) {
        filmService.addRating(id, userId, parseRating(rate));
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

    private int parseRating(String rawRating) {
        try {
            return Integer.parseInt(rawRating);
        } catch (NumberFormatException e) {
            throw new ValidationException("Оценка должна быть целым числом от 1 до 10");
        }
    }

}