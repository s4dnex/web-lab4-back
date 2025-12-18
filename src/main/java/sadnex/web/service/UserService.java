package sadnex.web.service;


import sadnex.web.entity.UserStats;

public interface UserService {
    public void grantHitReward(UserStats stats);

    public long getXpThresholdForNextLevel(long currentLevel);

    public long getXpStartForCurrentLevel(long currentLevel);
}
