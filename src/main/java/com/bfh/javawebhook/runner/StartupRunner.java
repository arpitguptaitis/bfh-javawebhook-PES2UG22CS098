package com.bfh.javawebhook.runner;

import com.bfh.javawebhook.dto.GenerateWebhookRequest;
import com.bfh.javawebhook.dto.GenerateWebhookResponse;
import com.bfh.javawebhook.dto.SubmitRequest;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class StartupRunner implements CommandLineRunner {

    private final RestTemplate restTemplate;

    public StartupRunner(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1️⃣ Call API to generate webhook + JWT
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        GenerateWebhookRequest body = new GenerateWebhookRequest(
                "Zenith", // your name
                "PES2UG22CS098", // your regNo
                "pes2ug22cs098@pesu.pes.edu" // your email
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(body, headers);
        ResponseEntity<GenerateWebhookResponse> response =
                restTemplate.exchange(generateUrl, HttpMethod.POST, entity, GenerateWebhookResponse.class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            System.out.println("❌ Failed to generate webhook");
            return;
        }

        String webhook = response.getBody().getWebhook();
        String token = response.getBody().getAccessToken();

        System.out.println("✅ Webhook URL: " + webhook);
        System.out.println("✅ Access Token: " + token.substring(0, 10) + "...");

        // 2️⃣ Prepare your SQL (replace with your real SQL answer later)
        String finalQuery = """
            -- your actual SQL solution for Question 2
            SELECT ...
            FROM ...
            WHERE ...
            GROUP BY ...
            """;


        SubmitRequest submitReq = new SubmitRequest(finalQuery);

        // 3️⃣ Send to webhook using JWT Authorization header
        HttpHeaders submitHeaders = new HttpHeaders();
        submitHeaders.setContentType(MediaType.APPLICATION_JSON);
        submitHeaders.set("Authorization", token);

        HttpEntity<SubmitRequest> submitEntity = new HttpEntity<>(submitReq, submitHeaders);
        ResponseEntity<String> submitResponse = restTemplate.exchange(webhook, HttpMethod.POST, submitEntity, String.class);

        System.out.println("📤 Submission Response: " + submitResponse.getStatusCode());
        System.out.println("Response Body: " + submitResponse.getBody());
    }
}
