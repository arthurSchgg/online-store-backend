package br.com.lojinhadakatia.security;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AdminEmailOutboxPoller {
    private final AdminEmailOutboxService outbox;

    public AdminEmailOutboxPoller(AdminEmailOutboxService outbox) {
        this.outbox = outbox;
    }

    @Scheduled(fixedDelayString = "${app.security.email-outbox-poll-ms:30000}")
    public void poll() {
        // Check before calling the transactional Spring bean: opening a JPA transaction
        // can borrow a connection even if the delivery method would immediately return.
        if (outbox.configured()) {
            outbox.deliverPending();
        }
    }
}
