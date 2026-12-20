package com.example.InvoiceVerify.service;
import com.example.InvoiceVerify.model.Invoice;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiExtractionService {
    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.model}")
    private String model;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    private static final String PROMPT =
            "You are reading a supplier invoice. Return ONLY JSON with these fields: "
                    + "vendorName, invoiceNumber, invoiceDate, dueDate, currency, "
                    + "lineItems (list of description, quantity, unitPrice, amount), "
                    + "subtotal, tax, total, readable (true or false), notes. "
                    + "Rules: dates as yyyy-MM-dd. Numbers only, no currency symbols. "
                    + "If you cannot read a field, use null. Never guess or invent a value. "
                    + "If the document is blurry or not an invoice, set readable to false "
                    + "and explain in notes.";

    public Invoice extract(byte[] fileBytes, String mimeType) throws Exception {
        String base64 = Base64.getEncoder().encodeToString(fileBytes);

        // part 1: the file
        Map<String, Object> inlineData = new HashMap<>();
        inlineData.put("mime_type", mimeType);
        inlineData.put("data", base64);
        Map<String, Object> filePart = new HashMap<>();
        filePart.put("inline_data", inlineData);

        // part 2: our instructions
        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", PROMPT);

        Map<String, Object> content = new HashMap<>();
        content.put("parts", List.of(filePart, textPart));

        Map<String, Object> config = new HashMap<>();
        config.put("responseMimeType", "application/json");
        config.put("temperature", 0);

        Map<String, Object> body = new HashMap<>();
        body.put("contents", List.of(content));
        body.put("generationConfig", config);

        String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent?key=" + apiKey;

        String response = restTemplate.postForObject(url, body, String.class);

        // dig the text out of Gemini's reply
        JsonNode root = mapper.readTree(response);
        String text = root.path("candidates").get(0)
                .path("content").path("parts").get(0)
                .path("text").asText();

        // remove ```json fences if the model added them
        text = text.replace("```json", "").replace("```", "").trim();

        return mapper.readValue(text, Invoice.class);
    }

}
