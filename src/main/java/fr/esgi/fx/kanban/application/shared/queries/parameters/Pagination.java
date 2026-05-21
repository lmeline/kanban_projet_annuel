package fr.esgi.fx.kanban.application.shared.queries.parameters;

import fr.esgi.fx.kanban.application.shared.queries.exceptions.QueryParameterException;

public record Pagination(Integer page, Integer size) {
    public static final int MAX_SIZE = 100;

    public Pagination {
        page = page != null ? page : 1;
        size = size != null ? size : 4;

        if (page < 1) {
            throw new QueryParameterException("le paramètre `page` doit être supérieur ou égal à 1");
        }
        if (size < 1) {
            throw new QueryParameterException("le paramètre `size` doit être supérieur ou égal à 1");
        }
        if (size > MAX_SIZE) {
            throw new QueryParameterException("le paramètre `size` ne peut pas dépasser " + MAX_SIZE);
        }
    }

    public static Pagination create(Integer page, Integer size) {
        return new Pagination(page, size);
    }

    public static Pagination defaultPagination() {
        return new Pagination(1, 4);
    }
}
