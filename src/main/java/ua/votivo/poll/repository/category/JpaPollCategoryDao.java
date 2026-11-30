package ua.votivo.poll.repository.category;

import java.util.List;
import java.util.Optional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import ua.votivo.poll.dto.response.CategoryResponse;
import ua.votivo.poll.model.PollCategory;

@Repository
@ConditionalOnProperty(name = "app.categories.persistence", havingValue = "jpa", matchIfMissing = true)
public class JpaPollCategoryDao implements PollCategoryDao {
    private final PollCategoryRepository repository;

    public JpaPollCategoryDao(PollCategoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public long create(String ownerId, String name) {
        return repository.saveAndFlush(new PollCategory(ownerId, name)).getId();
    }

    @Override
    public Optional<CategoryResponse> find(String ownerId, long id) {
        return repository.findByOwnerIdAndId(ownerId, id).map(this::response);
    }

    @Override
    public List<CategoryResponse> findByName(String ownerId, String name) {
        return repository.findByOwnerIdAndNameContainingIgnoreCaseOrderByIdAsc(ownerId, name)
                .stream().map(this::response).toList();
    }

    @Override
    public boolean update(String ownerId, long id, String name) {
        var category = repository.findByOwnerIdAndId(ownerId, id).orElse(null);
        if (category == null) return false;
        category.rename(name);
        repository.flush();
        return true;
    }

    @Override
    public boolean delete(String ownerId, long id) {
        var category = repository.findByOwnerIdAndId(ownerId, id).orElse(null);
        if (category == null) return false;
        repository.delete(category);
        return true;
    }

    private CategoryResponse response(PollCategory category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}
