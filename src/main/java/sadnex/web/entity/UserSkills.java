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

@Entity
@Table(name = "user_skills")
@Data
public class UserSkills {
    @Id
    @Column(name = "user_id")
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    @ToString.Exclude
    private User user;

    // Echo Protocol (multi-shot)
    @NotNull
    @Column(name = "echo_protocol_lvl")
    @Min(0)
    @Max(3)
    private int echoProtocolLevel;

    // Data Mine (more XP)
    @NotNull
    @Column(name = "data_mine_lvl")
    @Min(0)
    @Max(3)
    private int dataMineLevel;

    // Reality Glitch (luck)
    @NotNull
    @Column(name = "reality_glitch_lvl")
    @Min(0)
    @Max(3)
    private int realityGlitchLevel;

    // Daemon: Ghost (auto-clicker)
    @NotNull
    @Column(name = "daemon_ghost_lvl")
    @Min(0)
    @Max(3)
    private int daemonGhostLevel;
}