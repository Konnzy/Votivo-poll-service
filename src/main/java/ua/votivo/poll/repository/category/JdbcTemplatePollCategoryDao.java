package ua.votivo.poll.repository.category;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import ua.votivo.poll.dto.response.CategoryResponse;

@Repository
@ConditionalOnProperty(name = "app.categories.persistence", havingValue = "jdbc-template", matchIfMissing = true)
public class JdbcTemplatePollCategoryDao implements PollCategoryDao {
    private final JdbcTemplate jdbc;

    public JdbcTemplatePollCategoryDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long create(String ownerId, String name) {
        var keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement(CategorySql.INSERT, new String[]{"id"});
            statement.setString(1, ownerId);
            statement.setString(2, name);
            return statement;
        }, keys);
        return Objects.requireNonNull(keys.getKey(), "Category INSERT returned no ID").longValue();
    }

    @Override
    public Optional<CategoryResponse> find(String ownerId, long id) {
        return jdbc.query(CategorySql.FIND, CategorySql.ROW, ownerId, id).stream().findFirst();
    }

    @Override
    public List<CategoryResponse> findByName(String ownerId, String name) {
        return jdbc.query(CategorySql.SEARCH, CategorySql.ROW, ownerId, name);
    }

    @Override
    public boolean update(String ownerId, long id, String name) {
        return jdbc.update(CategorySql.UPDATE, name, ownerId, id) == 1;
    }

    @Override
    public boolean delete(String ownerId, long id) {
        return jdbc.update(CategorySql.DELETE, ownerId, id) == 1;
    }
}
