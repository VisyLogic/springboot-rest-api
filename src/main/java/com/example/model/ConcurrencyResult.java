package com.example.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Result wrapper for a concurrency demonstration operation")
public class ConcurrencyResult {

    @Schema(description = "The concurrency API called", example = "AtomicInteger.incrementAndGet()")
    private String operation;

    @Schema(description = "Return value of the operation")
    private Object result;

    @Schema(description = "Thread that executed this call", example = "http-nio-8080-exec-3")
    private String threadName;

    @Schema(description = "Epoch millis when the operation ran")
    private long timestampMs;

    @Schema(description = "Plain-English explanation of what happened internally")
    private String explanation;
}