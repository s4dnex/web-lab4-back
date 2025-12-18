package sadnex.web.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import sadnex.web.dto.UserProfileDto;
import sadnex.web.entity.User;
import sadnex.web.service.UserService;

@ApplicationScoped
public class UserMapper {
    @Inject
    private UserService userService;

    public UserProfileDto toUserProfileDto(User user) {
        UserProfileDto userProfile = new UserProfileDto();
        userProfile.setUsername(user.getUsername());
        userProfile.setBalance(user.getUserStats().getBalance());
        userProfile.setSkillPoints(user.getUserStats().getSkillPoints());
        long currentLevel = user.getUserStats().getLevel();
        userProfile.setLevel(currentLevel);
        userProfile.setCurrentXp(
                user.getUserStats().getTotalXp() - userService.getXpStartForCurrentLevel(currentLevel)
        );
        userProfile.setXpToNextLevel(
                userService.getXpThresholdForNextLevel(currentLevel) - userService.getXpStartForCurrentLevel(currentLevel)
        );
        return userProfile;
    }
}
