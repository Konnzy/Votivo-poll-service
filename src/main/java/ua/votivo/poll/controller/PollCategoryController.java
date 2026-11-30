package ua.votivo.poll.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ua.votivo.poll.dto.request.CategoryRequest;
import ua.votivo.poll.dto.response.CategoryResponse;
import ua.votivo.poll.service.PollCategoryService;

@RestController
@RequestMapping("/api/v1/poll-categories")
public class PollCategoryController {
    private final PollCategoryService service;

    public PollCategoryController(PollCategoryService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest request) {
        var category = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/poll-categories/" + category.id())).body(category);
    }

    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public List<CategoryResponse> createBatch(@Valid @RequestBody CategoryRequest.Batch request) {
        return service.createBatch(request.categories());
    }

    @GetMapping
    public List<CategoryResponse> search(@RequestParam(defaultValue = "") @Size(max = 120) String name) {
        return service.findByName(name);
    }

    @GetMapping("/empty")
    public List<CategoryResponse> emptyCategories() {
        return service.findEmpty();
    }

    @GetMapping("/by-poll/{pollId}")
    public CategoryResponse byPoll(@PathVariable UUID pollId) {
        return service.findForPoll(pollId);
    }

    @PutMapping("/{id}/polls/{pollId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignPoll(@PathVariable @Positive long id, @PathVariable UUID pollId) {
        service.assignPoll(id, pollId);
    }

    @GetMapping("/{id}")
    public CategoryResponse get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable @Positive long id, @Valid @RequestBody CategoryRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        service.delete(id);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail constraintConflict() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Category conflicts with existing data");
    }
}
