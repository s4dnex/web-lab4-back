package sadnex.web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "user_stats")
@Data
public class UserStats {
    @Id
    @Column(name = "user_id")
    private long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    @ToString.Exclude
    private User user;

    @NotNull
    @Column(name = "level")
    private long level;

    @NotNull
    @Column(name = "total_xp")
    private long totalXp;

    @NotNull
    @Column(name = "balance")
    private long balance;

    @NotNull
    @Column(name = "skill_points")
    private long skillPoints;

    @NotNull
    @Column(name = "psyche_level")
    @Min(0)
    @Max(100)
    private long psycheLevel;
}
