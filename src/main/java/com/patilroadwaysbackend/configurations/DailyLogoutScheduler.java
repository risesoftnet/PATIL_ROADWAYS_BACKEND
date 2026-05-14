package com.patilroadwaysbackend.configurations;

import com.patilroadwaysbackend.modals.AppUser;
import com.patilroadwaysbackend.repositories.AppUserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DailyLogoutScheduler {

    private final AppUserRepository userRepository;

    public DailyLogoutScheduler(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Scheduled(cron = "0 0 23 * * ?") // Every day at 23:00 (11 PM)
    public void logoutUsersAtNight() {
        List<AppUser> loggedInUsers = userRepository.findByIsLoggedInTrue();
        loggedInUsers.forEach(user -> {
            user.setIsLoggedIn(false);
        });
        userRepository.saveAll(loggedInUsers);

        System.out.println("All logged in users have been logged out at 11 PM.");
    }
}
