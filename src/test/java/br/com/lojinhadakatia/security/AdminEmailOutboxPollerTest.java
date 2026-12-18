package br.com.lojinhadakatia.security;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class AdminEmailOutboxPollerTest {
    @Test
    void unconfiguredMailDoesNotEnterTheTransactionalDeliveryMethod() {
        var outbox = mock(AdminEmailOutboxService.class);
        when(outbox.configured()).thenReturn(false);

        new AdminEmailOutboxPoller(outbox).poll();

        verify(outbox).configured();
        verify(outbox, never()).deliverPending();
    }

    @Test
    void configuredMailStillReachesTheTransactionalDeliveryMethod() {
        var outbox = mock(AdminEmailOutboxService.class);
        when(outbox.configured()).thenReturn(true);

        new AdminEmailOutboxPoller(outbox).poll();

        var order = inOrder(outbox);
        order.verify(outbox).configured();
        order.verify(outbox).deliverPending();
        order.verifyNoMoreInteractions();
    }
}
