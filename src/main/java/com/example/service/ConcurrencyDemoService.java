package com.example.service;

import com.example.model.ConcurrencyResult;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;
import java.util.stream.Collectors;

@Service
public class ConcurrencyDemoService {

    // ══════════════════════════════════════════════════════════════════════
    // 1. AtomicInteger — lock-free counter
    // ══════════════════════════════════════════════════════════════════════
    private final AtomicInteger visitorCounter = new AtomicInteger(0);

    public ConcurrencyResult incrementCounter() {
        int newValue = visitorCounter.incrementAndGet();
        return new ConcurrencyResult(
                "AtomicInteger.incrementAndGet()",
                newValue,
                Thread.currentThread().getName(),
                System.currentTimeMillis(),
                "Counter atomically incremented to " + newValue + ". Uses CPU-level CAS instruction — no OS lock, no thread blocking.");
    }

    public ConcurrencyResult getCounter() {
        return new ConcurrencyResult(
                "AtomicInteger.get()",
                visitorCounter.get(),
                Thread.currentThread().getName(),
                System.currentTimeMillis(),
                "Volatile read — always returns the latest value visible to all threads.");
    }

    public ConcurrencyResult resetCounter() {
        int previous = visitorCounter.getAndSet(0);
        return new ConcurrencyResult(
                "AtomicInteger.getAndSet(0)",
                previous,
                Thread.currentThread().getName(),
                System.currentTimeMillis(),
                "Atomically swapped current value (" + previous + ") with 0. Returns old value.");
    }

    public Map<String, Object> stressTestCounter(int threads, int incrementsPerThread) throws InterruptedException {
        visitorCounter.set(0);
        CountDownLatch latch = new CountDownLatch(threads);
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    visitorCounter.incrementAndGet();
                }
                latch.countDown();
            });
        }

        boolean completed = latch.await(15, TimeUnit.SECONDS);
        pool.shutdown();

        int expected = threads * incrementsPerThread;
        int actual = visitorCounter.get();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("threads", threads);
        result.put("incrementsPerThread", incrementsPerThread);
        result.put("expected", expected);
        result.put("actual", actual);
        result.put("correct", expected == actual);
        result.put("completed", completed);
        result.put("explanation", "AtomicInteger guarantees all " + expected
                + " increments are counted exactly. A plain 'int++' would lose updates due to race conditions.");
        return result;
    }

    // ══════════════════════════════════════════════════════════════════════
    // 2. AtomicReference — lock-free reference swap
    // ══════════════════════════════════════════════════════════════════════
    private final AtomicReference<String> activeUser = new AtomicReference<>("none");
    private final List<String> swapHistory = Collections.synchronizedList(new ArrayList<>());

    public ConcurrencyResult swapActiveUser(String newUser) {
        String previous = activeUser.getAndSet(newUser);
        swapHistory.add(previous + " → " + newUser);
        return new ConcurrencyResult(
                "AtomicReference.getAndSet(newUser)",
                newUser,
                Thread.currentThread().getName(),
                System.currentTimeMillis(),
                "Reference atomically swapped from '" + previous + "' to '" + newUser + "'. No lock needed for reference replacement.");
    }

    public ConcurrencyResult casActiveUser(String expected, String newUser) {
        boolean swapped = activeUser.compareAndSet(expected, newUser);
        if (swapped) {
            swapHistory.add(expected + " →CAS→ " + newUser);
        }
        return new ConcurrencyResult(
                "AtomicReference.compareAndSet(expected, newUser)",
                swapped ? "SWAPPED to " + newUser : "NOT SWAPPED — current was '" + activeUser.get() + "', expected '" + expected + "'",
                Thread.currentThread().getName(),
                System.currentTimeMillis(),
                swapped
                        ? "CAS succeeded: reference matched expected value '" + expected + "', atomically replaced with '" + newUser + "'."
                        : "CAS failed: current reference is '" + activeUser.get() + "', not '" + expected + "'. No change made.");
    }

    public ConcurrencyResult getActiveUser() {
        return new ConcurrencyResult(
                "AtomicReference.get()",
                activeUser.get(),
                Thread.currentThread().getName(),
                System.currentTimeMillis(),
                "Volatile read of the reference — always returns the value last written by any thread.");
    }

    public List<String> getSwapHistory() {
        return new ArrayList<>(swapHistory);
    }

    // ══════════════════════════════════════════════════════════════════════
    // 3. CAS — Compare-And-Swap seat reservation
    // ══════════════════════════════════════════════════════════════════════
    private final Map<Integer, AtomicInteger> seats = new ConcurrentHashMap<>();

    {
        for (int i = 1; i <= 6; i++) seats.put(i, new AtomicInteger(0));
    }

    public ConcurrencyResult reserveSeat(int seatId, String passenger) {
        AtomicInteger seat = seats.get(seatId);
        if (seat == null) {
            return new ConcurrencyResult("CAS.compareAndSet()", "INVALID_SEAT",
                    Thread.currentThread().getName(), System.currentTimeMillis(),
                    "Seat " + seatId + " does not exist. Valid seats: 1-6.");
        }
        // compareAndSet(expected=0, update=1): only succeeds if seat is currently 0 (free)
        boolean reserved = seat.compareAndSet(0, 1);
        return new ConcurrencyResult(
                "AtomicInteger.compareAndSet(0, 1)",
                reserved ? "RESERVED by " + passenger : "ALREADY_TAKEN",
                Thread.currentThread().getName(),
                System.currentTimeMillis(),
                reserved
                        ? "CAS succeeded: seat " + seatId + " was 0 (free), atomically set to 1 (taken). Exactly one thread wins even under contention."
                        : "CAS failed: seat " + seatId + " was already 1 (taken). Operation rejected without any lock.");
    }

    public Map<Integer, String> getSeatStatus() {
        Map<Integer, String> status = new TreeMap<>();
        seats.forEach((id, atom) -> status.put(id, atom.get() == 0 ? "available" : "reserved"));
        return status;
    }

    public void resetSeats() {
        seats.values().forEach(a -> a.set(0));
    }

    // ══════════════════════════════════════════════════════════════════════
    // 4. ReentrantLock — bank account transfer
    // ══════════════════════════════════════════════════════════════════════
    private final Map<String, Integer> accounts = new ConcurrentHashMap<>(
            Map.of("Alice", 1000, "Bob", 1000, "Carol", 1000));

    private final Map<String, ReentrantLock> accountLocks = new ConcurrentHashMap<>(
            Map.of("Alice", new ReentrantLock(), "Bob", new ReentrantLock(), "Carol", new ReentrantLock()));

    public Map<String, Object> transfer(String from, String to, int amount) {
        if (from.equals(to)) return Map.of("error", "Cannot transfer to same account");
        ReentrantLock fromLock = accountLocks.get(from);
        ReentrantLock toLock = accountLocks.get(to);
        if (fromLock == null || toLock == null) return Map.of("error", "Unknown account. Use Alice, Bob, or Carol.");

        // Lock-ordering by name prevents deadlock when two transfers happen simultaneously
        ReentrantLock first  = from.compareTo(to) < 0 ? fromLock : toLock;
        ReentrantLock second = from.compareTo(to) < 0 ? toLock : fromLock;

        first.lock();
        try {
            second.lock();
            try {
                int fromBal = accounts.get(from);
                if (fromBal < amount) {
                    return Map.of("status", "FAILED", "reason", "Insufficient funds",
                            "account", from, "balance", fromBal, "requested", amount);
                }
                accounts.put(from, fromBal - amount);
                accounts.put(to, accounts.get(to) + amount);
                return Map.of("status", "SUCCESS", "from", from, "to", to, "amount", amount,
                        "fromBalance", accounts.get(from), "toBalance", accounts.get(to),
                        "explanation", "Two ReentrantLocks acquired in alphabetical order — prevents circular wait (deadlock).");
            } finally {
                second.unlock();
            }
        } finally {
            first.unlock();
        }
    }

    public Map<String, Object> tryTransfer(String from, String to, int amount) {
        if (from.equals(to)) return Map.of("error", "Cannot transfer to same account");
        ReentrantLock fromLock = accountLocks.get(from);
        ReentrantLock toLock = accountLocks.get(to);
        if (fromLock == null || toLock == null) return Map.of("error", "Unknown account.");

        boolean acquiredFrom = fromLock.tryLock();
        if (!acquiredFrom) {
            return Map.of("status", "SKIPPED", "reason",
                    "tryLock() failed — account '" + from + "' is busy. No blocking, no waiting.");
        }
        try {
            boolean acquiredTo = toLock.tryLock();
            if (!acquiredTo) {
                return Map.of("status", "SKIPPED", "reason",
                        "tryLock() failed — account '" + to + "' is busy. Released '" + from + "' lock immediately.");
            }
            try {
                int fromBal = accounts.get(from);
                if (fromBal < amount) return Map.of("status", "FAILED", "reason", "Insufficient funds");
                accounts.put(from, fromBal - amount);
                accounts.put(to, accounts.get(to) + amount);
                return Map.of("status", "SUCCESS", "from", from, "to", to, "amount", amount,
                        "fromBalance", accounts.get(from), "toBalance", accounts.get(to),
                        "explanation", "tryLock() returns immediately (non-blocking). Good for best-effort operations.");
            } finally {
                toLock.unlock();
            }
        } finally {
            fromLock.unlock();
        }
    }

    public Map<String, Integer> getAccountBalances() {
        return new LinkedHashMap<>(accounts);
    }

    // ══════════════════════════════════════════════════════════════════════
    // 5. ReentrantReadWriteLock — leaderboard (many readers, one writer)
    // ══════════════════════════════════════════════════════════════════════
    private final Map<String, Integer> scores = new ConcurrentHashMap<>(
            Map.of("Alice", 100, "Bob", 200, "Carol", 150));
    private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Lock readLock  = rwLock.readLock();
    private final Lock writeLock = rwLock.writeLock();

    public Map<String, Object> readLeaderboard() {
        readLock.lock();
        try {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("leaderboard", scores.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                            (e1, e2) -> e1, LinkedHashMap::new)));
            result.put("activeReaders", rwLock.getReadLockCount());
            result.put("writeLockedNow", rwLock.isWriteLocked());
            result.put("explanation",
                    "ReadLock acquired — " + rwLock.getReadLockCount()
                    + " concurrent reader(s) allowed. Zero writers permitted while any reader holds the lock.");
            return result;
        } finally {
            readLock.unlock();
        }
    }

    public Map<String, Object> updateScore(String player, int delta) {
        writeLock.lock();
        try {
            scores.merge(player, delta, Integer::sum);
            return Map.of("player", player, "newScore", scores.get(player), "delta", delta,
                    "explanation",
                    "WriteLock acquired — exclusive access. All readers and other writers blocked until this returns.");
        } finally {
            writeLock.unlock();
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // 6. StampedLock — optimistic locking for inventory
    // ══════════════════════════════════════════════════════════════════════
    private final Map<String, Integer> inventory = new ConcurrentHashMap<>(
            Map.of("apples", 100, "bananas", 50, "oranges", 75));
    private final StampedLock stampedLock = new StampedLock();

    public Map<String, Object> optimisticReadInventory(String item) {
        long stamp = stampedLock.tryOptimisticRead();   // no lock acquired
        Integer quantity = inventory.get(item);

        if (!stampedLock.validate(stamp)) {
            // A write happened between tryOptimisticRead and validate — fall back
            stamp = stampedLock.readLock();
            try {
                quantity = inventory.get(item);
                return Map.of("item", item, "quantity", quantity != null ? quantity : 0,
                        "lockMode", "READ_LOCK (fallback)",
                        "explanation",
                        "Optimistic stamp invalidated by a concurrent write. Fell back to a real ReadLock for a consistent read.");
            } finally {
                stampedLock.unlockRead(stamp);
            }
        }
        return Map.of("item", item, "quantity", quantity != null ? quantity : 0,
                "lockMode", "OPTIMISTIC (no lock)",
                "explanation",
                "Optimistic read validated — no lock was ever held. Perfect for read-heavy workloads with rare writes.");
    }

    public Map<String, Object> updateInventory(String item, int delta) {
        long stamp = stampedLock.writeLock();
        try {
            int oldQty = inventory.getOrDefault(item, 0);
            int newQty = Math.max(0, oldQty + delta);
            inventory.put(item, newQty);
            return Map.of("item", item, "oldQuantity", oldQty, "newQuantity", newQty, "delta", delta,
                    "stamp", stamp,
                    "explanation",
                    "Write stamp acquired. Any in-flight optimistic reads will fail validation until writeLock is released.");
        } finally {
            stampedLock.unlockWrite(stamp);
        }
    }

    public Map<String, Integer> getInventory() {
        return new LinkedHashMap<>(inventory);
    }

    // ══════════════════════════════════════════════════════════════════════
    // 7. ConcurrentHashMap — session store + page-view counter
    // ══════════════════════════════════════════════════════════════════════
    private final ConcurrentHashMap<String, String> sessions = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicInteger> pageViews = new ConcurrentHashMap<>();

    public Map<String, Object> login(String userId) {
        String token = "tok-" + UUID.randomUUID().toString().substring(0, 8);
        String existing = sessions.putIfAbsent(userId, token);   // atomic
        boolean isNew = existing == null;
        return Map.of("userId", userId,
                "token", isNew ? token : existing,
                "newSession", isNew,
                "explanation", isNew
                        ? "putIfAbsent() atomically inserted a new session — no duplicate possible even under concurrent logins."
                        : "putIfAbsent() found an existing session and returned it. No overwrite occurred.");
    }

    public Map<String, Object> logout(String userId) {
        String removed = sessions.remove(userId);
        return Map.of("userId", userId,
                "status", removed != null ? "LOGGED_OUT" : "NOT_FOUND",
                "explanation", "ConcurrentHashMap.remove() is atomic — thread-safe without external synchronization.");
    }

    public Map<String, Object> trackPageView(String page) {
        // computeIfAbsent is atomic: exactly one thread creates the AtomicInteger
        AtomicInteger counter = pageViews.computeIfAbsent(page, k -> new AtomicInteger(0));
        int views = counter.incrementAndGet();
        return Map.of("page", page, "totalViews", views,
                "explanation",
                "computeIfAbsent() atomically creates the counter once. incrementAndGet() then counts without a lock.");
    }

    public Map<String, Object> mergePageView(String page, int count) {
        pageViews.merge(page, new AtomicInteger(count),
                (existing, incoming) -> { existing.addAndGet(incoming.get()); return existing; });
        return Map.of("page", page, "totalViews", pageViews.get(page).get(),
                "explanation",
                "merge() atomically applies a remapping function — useful for aggregating values without external locks.");
    }

    public Map<String, Object> getActiveSessions() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("sessions", new HashMap<>(sessions));
        result.put("pageViews", pageViews.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().get())));
        result.put("sessionCount", sessions.size());
        return result;
    }

    // ══════════════════════════════════════════════════════════════════════
    // 8. Semaphore — connection-pool simulation
    // ══════════════════════════════════════════════════════════════════════
    private final Semaphore dbPool = new Semaphore(3, true); // 3 permits, fair queue
    private final AtomicInteger queryIdGen = new AtomicInteger(0);

    public Map<String, Object> executeDbQuery(String sql, boolean blocking) throws InterruptedException {
        int queryId = queryIdGen.incrementAndGet();
        boolean acquired;

        if (blocking) {
            dbPool.acquire();              // blocks until a permit is available
            acquired = true;
        } else {
            acquired = dbPool.tryAcquire(2, TimeUnit.SECONDS);  // give up after 2 s
        }

        if (!acquired) {
            return Map.of("queryId", queryId, "sql", sql, "status", "REJECTED",
                    "availablePermits", dbPool.availablePermits(),
                    "queueLength", dbPool.getQueueLength(),
                    "explanation",
                    "tryAcquire(2s) timed out — all 3 connections busy. Request rejected to avoid unbounded queuing.");
        }

        try {
            Thread.sleep(600);  // simulate query execution time
            return Map.of("queryId", queryId, "sql", sql, "status", "SUCCESS",
                    "availablePermits", dbPool.availablePermits(),
                    "explanation",
                    "Semaphore.acquire() granted one of 3 permits. Released in finally block after query completes.");
        } finally {
            dbPool.release();
        }
    }

    public Map<String, Object> getPoolStatus() {
        return Map.of("maxConnections", 3,
                "availablePermits", dbPool.availablePermits(),
                "inUse", 3 - dbPool.availablePermits(),
                "queuedThreads", dbPool.getQueueLength(),
                "isFair", dbPool.isFair(),
                "explanation",
                "Fair Semaphore: threads waiting longest get the next permit (no starvation).");
    }
}