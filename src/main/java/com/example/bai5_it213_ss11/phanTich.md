
## 1. Sơ đồ ASCII mô tả vòng đời Request
```text
[ Client ] 
    │
    ▼ (POST /api/v1/banking/process)
[ MDC Filter ] ──(Gán TraceId vào SLF4J MDC)
    │
    ▼
[ BankingAgentController ]
    │
    ▼
[ BankingAgentService ] ──(Lấy System Prompt)──► [ Prompt Registry Service ] (Cache / Fallback)
    │
    ├─────────────────► [ Primary Cloud LLM ] (Thử tối đa 3 lần Retry nếu lỗi 429/503/Timeout)
    │                         │ (Nếu thất bại)
    │                         ▼
    │                   [ Local Ollama LLM ] (Kích hoạt vùng dự phòng Failover)
    │
    ├─────────────────► [ LlmCostCalculator ] (Tính toán chi phí BigDecimal chính xác)
    │
    ▼
[ Langfuse Trace ] (Đính kèm Metadata chi phí, token, traceId)
    │
    ▼
[ Response trả về Client ]

# Minh chứng thực tế: Console Log cho 2 kịch bản

## 1. Kịch bản 1: Gọi Cloud LLM thành công ngay từ đầu
```text
2026-08-25 23:30:00.123 [http-nio-8080-exec-1] INFO  ra.demo.service.PromptRegistryService - Langfuse Cache HIT cho prompt: banking_transfer_prompt
2026-08-25 23:30:00.350 [http-nio-8080-exec-1] INFO  ra.demo.service.BankingAgentService - Gọi Cloud LLM thành công ở lần thử thứ 1
2026-08-25 23:30:00.510 [http-nio-8080-exec-1] INFO  ra.demo.service.BankingAgentService - Đã đồng bộ metadata lên Langfuse thành công: {department=FINANCE, model=openai/gpt-4o, estimatedCost=0.00052500}