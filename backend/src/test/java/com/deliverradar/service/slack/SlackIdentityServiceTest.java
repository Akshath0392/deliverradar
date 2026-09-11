package com.deliverradar.service.slack;

import com.deliverradar.domain.client.AppUser;
import com.deliverradar.repository.AppUserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SlackIdentityServiceTest {

    @Test
    void resolves_deliverradar_user_by_slack_user_id() {
        AppUserRepository repo = mock(AppUserRepository.class);
        AppUser u = new AppUser();
        u.setEmail("pjm@deliverradar.io");
        u.setSlackUserId("U99");
        when(repo.findBySlackUserId("U99")).thenReturn(Optional.of(u));

        SlackIdentityService svc = new SlackIdentityService(repo);
        assertThat(svc.resolveDeliverRadarUser("U99")).isPresent().get().extracting(AppUser::getEmail).isEqualTo("pjm@deliverradar.io");
    }

    @Test
    void returns_empty_for_unknown_or_blank_slack_id() {
        AppUserRepository repo = mock(AppUserRepository.class);
        when(repo.findBySlackUserId("Uxx")).thenReturn(Optional.empty());
        SlackIdentityService svc = new SlackIdentityService(repo);
        assertThat(svc.resolveDeliverRadarUser("Uxx")).isEmpty();
        assertThat(svc.resolveDeliverRadarUser(null)).isEmpty();
        assertThat(svc.resolveDeliverRadarUser("")).isEmpty();
        verify(repo, never()).findBySlackUserId(null);
        verify(repo, never()).findBySlackUserId("");
    }
}
