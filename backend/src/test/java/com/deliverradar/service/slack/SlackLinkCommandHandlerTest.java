package com.deliverradar.service.slack;

import com.deliverradar.config.InternalEmailDomains;
import com.deliverradar.domain.client.AppUser;
import com.deliverradar.domain.slack.SlackMagicLink;
import com.deliverradar.integration.slack.SlackService;
import com.deliverradar.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SlackLinkCommandHandlerTest {

    MagicLinkService links;
    AppUserRepository users;
    SlackService slack;
    SlackLinkCommandHandler handler;

    @BeforeEach
    void setUp() {
        links = mock(MagicLinkService.class);
        users = mock(AppUserRepository.class);
        slack = mock(SlackService.class);
        handler = new SlackLinkCommandHandler(links, users, slack,
            new InternalEmailDomains(""), "https://deliverradar.local/");
    }

    private static SlackMagicLink fakeLink() {
        SlackMagicLink l = new SlackMagicLink();
        l.setToken("tok-abc");
        l.setSlackUserId("U1");
        l.setEmail("pjm@deliverradar.io");
        l.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        return l;
    }

    @Test
    void issues_link_and_dms_url_for_known_email() {
        when(users.findByEmail("pjm@deliverradar.io")).thenReturn(Optional.of(new AppUser()));
        when(links.issue("U1", "pjm@deliverradar.io")).thenReturn(fakeLink());

        handler.handle("U1", "pjm@deliverradar.io");

        ArgumentCaptor<String> msg = ArgumentCaptor.forClass(String.class);
        verify(slack).sendDm(eq("U1"), msg.capture());
        assertThat(msg.getValue()).contains("https://deliverradar.local/slack/link?token=tok-abc", "15 minutes");
    }

    @Test
    void rejects_malformed_email_with_usage_hint() {
        handler.handle("U1", "not-an-email");
        verify(slack).sendDm(eq("U1"), contains("/deliverradar-link you@example.com"));
        verifyNoInteractions(links);
    }

    @Test
    void usage_hint_derives_example_from_first_configured_domain() {
        handler = new SlackLinkCommandHandler(links, users, slack,
            new InternalEmailDomains("acme.io, other.io"), "https://deliverradar.local/");
        handler.handle("U1", "not-an-email");
        verify(slack).sendDm(eq("U1"), contains("/deliverradar-link your.name@acme.io"));
        verifyNoInteractions(links);
    }

    @Test
    void rejects_non_internal_domain_when_domains_configured() {
        handler = new SlackLinkCommandHandler(links, users, slack,
            new InternalEmailDomains("acme.io"), "https://deliverradar.local/");
        handler.handle("U1", "pjm@elsewhere.io");
        verify(slack).sendDm(eq("U1"), contains("company email"));
        verifyNoInteractions(links);
    }

    @Test
    void allows_configured_internal_domain() {
        handler = new SlackLinkCommandHandler(links, users, slack,
            new InternalEmailDomains("deliverradar.io"), "https://deliverradar.local/");
        when(users.findByEmail("pjm@deliverradar.io")).thenReturn(Optional.of(new AppUser()));
        when(links.issue("U1", "pjm@deliverradar.io")).thenReturn(fakeLink());
        handler.handle("U1", "pjm@deliverradar.io");
        verify(slack).sendDm(eq("U1"), contains("token=tok-abc"));
    }

    @Test
    void unknown_email_returns_generic_response_without_issuing_link() {
        when(users.findByEmail("nope@deliverradar.io")).thenReturn(Optional.empty());
        handler.handle("U1", "nope@deliverradar.io");
        verify(slack).sendDm(eq("U1"), contains("If `nope@deliverradar.io`"));
        verifyNoInteractions(links);
    }

    @Test
    void trims_and_lowercases_email_input() {
        when(users.findByEmail("pjm@deliverradar.io")).thenReturn(Optional.of(new AppUser()));
        when(links.issue("U1", "pjm@deliverradar.io")).thenReturn(fakeLink());
        handler.handle("U1", "  PJM@deliverradar.IO  ");
        verify(links).issue("U1", "pjm@deliverradar.io");
    }
}
