package com.example.controller;

import com.example.model.BulkOperationResult;
import com.example.model.User;
import com.example.service.AsyncUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/users/bulk")
@Tag(name = "Bulk User Operations", description = "Multi-threaded async bulk operations on users")
public class BulkUserController {

    @Autowired
    private AsyncUserService asyncUserService;

    @PostMapping
    @Operation(
        summary = "Bulk create users",
        description = "Creates multiple users in parallel using a thread pool. Each user is processed on its own thread."
    )
    @ApiResponse(responseCode = "200", description = "Bulk creation result",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = BulkOperationResult.class)))
    public ResponseEntity<BulkOperationResult<User>> bulkCreate(@RequestBody List<User> users) {
        long start = System.currentTimeMillis();

        List<CompletableFuture<User>> futures = users.stream()
                .map(user -> asyncUserService.createUserAsync(user)
                        .exceptionally(ex -> null))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        List<User> succeeded = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        for (int i = 0; i < futures.size(); i++) {
            User result = futures.get(i).join();
            if (result != null) {
                succeeded.add(result);
            } else {
                failed.add("index-" + i);
            }
        }

        BulkOperationResult<User> response = new BulkOperationResult<>(
                succeeded, failed, users.size(),
                succeeded.size(), failed.size(),
                System.currentTimeMillis() - start
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping("/fetch")
    @Operation(
        summary = "Bulk fetch users by IDs",
        description = "Fetches multiple users in parallel. All DB lookups run concurrently on the thread pool."
    )
    @ApiResponse(responseCode = "200", description = "Bulk fetch result",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = BulkOperationResult.class)))
    public ResponseEntity<BulkOperationResult<User>> bulkFetch(
            @Parameter(description = "Comma-separated user IDs", example = "1,2,3")
            @RequestParam List<Long> ids) {

        long start = System.currentTimeMillis();

        List<CompletableFuture<Optional<User>>> futures = ids.stream()
                .map(id -> asyncUserService.getUserByIdAsync(id)
                        .exceptionally(ex -> Optional.empty()))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        List<User> succeeded = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        for (int i = 0; i < ids.size(); i++) {
            Optional<User> result = futures.get(i).join();
            if (result.isPresent()) {
                succeeded.add(result.get());
            } else {
                failed.add(String.valueOf(ids.get(i)));
            }
        }

        BulkOperationResult<User> response = new BulkOperationResult<>(
                succeeded, failed, ids.size(),
                succeeded.size(), failed.size(),
                System.currentTimeMillis() - start
        );
        return ResponseEntity.ok(response);
    }

    @DeleteMapping
    @Operation(
        summary = "Bulk delete users by IDs",
        description = "Deletes multiple users in parallel using the async thread pool."
    )
    @ApiResponse(responseCode = "200", description = "Bulk delete result",
        content = @Content(mediaType = "application/json", schema = @Schema(implementation = BulkOperationResult.class)))
    public ResponseEntity<BulkOperationResult<Long>> bulkDelete(
            @Parameter(description = "List of user IDs to delete")
            @RequestParam List<Long> ids) {

        long start = System.currentTimeMillis();

        List<CompletableFuture<Boolean>> futures = ids.stream()
                .map(id -> asyncUserService.deleteUserAsync(id)
                        .exceptionally(ex -> false))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        List<Long> succeeded = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        for (int i = 0; i < ids.size(); i++) {
            if (Boolean.TRUE.equals(futures.get(i).join())) {
                succeeded.add(ids.get(i));
            } else {
                failed.add(String.valueOf(ids.get(i)));
            }
        }

        BulkOperationResult<Long> response = new BulkOperationResult<>(
                succeeded, failed, ids.size(),
                succeeded.size(), failed.size(),
                System.currentTimeMillis() - start
        );
        return ResponseEntity.ok(response);
    }
}