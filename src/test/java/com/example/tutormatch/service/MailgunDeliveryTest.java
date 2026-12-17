package com.example.tutormatch.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class MailgunDeliveryTest {
    @ParameterizedTest
    @CsvSource({"US,api.mailgun.net", "EU,api.eu.mailgun.net"})
    void deliversResetViaMailgunWithoutSmtp(String region, String host) {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var delivery = new MailgunDelivery(builder, "test-key", "mg.example.org", region);
        server.expect(requestTo("https://" + host + "/v3/mg.example.org/messages"))
                .andExpect(header("Authorization", "Basic YXBpOnRlc3Qta2V5"))
                .andExpect(content().string(containsString("no-reply@mg.example.org")))
                .andExpect(content().string(containsString("student@example.org")))
                .andExpect(content().string(containsString("https://example.org/reset-password?token=abc")))
                .andExpect(content().string(containsString("o:tracking")))
                .andRespond(withSuccess());
        new PasswordResetMailer(null, "https://example.org", "no-reply@mg.example.org", delivery)
                .send("student@example.org", "abc");
        server.verify();
    }
}
