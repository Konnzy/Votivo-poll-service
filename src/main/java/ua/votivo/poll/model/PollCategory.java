package ua.votivo.poll.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "poll_categories")
@NamedQuery(name = "PollCategory.findEmptyByOwnerId", query = """
        select c from PollCategory c
        where c.ownerId = :ownerId and c.polls is empty
        order by c.id
        """)
public class PollCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String ownerId;

    @Column(nullable = false, length = 120)
    private String name;

    @OneToMany(mappedBy = "category")
    private List<Poll> polls = new ArrayList<>();

    protected PollCategory() { }

    public PollCategory(String ownerId, String name) {
        this.ownerId = ownerId;
        this.name = name;
    }

    public Long getId() { return id; }

    public String getName() { return name; }

    public void rename(String name) { this.name = name; }
}
