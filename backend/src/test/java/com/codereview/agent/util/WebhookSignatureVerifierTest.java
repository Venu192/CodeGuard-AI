package com.codereview.agent.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WebhookSignatureVerifierTest {

    @Test
    void shouldVerifyValidHmacSignatureAndRejectInvalid() {
        String payload = "{\"action\":\"opened\",\"number\":1}";
        String secret = "my-webhook-secret";
        String validSig = WebhookSignatureVerifier.computeSignature(payload, secret);

        assertTrue(WebhookSignatureVerifier.isValidSignature(payload, validSig, secret));
        assertFalse(WebhookSignatureVerifier.isValidSignature(payload, "sha256=deadbeef", secret));
        assertFalse(WebhookSignatureVerifier.isValidSignature(payload, validSig, "wrong-secret"));
    }
}
