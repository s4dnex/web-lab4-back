package sadnex.web.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import sadnex.web.dto.UserProfileDto;
import sadnex.web.dto.UserSkillsDto;
import sadnex.web.entity.User;
import sadnex.web.entity.UserSkills;
import sadnex.web.service.SkillService;
import sadnex.web.service.UserService;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class UserMapper {
    @Inject
    private UserService userService;
    @Inject
    private SkillService skillService;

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
        userProfile.setPsycheLevel(user.getUserStats().getPsycheLevel());
        return userProfile;
    }

    public List<UserSkillsDto> toUserSkillsDtos(User user) {
        UserSkills skills = user.getUserSkills();
        List<UserSkillsDto> result = new ArrayList<>();

        result.add(
                new UserSkillsDto(
                        "ECHO",
                        "Echo Protocol",
                        "Overclocks the targeting scanner to fire multiple recursive pings per request.",
                        skills.getEchoProtocolLevel(),
                        3,
                        skillService.getCostForNextLevel(skills.getEchoProtocolLevel()))
        );

        result.add(
                new UserSkillsDto(
                        "MINE",
                        "Data Mine",
                        "Installs a background daemon that leeches additional data packets (XP) from the subnet.",
                        skills.getDataMineLevel(),
                        3,
                        skillService.getCostForNextLevel(skills.getDataMineLevel()))
        );


        result.add(
                new UserSkillsDto(
                        "GLITCH",
                        "Reality Glitch",
                        "Injects noise into the server validation logic, creating a chance to force false-positives on miss.",
                        skills.getRealityGlitchLevel(),
                        3,
                        skillService.getCostForNextLevel(skills.getRealityGlitchLevel()))
        );

        result.add(
                new UserSkillsDto(
                        "GHOST",
                        "Daemon: Ghost",
                        "Deploys an autonomous botnet to ping coordinates automatically while you remain idle.",
                        skills.getDaemonGhostLevel(),
                        3,
                        skillService.getCostForNextLevel(skills.getDaemonGhostLevel()))
        );


        return result;
    }
}
