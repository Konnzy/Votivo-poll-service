package ua.votivo.poll.service;

import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonValue;
import jakarta.validation.Validator;
import java.io.StringReader;
import java.util.Comparator;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectReader;
import tools.jackson.databind.json.JsonMapper;
import ua.votivo.poll.dto.request.PollRequest;

@Component
public class PollPatch {
    public enum Format { JSON_PATCH, MERGE_PATCH }

    private final JsonMapper mapper;
    private final ObjectReader reader;
    private final Validator validator;

    public PollPatch(JsonMapper mapper, Validator validator) {
        this.mapper = mapper;
        this.reader = mapper.readerFor(PollRequest.class).with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        this.validator = validator;
    }

    public PollRequest apply(PollRequest current, String document, Format format) {
        var source = readJson(mapper.writeValueAsString(current)).asJsonObject();
        PollRequest updated;
        try {
            var patch = readJson(document);
            var result = switch (format) {
                case JSON_PATCH -> Json.createPatch(patch.asJsonArray()).apply(source);
                case MERGE_PATCH -> Json.createMergePatch(patch).apply(source);
            };
            if (result.getValueType() != JsonValue.ValueType.OBJECT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A patched poll must be a JSON object");
            }
            updated = reader.readValue(result.toString());
        } catch (JsonException | JacksonException | ClassCastException | IllegalArgumentException | NullPointerException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid patch for an editable poll", ex);
        }
        validator.validate(updated).stream()
                // An unchanged deadline can have elapsed since the draft was saved.
                .filter(v -> !v.getPropertyPath().toString().equals("endsAt")
                        || !Objects.equals(current.endsAt(), updated.endsAt()))
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                .min(Comparator.naturalOrder())
                .ifPresent(message -> { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message); });
        return updated;
    }

    private JsonValue readJson(String document) {
        try (var reader = Json.createReader(new StringReader(document))) {
            return reader.readValue();
        }
    }
}
