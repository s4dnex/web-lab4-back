package sadnex.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserSkillsDto {
    private String code;
    private String name;
    private String description;
    private long currentLevel;
    private long maxLevel;
    private long costNext;
}
