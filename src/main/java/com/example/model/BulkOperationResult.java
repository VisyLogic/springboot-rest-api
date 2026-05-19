package com.example.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Result of a bulk async operation")
public class BulkOperationResult<T> {

    @Schema(description = "Successfully processed items")
    private List<T> succeeded;

    @Schema(description = "IDs or inputs that failed processing")
    private List<String> failed;

    @Schema(description = "Total submitted", example = "5")
    private int total;

    @Schema(description = "Number of successes", example = "4")
    private int successCount;

    @Schema(description = "Number of failures", example = "1")
    private int failureCount;

    @Schema(description = "Processing time in milliseconds", example = "120")
    private long processingTimeMs;
}