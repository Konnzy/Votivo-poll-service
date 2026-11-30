package ua.votivo.poll.repository.category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ua.votivo.poll.model.PollCategory;

public interface PollCategoryRepository extends JpaRepository<PollCategory, Long> {
    Optional<PollCategory> findByOwnerIdAndId(String ownerId, long id);

    List<PollCategory> findByOwnerIdAndNameContainingIgnoreCaseOrderByIdAsc(String ownerId, String name);

    List<PollCategory> findEmptyByOwnerId(String ownerId);

    @Query("""
            select c from PollCategory c join c.polls p
            where c.ownerId = :ownerId and p.ownerId = :ownerId and p.id = :pollId
            """)
    Optional<PollCategory> findForPoll(String ownerId, UUID pollId);
}
