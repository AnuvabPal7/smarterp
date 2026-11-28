package com.smarterp.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.smarterp.dto.ReportResponse;
import com.smarterp.dto.StockItemResponse;
import com.smarterp.entities.Invoice;
import com.smarterp.repositories.InvoiceRepository;
import com.smarterp.repositories.StockItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private static final String AI_UNAVAILABLE = "AI summary unavailable.";
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final InvoiceRepository invoiceRepository;
    private final StockItemRepository stockItemRepository;

    @Value("${groq.api.key}")
    private String groqApiKey;

    // Change the model with a GROQ_MODEL environment variable (no code change needed
    // the next time Groq retires a model).
    @Value("${groq.model:openai/gpt-oss-120b}")
    private String groqModel;

    @Transactional(readOnly = true)
    public ReportResponse generateReport() throws Exception {
        List<Invoice> allInvoices = invoiceRepository.findAll();

        double totalSales = allInvoices.stream()
                .filter(i -> i.getType() == Invoice.InvoiceType.SALES)
                .mapToDouble(Invoice::getTotalAmount)
                .sum();

        double totalPurchase = allInvoices.stream()
                .filter(i -> i.getType() == Invoice.InvoiceType.PURCHASE)
                .mapToDouble(Invoice::getTotalAmount)
                .sum();

        double totalProfit = totalSales - totalPurchase;

        int totalStockItems = (int) stockItemRepository.count();

        List<StockItemResponse> lowStockItems = stockItemRepository
                .findByQuantityLessThan(10)
                .stream()
                .map(StockItemResponse::from)
                .collect(Collectors.toList());

        int salesCount = (int) allInvoices.stream()
                .filter(i -> i.getType() == Invoice.InvoiceType.SALES)
                .count();

        int purchaseCount = (int) allInvoices.stream()
                .filter(i -> i.getType() == Invoice.InvoiceType.PURCHASE)
                .count();

        String aiSummary = generateAiSummary(totalSales, totalPurchase, totalProfit, totalStockItems, lowStockItems.size());

        return new ReportResponse(
                totalSales,
                totalPurchase,
                totalProfit,
                totalStockItems,
                lowStockItems.size(),
                allInvoices.size(),
                salesCount,
                purchaseCount,
                lowStockItems,
                aiSummary
        );
    }

    /**
     * Asks Groq for a short plain-English summary. If anything goes wrong (model retired,
     * bad key, timeout, rate limit) the report still loads and shows a fallback message.
     */
    private String generateAiSummary(double totalSales, double totalPurchase,
                                     double totalProfit, int totalStockItems, int lowStockCount) {
        String prompt = String.format(
                "You are a business analyst for a small retail business. "
                        + "Analyze this business data and give a brief 3-4 sentence summary in plain English:\n"
                        + "- Total Sales: Rs. %.2f\n"
                        + "- Total Purchases: Rs. %.2f\n"
                        + "- Net Profit/Loss: Rs. %.2f\n"
                        + "- Total Stock Items: %d\n"
                        + "- Low Stock Alerts: %d items\n"
                        + "Give practical business insights and recommendations.",
                totalSales, totalPurchase, totalProfit, totalStockItems, lowStockCount
        );

        try {
            // Build the request with Jackson so quotes and newlines are escaped correctly.
            ObjectNode body = MAPPER.createObjectNode();
            body.put("model", groqModel);
            ArrayNode messages = body.putArray("messages");
            messages.addObject().put("role", "user").put("content", prompt);
            // Reasoning models spend tokens on thinking first, so 200 would cut the answer off.
            body.put("max_completion_tokens", 600);
            if (groqModel.startsWith("openai/gpt-oss")) {
                body.put("reasoning_effort", "low");
                body.put("include_reasoning", false);
            }

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + groqApiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                String errorBody = response.body() == null ? "" : response.body();
                System.err.println("Groq request failed: HTTP " + response.statusCode() + " "
                        + errorBody.substring(0, Math.min(errorBody.length(), 300)));
                return AI_UNAVAILABLE;
            }

            String text = MAPPER.readTree(response.body())
                    .path("choices").path(0).path("message").path("content")
                    .asText("").trim();

            return text.isEmpty() ? AI_UNAVAILABLE : text;
        } catch (Exception e) {
            System.err.println("Groq request error: " + e.getMessage());
            return AI_UNAVAILABLE;
        }
    }
}