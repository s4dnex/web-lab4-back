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
    private int currentLevel;
    private int maxLevel;
    private int costNext;
}
