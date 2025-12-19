package sadnex.web.service;

import jakarta.enterprise.context.ApplicationScoped;
import sadnex.web.entity.UserStats;

@ApplicationScoped
public class StandardUserService implements UserService {
    private static final long XP_PER_HIT = 15;
    private static final long MONEY_PER_HIT = 10;
    private static final long BASE_XP_REQ = 100;

    public void grantHitReward(UserStats stats, double multiplier) {
        stats.setTotalXp(stats.getTotalXp() + (long) (XP_PER_HIT * multiplier));
        stats.setBalance(stats.getBalance() + MONEY_PER_HIT);

        while (stats.getTotalXp() >= getXpThresholdForNextLevel(stats.getLevel())) {
            levelUp(stats);
        }
    }

    private void levelUp(UserStats stats) {
        stats.setLevel(stats.getLevel() + 1);
        stats.setSkillPoints(stats.getSkillPoints() + 1);
        stats.setBalance(stats.getBalance() + 500);
    }

    public long getXpThresholdForNextLevel(long currentLevel) {
        return (long) (BASE_XP_REQ * (currentLevel * (currentLevel + 1)) / 2.0);
    }

    public long getXpStartForCurrentLevel(long currentLevel) {
        if (currentLevel <= 1) return 0;
        return getXpThresholdForNextLevel(currentLevel - 1);
    }
}
