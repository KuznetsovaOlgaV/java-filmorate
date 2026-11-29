package ru.yandex.practicum.filmorate.storage.mapper;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.model.Mpa;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.sql.Date;
import java.util.HashMap;

@Component
public class FilmRowMapper implements RowMapper<Film> {
    @Override
    public Film mapRow(ResultSet rs, int rowNum) throws SQLException {
        Date releaseDate = rs.getDate("release_date");
        Film film = Film.builder()
                .id(rs.getLong("film_id"))
                .name(rs.getString("name"))
                .description(rs.getString("description"))
                .releaseDate(releaseDate != null ? releaseDate.toLocalDate() : null)
                .duration(rs.getInt("duration"))
                .rating(rs.getDouble("rating"))
                .genres(new LinkedHashSet<>())
                .directors(new LinkedHashSet<>())
                .ratings(new HashMap<>())
                .build();

        int mpaId = rs.getInt("mpa_rating_id");
        if (!rs.wasNull()) {
            Mpa mpa = Mpa.builder()
                    .id(mpaId)
                    .name(rs.getString("mpa_name"))
                    .description(rs.getString("mpa_description"))
                    .build();
            film.setMpa(mpa);
        }
        return film;
    }
}
