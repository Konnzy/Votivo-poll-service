package ua.votivo.poll.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ua.votivo.poll.dto.request.CategoryRequest;
import ua.votivo.poll.dto.response.CategoryResponse;
import ua.votivo.poll.exception.PollNotFoundException;
import ua.votivo.poll.repository.PollRepository;
import ua.votivo.poll.repository.category.PollCategoryDao;
import ua.votivo.poll.repository.category.PollCategoryRepository;
import ua.votivo.poll.security.CurrentUserProvider;

@Service
@PreAuthorize("hasRole('USER') and !hasRole('ADMIN')")
@Transactional(readOnly = true)
public class PollCategoryServiceImpl implements PollCategoryService {
    private final PollCategoryDao categories;
    private final CurrentUserProvider users;
    private final PollOwnerLifecycleService lifecycle;
    private final PollCategoryRepository jpaCategories;
    private final PollRepository polls;
    private final PollValidationService validation;

    public PollCategoryServiceImpl(PollCategoryDao categories, CurrentUserProvider users,
                                   PollOwnerLifecycleService lifecycle, PollCategoryRepository jpaCategories,
                                   PollRepository polls, PollValidationService validation) {
        this.categories = categories;
        this.users = users;
        this.lifecycle = lifecycle;
        this.jpaCategories = jpaCategories;
        this.polls = polls;
        this.validation = validation;
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        return insert(activeOwner(), request);
    }

    @Override
    @Transactional
    public List<CategoryResponse> createBatch(List<CategoryRequest> requests) {
        String ownerId = activeOwner();
        var result = new ArrayList<CategoryResponse>(requests.size());
        for (var request : requests) {
            result.add(insert(ownerId, request));
        }
        return result;
    }

    @Override
    public CategoryResponse get(long id) {
        return categories.find(users.require().id(), id).orElseThrow(this::notFound);
    }

    @Override
    public List<CategoryResponse> findByName(String name) {
        return categories.findByName(users.require().id(), name.strip());
    }

    @Override
    public List<CategoryResponse> findEmpty() {
        return jpaCategories.findEmptyByOwnerId(users.require().id()).stream()
                .map(category -> new CategoryResponse(category.getId(), category.getName())).toList();
    }

    @Override
    public CategoryResponse findForPoll(UUID pollId) {
        var category = jpaCategories.findForPoll(users.require().id(), pollId).orElseThrow(this::notFound);
        return new CategoryResponse(category.getId(), category.getName());
    }

    @Override
    @Transactional
    public void assignPoll(long id, UUID pollId) {
        String ownerId = activeOwner();
        var category = jpaCategories.findByOwnerIdAndId(ownerId, id).orElseThrow(this::notFound);
        var poll = polls.findById(pollId)
                .filter(candidate -> candidate.getOwnerId().equals(ownerId))
                .orElseThrow(PollNotFoundException::new);
        validation.requireEditable(poll);
        poll.assignCategory(category);
    }

    @Override
    @Transactional
    public CategoryResponse update(long id, CategoryRequest request) {
        String name = request.name().strip();
        if (!categories.update(activeOwner(), id, name)) throw notFound();
        return new CategoryResponse(id, name);
    }

    @Override
    @Transactional
    public void delete(long id) {
        if (!categories.delete(activeOwner(), id)) throw notFound();
    }

    private CategoryResponse insert(String ownerId, CategoryRequest request) {
        String name = request.name().strip();
        return new CategoryResponse(categories.create(ownerId, name), name);
    }

    private String activeOwner() {
        String ownerId = users.require().id();
        lifecycle.requireActiveOwner(ownerId);
        return ownerId;
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Poll category not found");
    }
}
