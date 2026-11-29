package ru.yandex.practicum.filmorate.storage.mapper;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.filmorate.model.Event;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;


@Component
public class EventRowMapper implements RowMapper<Event> {
    @Override
    public Event mapRow(ResultSet rs, int rowNum) throws SQLException {
        Timestamp ts = rs.getTimestamp("timestamp");
        return Event.builder()
                .eventId(rs.getLong("event_id"))
                .userId(rs.getLong("user_id"))
                .eventType(rs.getString("event_type"))
                .operation(rs.getString("operation"))
                .timestamp(rs.getTimestamp("timestamp").getTime())
                .entityId(getEntityId(rs))
                .build();
    }

    private Long getEntityId(ResultSet rs) throws SQLException {
        Long id = rs.getObject("entity_user_id", Long.class);
        if (id != null) {
            return id;
        }
        id = rs.getObject("entity_film_id", Long.class);
        if (id != null) {
            return id;
        }
        return rs.getObject("entity_review_id", Long.class);
    }
}

