package sadnex.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileDto {
    private String username;
    private long currentXp;
    private long xpToNextLevel;
    private long level;
    private long skillPoints;
    private long balance;
    private long psycheLevel;
}
