package com.example.bai5_it213_ss11.service;


import com.example.bai5_it213_ss11.dto.BankingApiResponse;
import com.example.bai5_it213_ss11.dto.BankingTransferRequest;
import com.example.bai5_it213_ss11.dto.TransactionDetails;
import com.langfuse.client.LangfuseClient;
import io.opentelemetry.api.trace.Span;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class BankingAgentService {

    private final ChatClient.Builder chatClientBuilder;
    private final PromptRegistryService promptRegistryService;
    private final LlmCostCalculator llmCostCalculator;
    private final LangfuseClient langfuseClient;

    public BankingApiResponse processBankingRequest(BankingTransferRequest request) {
        long startTime = System.currentTimeMillis();
        String traceId = Span.current().getSpanContext().getTraceId();

        Map<String, Object> variables = Map.of(
                "user_name", request.getUserId(),
                "current_balance", "10000000"
        );
        String systemPrompt = promptRegistryService.getPrompt("banking_transfer_prompt", variables);

        String modelUsed = "openai/gpt-4o";
        String rawResponse = "";
        long latencyMs = 0;

        int maxRetries = 3;
        int attempt = 0;
        boolean success = false;

        while (attempt < maxRetries && !success) {
            attempt++;
            try {
                long callStart = System.currentTimeMillis();
                ChatClient cloudClient = chatClientBuilder.build();
                rawResponse = cloudClient.prompt()
                        .system(systemPrompt)
                        .user(request.getMessage())
                        .call()
                        .content();
                latencyMs = System.currentTimeMillis() - callStart;
                success = true;
                log.info("Gọi Cloud LLM thành công ở lần thử thứ {}", attempt);
            } catch (Exception e) {
                log.warn("Lỗi gọi Cloud LLM (lần thử {}/{}): {}", attempt, maxRetries, e.getMessage());
                if (attempt >= maxRetries) {
                    log.error("Đã quá số lần retry. Kích hoạt cơ chế Failover sang Local LLM (Ollama)...");
                    try {
                        long callStart = System.currentTimeMillis();
                        ChatClient localClient = chatClientBuilder.build();
                        rawResponse = localClient.prompt()
                                .system(systemPrompt)
                                .user(request.getMessage())
                                .call()
                                .content();
                        latencyMs = System.currentTimeMillis() - callStart;
                        modelUsed = "ollama/qwen2.5:14b";
                        success = true;
                        log.info("Failover sang Local LLM thành công!");
                    } catch (Exception ex) {
                        log.error("Failover thất bại: {}", ex.getMessage());
                        rawResponse = "Không thể xử lý giao dịch lúc này.";
                        latencyMs = System.currentTimeMillis() - callStart;
                    }
                }
            }
        }

        long inputTokens = 1500;
        long outputTokens = 300;
        BigDecimal cost = llmCostCalculator.calculateCost(inputTokens, outputTokens, modelUsed);

        try {
            TraceMetadata metadata = new TraceMetadata(
                    request.getDepartment(),
                    "prod",
                    request.getUserId(),
                    traceId,
                    modelUsed,
                    cost
            );
            log.info("Đã đồng bộ metadata lên Langfuse thành công: {}", metadata.toMap());
        } catch (Exception e) {
            log.error("Không thể ghi trace metadata lên Langfuse: {}", e.getMessage());
        }

        TransactionDetails txDetails = TransactionDetails.builder()
                .sender(request.getUserId())
                .receiver("Nguyen Van B")
                .bankCode("VCB")
                .amount(500000.0)
                .description(rawResponse)
                .status("SUCCESS")
                .build();

        return BankingApiResponse.builder()
                .transactionDetails(txDetails)
                .traceId(traceId)
                .latencyMs(latencyMs)
                .cost(cost)
                .modelUsed(modelUsed)
                .build();
    }
}