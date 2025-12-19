package sadnex.web.service;

import sadnex.web.entity.User;

public interface SkillService {
    public int getCostForNextLevel(int currentLevel);

    public User upgradeSkill(String username, String skillCode);
}
