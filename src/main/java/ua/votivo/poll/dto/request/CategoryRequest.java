package ua.votivo.poll.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CategoryRequest(@NotBlank @Size(max = 120) String name) {
    public record Batch(@NotNull @Size(min = 2, max = 20) List<@NotNull @Valid CategoryRequest> categories) { }
}
