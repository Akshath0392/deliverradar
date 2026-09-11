package com.deliverradar.service.slack;

import com.deliverradar.domain.client.AppUser;
import com.deliverradar.repository.AppUserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Looks up the DeliverRadar AppUser bound to a Slack user_id.
 * Binding is established via /deliverradar-link → MagicLinkService.consume().
 */
@Service
public class SlackIdentityService {

    private final AppUserRepository users;

    public SlackIdentityService(AppUserRepository users) {
        this.users = users;
    }

    public Optional<AppUser> resolveDeliverRadarUser(String slackUserId) {
        if (slackUserId == null || slackUserId.isBlank()) return Optional.empty();
        return users.findBySlackUserId(slackUserId);
    }
}
