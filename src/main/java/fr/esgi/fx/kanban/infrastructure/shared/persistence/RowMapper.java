package fr.esgi.fx.kanban.infrastructure.shared.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;

public abstract class RowMapper {
    protected static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
}
