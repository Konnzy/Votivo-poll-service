package ua.votivo.poll.service;

import java.util.List;
import ua.votivo.poll.dto.request.CategoryRequest;
import ua.votivo.poll.dto.response.CategoryResponse;

public interface PollCategoryService {
    CategoryResponse create(CategoryRequest request);
    List<CategoryResponse> createBatch(List<CategoryRequest> requests);
    CategoryResponse get(long id);
    List<CategoryResponse> findByName(String name);
    CategoryResponse update(long id, CategoryRequest request);
    void delete(long id);
}
