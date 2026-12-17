package com.example.tutormatch.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(name = "MAILGUN_API_KEY")
class MailgunDelivery {
    private final RestClient client;
    private final String domain;

    @Autowired
    MailgunDelivery(@Value("${MAILGUN_API_KEY}") String key,
                    @Value("${MAILGUN_DOMAIN}") String domain, @Value("${MAILGUN_REGION:US}") String region) {
        this(builder(), key, domain, region);
    }

    private static RestClient.Builder builder() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        return RestClient.builder().requestFactory(factory);
    }

    MailgunDelivery(RestClient.Builder builder, String key, String domain, String region) {
        this.domain = domain;
        String host = switch (region.toUpperCase(java.util.Locale.ROOT)) {
            case "US" -> "https://api.mailgun.net";
            case "EU" -> "https://api.eu.mailgun.net";
            default -> throw new IllegalArgumentException("MAILGUN_REGION must be US or EU");
        };
        client = builder.baseUrl(host)
                .defaultHeaders(headers -> headers.setBasicAuth("api", key)).build();
    }

    void send(SimpleMailMessage message) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("from", message.getFrom());
        form.add("to", message.getTo()[0]);
        form.add("subject", message.getSubject());
        form.add("text", message.getText());
        form.add("o:tracking", "no");
        client.post().uri("/v3/{domain}/messages", domain)
                .contentType(MediaType.MULTIPART_FORM_DATA).body(form).retrieve().toBodilessEntity();
    }
}
