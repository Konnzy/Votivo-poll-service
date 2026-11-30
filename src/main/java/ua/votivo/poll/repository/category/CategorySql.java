package ua.votivo.poll.repository.category;

import org.springframework.jdbc.core.RowMapper;
import ua.votivo.poll.dto.response.CategoryResponse;

final class CategorySql {
    static final String INSERT = "insert into poll_categories (owner_id, name) values (?, ?)";
    static final String FIND = "select id, name from poll_categories where owner_id = ? and id = ?";
    static final String SEARCH = """
            select id, name from poll_categories
            where owner_id = ? and position(lower(?) in lower(name)) > 0
            order by id
            """;
    static final String UPDATE = "update poll_categories set name = ? where owner_id = ? and id = ?";
    static final String DELETE = "delete from poll_categories where owner_id = ? and id = ?";
    static final RowMapper<CategoryResponse> ROW = (rs, row) ->
            new CategoryResponse(rs.getLong("id"), rs.getString("name"));

    private CategorySql() { }
}
