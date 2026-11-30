package ua.votivo.poll.repository.category;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;
import ua.votivo.poll.dto.response.CategoryResponse;

@Repository
@ConditionalOnProperty(name = "app.categories.persistence", havingValue = "jdbc-client")
public class JdbcClientPollCategoryDao implements PollCategoryDao {
    private final JdbcClient jdbc;

    public JdbcClientPollCategoryDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long create(String ownerId, String name) {
        var keys = new GeneratedKeyHolder();
        jdbc.sql(CategorySql.INSERT).params(ownerId, name).update(keys, "id");
        return Objects.requireNonNull(keys.getKey(), "Category INSERT returned no ID").longValue();
    }

    @Override
    public Optional<CategoryResponse> find(String ownerId, long id) {
        return jdbc.sql(CategorySql.FIND).params(ownerId, id).query(CategorySql.ROW).optional();
    }

    @Override
    public List<CategoryResponse> findByName(String ownerId, String name) {
        return jdbc.sql(CategorySql.SEARCH).param(ownerId).param(name).query(CategorySql.ROW).list();
    }

    @Override
    public boolean update(String ownerId, long id, String name) {
        return jdbc.sql(CategorySql.UPDATE).params(name, ownerId, id).update() == 1;
    }

    @Override
    public boolean delete(String ownerId, long id) {
        return jdbc.sql(CategorySql.DELETE).params(ownerId, id).update() == 1;
    }
}
