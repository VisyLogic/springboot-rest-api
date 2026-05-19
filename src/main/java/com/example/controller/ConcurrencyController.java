package com.example.controller;

import com.example.model.ConcurrencyResult;
import com.example.service.ConcurrencyDemoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/concurrency")
@Tag(name = "Concurrency Demos", description = "Live demonstrations of java.util.concurrent primitives")
public class ConcurrencyController {

    @Autowired
    private ConcurrencyDemoService service;

    // ══════════════════════════════════════════════════════════════
    // 1. AtomicInteger
    // ══════════════════════════════════════════════════════════════

    @PostMapping("/counter/increment")
    @Operation(summary = "[AtomicInteger] Increment counter",
               description = "Calls incrementAndGet() — atomically adds 1 and returns the new value. No lock involved.")
    public ResponseEntity<ConcurrencyResult> increment() {
        return ResponseEntity.ok(service.incrementCounter());
    }

    @GetMapping("/counter")
    @Operation(summary = "[AtomicInteger] Get current counter value",
               description = "Volatile read — always returns the value last written by any thread.")
    public ResponseEntity<ConcurrencyResult> getCounter() {
        return ResponseEntity.ok(service.getCounter());
    }

    @PostMapping("/counter/reset")
    @Operation(summary = "[AtomicInteger] Reset counter to 0",
               description = "Calls getAndSet(0) — atomically replaces the value with 0, returns the old value.")
    public ResponseEntity<ConcurrencyResult> resetCounter() {
        return ResponseEntity.ok(service.resetCounter());
    }

    @PostMapping("/counter/stress-test")
    @Operation(summary = "[AtomicInteger] Stress test — N threads × M increments",
               description = "Spawns N threads each doing M increments concurrently. Proves AtomicInteger always produces the exact expected total.")
    public ResponseEntity<Map<String, Object>> stressTest(
            @Parameter(description = "Number of concurrent threads", example = "10")
            @RequestParam(defaultValue = "10") int threads,
            @Parameter(description = "Increments each thread performs", example = "1000")
            @RequestParam(defaultValue = "1000") int incrementsPerThread) throws InterruptedException {
        return ResponseEntity.ok(service.stressTestCounter(threads, incrementsPerThread));
    }

    // ══════════════════════════════════════════════════════════════
    // 2. AtomicReference
    // ══════════════════════════════════════════════════════════════

    @GetMapping("/active-user")
    @Operation(summary = "[AtomicReference] Get current active user",
               description = "Volatile read of the currently held reference.")
    public ResponseEntity<ConcurrencyResult> getActiveUser() {
        return ResponseEntity.ok(service.getActiveUser());
    }

    @PostMapping("/active-user/swap")
    @Operation(summary = "[AtomicReference] Unconditional swap — getAndSet",
               description = "Atomically replaces the active user reference regardless of the current value.")
    public ResponseEntity<ConcurrencyResult> swapUser(
            @Parameter(description = "New active username", example = "Alice") @RequestParam String username) {
        return ResponseEntity.ok(service.swapActiveUser(username));
    }

    @PostMapping("/active-user/cas")
    @Operation(summary = "[AtomicReference] Conditional swap — compareAndSet",
               description = "Swaps the reference only if it currently equals 'expected'. Demonstrates CAS on a reference type.")
    public ResponseEntity<ConcurrencyResult> casUser(
            @Parameter(description = "Expected current value", example = "none") @RequestParam String expected,
            @Parameter(description = "New value to set if expected matches", example = "Bob") @RequestParam String newUser) {
        return ResponseEntity.ok(service.casActiveUser(expected, newUser));
    }

    @GetMapping("/active-user/history")
    @Operation(summary = "[AtomicReference] Swap history log")
    public ResponseEntity<List<String>> getUserHistory() {
        return ResponseEntity.ok(service.getSwapHistory());
    }

    // ══════════════════════════════════════════════════════════════
    // 3. CAS — seat reservation
    // ══════════════════════════════════════════════════════════════

    @PostMapping("/seat/reserve/{seatId}")
    @Operation(summary = "[CAS] Reserve a seat",
               description = "Uses compareAndSet(0, 1) — atomically claims the seat only if it is free. Exactly one concurrent caller wins.")
    public ResponseEntity<ConcurrencyResult> reserveSeat(
            @Parameter(description = "Seat number 1-6", example = "3") @PathVariable int seatId,
            @Parameter(description = "Passenger name", example = "Alice") @RequestParam String passenger) {
        return ResponseEntity.ok(service.reserveSeat(seatId, passenger));
    }

    @GetMapping("/seat/status")
    @Operation(summary = "[CAS] View all seat statuses")
    public ResponseEntity<Map<Integer, String>> seatStatus() {
        return ResponseEntity.ok(service.getSeatStatus());
    }

    @PostMapping("/seat/reset")
    @Operation(summary = "[CAS] Reset all seats to available")
    public ResponseEntity<String> resetSeats() {
        service.resetSeats();
        return ResponseEntity.ok("All 6 seats reset to available");
    }

    // ══════════════════════════════════════════════════════════════
    // 4. ReentrantLock — bank account transfer
    // ══════════════════════════════════════════════════════════════

    @GetMapping("/account/balances")
    @Operation(summary = "[ReentrantLock] View account balances",
               description = "Returns current balances for Alice, Bob, and Carol.")
    public ResponseEntity<Map<String, Integer>> balances() {
        return ResponseEntity.ok(service.getAccountBalances());
    }

    @PostMapping("/account/transfer")
    @Operation(summary = "[ReentrantLock] Transfer money — blocking lock()",
               description = "Acquires two ReentrantLocks in alphabetical order (deadlock prevention) using lock() — waits until both are available.")
    public ResponseEntity<Map<String, Object>> transfer(
            @Parameter(description = "Source account", example = "Alice") @RequestParam String from,
            @Parameter(description = "Destination account", example = "Bob") @RequestParam String to,
            @Parameter(description = "Amount to transfer", example = "100") @RequestParam int amount) {
        return ResponseEntity.ok(service.transfer(from, to, amount));
    }

    @PostMapping("/account/try-transfer")
    @Operation(summary = "[ReentrantLock] Transfer money — non-blocking tryLock()",
               description = "Uses tryLock() — returns immediately if any account is locked. No blocking, no risk of deadlock.")
    public ResponseEntity<Map<String, Object>> tryTransfer(
            @Parameter(description = "Source account", example = "Alice") @RequestParam String from,
            @Parameter(description = "Destination account", example = "Bob") @RequestParam String to,
            @Parameter(description = "Amount to transfer", example = "50") @RequestParam int amount) {
        return ResponseEntity.ok(service.tryTransfer(from, to, amount));
    }

    // ══════════════════════════════════════════════════════════════
    // 5. ReadWriteLock — leaderboard
    // ══════════════════════════════════════════════════════════════

    @GetMapping("/leaderboard")
    @Operation(summary = "[ReadWriteLock] Read leaderboard — shared ReadLock",
               description = "Acquires a ReadLock. Unlimited concurrent readers allowed. Blocked only when a writer holds the WriteLock.")
    public ResponseEntity<Map<String, Object>> readLeaderboard() {
        return ResponseEntity.ok(service.readLeaderboard());
    }

    @PostMapping("/leaderboard/score")
    @Operation(summary = "[ReadWriteLock] Update player score — exclusive WriteLock",
               description = "Acquires WriteLock — all readers and other writers are blocked until this completes.")
    public ResponseEntity<Map<String, Object>> updateScore(
            @Parameter(description = "Player name (Alice/Bob/Carol or new)", example = "Alice") @RequestParam String player,
            @Parameter(description = "Score delta (positive to add, negative to subtract)", example = "50") @RequestParam int delta) {
        return ResponseEntity.ok(service.updateScore(player, delta));
    }

    // ══════════════════════════════════════════════════════════════
    // 6. StampedLock — optimistic read / inventory
    // ══════════════════════════════════════════════════════════════

    @GetMapping("/inventory")
    @Operation(summary = "[StampedLock] View all inventory")
    public ResponseEntity<Map<String, Integer>> getInventory() {
        return ResponseEntity.ok(service.getInventory());
    }

    @GetMapping("/inventory/{item}")
    @Operation(summary = "[StampedLock] Optimistic read — no lock if no contention",
               description = "Calls tryOptimisticRead() then validate(stamp). Falls back to a full ReadLock if a write invalidated the stamp.")
    public ResponseEntity<Map<String, Object>> readInventory(
            @Parameter(description = "Item name: apples, bananas, or oranges", example = "apples")
            @PathVariable String item) {
        return ResponseEntity.ok(service.optimisticReadInventory(item));
    }

    @PostMapping("/inventory/update")
    @Operation(summary = "[StampedLock] Write inventory — exclusive write stamp",
               description = "Acquires a write stamp via writeLock(). Invalidates all concurrent optimistic reads.")
    public ResponseEntity<Map<String, Object>> updateInventory(
            @Parameter(description = "Item to update", example = "apples") @RequestParam String item,
            @Parameter(description = "Quantity delta (+/-)", example = "-10") @RequestParam int delta) {
        return ResponseEntity.ok(service.updateInventory(item, delta));
    }

    // ══════════════════════════════════════════════════════════════
    // 7. ConcurrentHashMap — session store
    // ══════════════════════════════════════════════════════════════

    @PostMapping("/session/login")
    @Operation(summary = "[ConcurrentHashMap] Login — putIfAbsent",
               description = "Atomically inserts a session token if the user is not already logged in. Thread-safe without external lock.")
    public ResponseEntity<Map<String, Object>> login(
            @Parameter(description = "User ID", example = "user-42") @RequestParam String userId) {
        return ResponseEntity.ok(service.login(userId));
    }

    @DeleteMapping("/session/logout/{userId}")
    @Operation(summary = "[ConcurrentHashMap] Logout — remove",
               description = "Atomically removes the session entry.")
    public ResponseEntity<Map<String, Object>> logout(
            @Parameter(description = "User ID", example = "user-42") @PathVariable String userId) {
        return ResponseEntity.ok(service.logout(userId));
    }

    @PostMapping("/session/pageview")
    @Operation(summary = "[ConcurrentHashMap] Track page view — computeIfAbsent + AtomicInteger",
               description = "Atomically creates the counter the first time, then increments it. Demonstrates nested atomics.")
    public ResponseEntity<Map<String, Object>> pageView(
            @Parameter(description = "Page name", example = "/home") @RequestParam String page) {
        return ResponseEntity.ok(service.trackPageView(page));
    }

    @GetMapping("/session/active")
    @Operation(summary = "[ConcurrentHashMap] View all sessions and page views")
    public ResponseEntity<Map<String, Object>> activeSessions() {
        return ResponseEntity.ok(service.getActiveSessions());
    }

    // ══════════════════════════════════════════════════════════════
    // 8. Semaphore — DB connection pool
    // ══════════════════════════════════════════════════════════════

    @GetMapping("/database/pool-status")
    @Operation(summary = "[Semaphore] View connection pool status",
               description = "Shows available permits, in-use connections, and queued threads.")
    public ResponseEntity<Map<String, Object>> poolStatus() {
        return ResponseEntity.ok(service.getPoolStatus());
    }

    @PostMapping("/database/query")
    @Operation(summary = "[Semaphore] Execute a DB query — tryAcquire (non-blocking)",
               description = "Tries to acquire a permit from a pool of 3. Rejects after 2 seconds if pool is full.")
    public ResponseEntity<Map<String, Object>> executeQuery(
            @Parameter(description = "SQL to simulate", example = "SELECT * FROM users") @RequestParam String sql)
            throws InterruptedException {
        return ResponseEntity.ok(service.executeDbQuery(sql, false));
    }

    @PostMapping("/database/query-blocking")
    @Operation(summary = "[Semaphore] Execute a DB query — acquire (blocking)",
               description = "Blocks the thread until a permit is available. Demonstrates fair queuing.")
    public ResponseEntity<Map<String, Object>> executeQueryBlocking(
            @Parameter(description = "SQL to simulate", example = "SELECT * FROM orders") @RequestParam String sql)
            throws InterruptedException {
        return ResponseEntity.ok(service.executeDbQuery(sql, true));
    }
}