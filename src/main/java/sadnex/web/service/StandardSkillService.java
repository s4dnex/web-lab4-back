package sadnex.web.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import sadnex.web.entity.User;
import sadnex.web.entity.UserSkills;
import sadnex.web.entity.UserStats;
import sadnex.web.repository.UserStorage;

@ApplicationScoped
public class StandardSkillService implements SkillService {
    @Inject
    private UserStorage userStorage;

    public int getCostForNextLevel(int currentLevel) {
        if (currentLevel >= 3) return 2077;
        return currentLevel + 1;
    }

    @Transactional
    public User upgradeSkill(String username, String skillCode) {
        User user = userStorage.findByUsername(username);
        UserStats stats = user.getUserStats();
        UserSkills skills = user.getUserSkills();

        int currentLvl = 0;
        switch (skillCode) {
            case "ECHO" -> currentLvl = skills.getEchoProtocolLevel();
            case "MINE" -> currentLvl = skills.getDataMineLevel();
            case "GLITCH" -> currentLvl = skills.getRealityGlitchLevel();
            case "GHOST" -> currentLvl = skills.getDaemonGhostLevel();
            default -> throw new IllegalArgumentException("Unknown skill protocol");
        }

        int cost = getCostForNextLevel(currentLvl);

        if (stats.getSkillPoints() < cost) {
            throw new RuntimeException("INSUFFICIENT MEMORY (Skill Points)");
        }

        if (currentLvl >= 3) {
            throw new RuntimeException("PROTOCOL AT MAX CAPACITY");
        }

        stats.setSkillPoints(stats.getSkillPoints() - cost);

        switch (skillCode) {
            case "ECHO" -> skills.setEchoProtocolLevel(currentLvl + 1);
            case "MINE" -> skills.setDataMineLevel(currentLvl + 1);
            case "GLITCH" -> skills.setRealityGlitchLevel(currentLvl + 1);
            case "GHOST" -> skills.setDaemonGhostLevel(currentLvl + 1);
        }

        return user;
    }
}
