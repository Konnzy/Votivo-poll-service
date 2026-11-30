package ua.votivo.poll.repository.category;

import java.util.List;
import java.util.Optional;
import ua.votivo.poll.dto.response.CategoryResponse;

public interface PollCategoryDao {
    long create(String ownerId, String name);
    Optional<CategoryResponse> find(String ownerId, long id);
    List<CategoryResponse> findByName(String ownerId, String name);
    boolean update(String ownerId, long id, String name);
    boolean delete(String ownerId, long id);
}
