package io.flowengine.concurrency;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class BoundedFifoQueueBlockingTest {

    private static final long TIMEOUT_MILLIS = 10_000;

    private static final class Call<T> {
        private final Thread thread;
        private final AtomicReference<T> result = new AtomicReference<>();
        private final AtomicReference<Throwable> failure = new AtomicReference<>();
        private final AtomicBoolean done = new AtomicBoolean();

        Call(Callable<T> body) {
            thread = new Thread(() -> {
                try {
                    result.set(body.call());
                } catch (Throwable t) {
                    failure.set(t);
                } finally {
                    done.set(true);
                }
            });
            thread.setDaemon(true);
            thread.start();
        }

        void awaitBlocked() throws InterruptedException {
            long deadline = System.nanoTime() + Duration.ofMillis(TIMEOUT_MILLIS).toNanos();
            while (thread.getState() != Thread.State.WAITING && !done.get()) {
                if (System.nanoTime() > deadline) {
                    fail("thread never reached WAITING, state=" + thread.getState());
                }
                Thread.sleep(1);
            }
            assertFalse(done.get(), "thread should still be blocked");
            assertEquals(Thread.State.WAITING, thread.getState());
        }

        T join() throws InterruptedException {
            thread.join(TIMEOUT_MILLIS);
            assertFalse(thread.isAlive(), "thread did not finish in time, state=" + thread.getState());
            if (failure.get() != null) {
                fail("thread failed", failure.get());
            }
            return result.get();
        }

        Throwable joinForFailure() throws InterruptedException {
            thread.join(TIMEOUT_MILLIS);
            assertFalse(thread.isAlive(), "thread did not finish in time");
            return failure.get();
        }
    }

    private static <E> Call<Void> putAsync(BoundedFifoQueue<E> queue, E item) {
        return new Call<>(() -> {
            queue.put(item);
            return null;
        });
    }

    private static <E> Call<E> takeAsync(BoundedFifoQueue<E> queue) {
        return new Call<>(queue::take);
    }

    @Test
    void putOnQueueWithSpaceReturnsWithoutWaiting() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(2);

        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            queue.put("a");
            queue.put("b");
        });

        assertEquals(2, queue.size());
    }

    @Test
    void takeFromQueueWithItemsReturnsWithoutWaiting() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(2);
        queue.offer("a");
        queue.offer("b");

        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            assertEquals("a", queue.take());
            assertEquals("b", queue.take());
        });

        assertEquals(0, queue.size());
    }

    @Test
    void putNullThrowsNullPointerExceptionWithoutChangingQueue() throws InterruptedException {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(2);
        queue.put("a");

        assertThrows(NullPointerException.class, () -> queue.put(null));

        assertEquals(1, queue.size());
        assertEquals("a", queue.take());
    }

    @Test
    void putNullOnFullQueueFailsImmediatelyInsteadOfWaiting() throws InterruptedException {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(1);
        queue.put("a");

        assertTimeoutPreemptively(Duration.ofSeconds(2),
            () -> assertThrows(NullPointerException.class, () -> queue.put(null)));

        assertEquals(1, queue.size());
    }

    @Test
    void putBlocksWhenFullThenCompletesAfterTake() throws InterruptedException {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(1);
        queue.put("a");

        Call<Void> producer = putAsync(queue, "b");
        producer.awaitBlocked();
        assertEquals(1, queue.size());

        assertEquals("a", queue.take());
        producer.join();

        assertEquals(1, queue.size());
        assertEquals("b", queue.take());
    }

    @Test
    void takeBlocksWhenEmptyThenReturnsPutItem() throws InterruptedException {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(2);

        Call<String> consumer = takeAsync(queue);
        consumer.awaitBlocked();
        assertEquals(0, queue.size());

        queue.put("a");

        assertEquals("a", consumer.join());
        assertEquals(0, queue.size());
    }

    @Test
    void blockedProducerDoesNotChangeQueueWhileWaiting() throws InterruptedException {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(2);
        queue.put(1);
        queue.put(2);

        Call<Void> producer = putAsync(queue, 3);
        producer.awaitBlocked();

        assertEquals(2, queue.size());
        assertFalse(queue.offer(4));
        assertEquals(2, queue.size());

        assertEquals(1, queue.take());
        producer.join();
        assertEquals(2, queue.take());
        assertEquals(3, queue.take());
    }

    @Test
    void blockedProducerItemIsDeliveredAfterExistingItems() throws InterruptedException {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(2);
        queue.put("a");
        queue.put("b");

        Call<Void> producer = putAsync(queue, "c");
        producer.awaitBlocked();

        assertEquals("a", queue.take());
        producer.join();

        assertEquals("b", queue.take());
        assertEquals("c", queue.take());
        assertNull(queue.poll());
    }

    @Test
    void putAndTakeAreOneItemPerCallWithCapacityOne() throws InterruptedException {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(1);

        for (int i = 0; i < 100; i++) {
            queue.put(i);
            assertEquals(1, queue.size());
            assertEquals(i, queue.take());
            assertEquals(0, queue.size());
        }
    }

    @Test
    void sequentialPutsAreTakenInTheSameOrder() throws InterruptedException {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(5);
        for (int i = 0; i < 5; i++) {
            queue.put(i);
        }

        for (int i = 0; i < 5; i++) {
            assertEquals(i, queue.take());
        }
    }

    @Test
    void everyWaitingConsumerReceivesADistinctItem() throws InterruptedException {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(2);
        List<Call<Integer>> consumers = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Call<Integer> consumer = takeAsync(queue);
            consumer.awaitBlocked();
            consumers.add(consumer);
        }

        for (int i = 0; i < 5; i++) {
            putAsync(queue, i).join();
        }

        Set<Integer> received = new HashSet<>();
        for (Call<Integer> consumer : consumers) {
            assertTrue(received.add(consumer.join()), "an item was delivered twice");
        }
        assertEquals(Set.of(0, 1, 2, 3, 4), received);
        assertEquals(0, queue.size());
    }

    @Test
    void everyWaitingProducerEventuallyInsertsItsItemExactlyOnce() throws InterruptedException {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(1);
        queue.put(-1);
        List<Call<Void>> producers = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            Call<Void> producer = putAsync(queue, i);
            producer.awaitBlocked();
            producers.add(producer);
        }

        List<Integer> taken = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            taken.add(takeAsync(queue).join());
        }
        for (Call<Void> producer : producers) {
            producer.join();
        }

        assertEquals(-1, taken.get(0));
        assertEquals(Set.of(0, 1, 2, 3), new HashSet<>(taken.subList(1, 5)));
        assertEquals(5, new HashSet<>(taken).size());
        assertEquals(0, queue.size());
    }

    @Test
    void blockedTakeIsWokenByOffer() throws InterruptedException {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(2);
        Call<String> consumer = takeAsync(queue);
        consumer.awaitBlocked();

        assertTrue(queue.offer("x"));

        assertEquals("x", consumer.join());
        assertEquals(0, queue.size());
    }

    @Test
    void blockedPutIsWokenByPoll() throws InterruptedException {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(1);
        queue.put("a");
        Call<Void> producer = putAsync(queue, "b");
        producer.awaitBlocked();

        assertEquals("a", queue.poll());

        producer.join();
        assertEquals("b", queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void capacityOnePingPongPreservesEveryItemInOrder() throws InterruptedException {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(1);
        int total = 5_000;
        Call<Void> producer = new Call<>(() -> {
            for (int i = 0; i < total; i++) {
                queue.put(i);
            }
            return null;
        });
        Call<List<Integer>> consumer = new Call<>(() -> {
            List<Integer> received = new ArrayList<>();
            for (int i = 0; i < total; i++) {
                received.add(queue.take());
            }
            return received;
        });

        producer.join();
        List<Integer> received = consumer.join();

        assertEquals(total, received.size());
        for (int i = 0; i < total; i++) {
            assertEquals(i, received.get(i));
        }
        assertEquals(0, queue.size());
    }

    @RepeatedTest(10)
    void manyProducersAndConsumersLoseAndDuplicateNothingWithCapacityOne() throws InterruptedException {
        runProducersAndConsumers(1, 4, 4, 500);
    }

    @RepeatedTest(10)
    void manyProducersAndConsumersLoseAndDuplicateNothingWithSmallCapacity() throws InterruptedException {
        runProducersAndConsumers(3, 4, 4, 500);
    }

    @RepeatedTest(10)
    void moreConsumersThanProducersLoseAndDuplicateNothing() throws InterruptedException {
        runProducersAndConsumers(2, 2, 8, 800);
    }

    @RepeatedTest(10)
    void moreProducersThanConsumersLoseAndDuplicateNothing() throws InterruptedException {
        runProducersAndConsumers(2, 8, 2, 100);
    }

    @RepeatedTest(10)
    void itemsFromTheSameProducerStayInOrderForASingleConsumer() throws InterruptedException {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(3);
        int producers = 3;
        int perProducer = 1_000;
        List<Call<Void>> producerCalls = new ArrayList<>();
        for (int p = 0; p < producers; p++) {
            int base = p * perProducer;
            producerCalls.add(new Call<>(() -> {
                for (int i = 0; i < perProducer; i++) {
                    queue.put(base + i);
                }
                return null;
            }));
        }
        Call<List<Integer>> consumer = new Call<>(() -> {
            List<Integer> received = new ArrayList<>();
            for (int i = 0; i < producers * perProducer; i++) {
                received.add(queue.take());
            }
            return received;
        });

        for (Call<Void> producer : producerCalls) {
            producer.join();
        }
        List<Integer> received = consumer.join();

        int[] lastSeen = new int[producers];
        java.util.Arrays.fill(lastSeen, -1);
        for (int value : received) {
            int producer = value / perProducer;
            int sequence = value % perProducer;
            assertTrue(sequence > lastSeen[producer],
                "producer " + producer + " items arrived out of order");
            lastSeen[producer] = sequence;
        }
        assertEquals(producers * perProducer, new HashSet<>(received).size());
    }

    @Test
    void pollOnEmptyQueueDoesNotReleaseABlockedTaker() throws InterruptedException {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(2);
        Call<String> consumer = takeAsync(queue);
        consumer.awaitBlocked();

        assertNull(queue.poll());
        assertNull(queue.poll());

        consumer.awaitBlocked();
        queue.put("a");
        assertEquals("a", consumer.join());
    }

    @Test
    void rejectedOfferOnFullQueueDoesNotReleaseABlockedProducer() throws InterruptedException {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(1);
        queue.put("a");
        Call<Void> producer = putAsync(queue, "b");
        producer.awaitBlocked();

        assertFalse(queue.offer("c"));
        assertFalse(queue.offer("d"));

        producer.awaitBlocked();
        assertEquals("a", queue.take());
        producer.join();
        assertEquals("b", queue.take());
        assertNull(queue.poll());
    }

    @Test
    void oneOfferWakesExactlyOneOfSeveralBlockedTakers() throws InterruptedException {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(4);
        List<Call<Integer>> consumers = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Call<Integer> consumer = takeAsync(queue);
            consumer.awaitBlocked();
            consumers.add(consumer);
        }

        assertTrue(queue.offer(1));

        long deadline = System.nanoTime() + Duration.ofMillis(TIMEOUT_MILLIS).toNanos();
        while (countDone(consumers) < 1 && System.nanoTime() < deadline) {
            Thread.sleep(1);
        }
        assertEquals(1, countDone(consumers));

        assertTrue(queue.offer(2));
        assertTrue(queue.offer(3));
        Set<Integer> received = new HashSet<>();
        for (Call<Integer> consumer : consumers) {
            received.add(consumer.join());
        }
        assertEquals(Set.of(1, 2, 3), received);
    }

    @RepeatedTest(10)
    void blockingProducersAndPollingConsumersLoseAndDuplicateNothing() throws InterruptedException {
        runProducersAndConsumers(2, 4, 4, 500, true, false);
    }

    @RepeatedTest(10)
    void offeringProducersAndBlockingConsumersLoseAndDuplicateNothing() throws InterruptedException {
        runProducersAndConsumers(2, 4, 4, 500, false, true);
    }

    @RepeatedTest(10)
    void offeringProducersAndPollingConsumersLoseAndDuplicateNothing() throws InterruptedException {
        runProducersAndConsumers(2, 4, 4, 500, false, false);
    }

    private static int countDone(List<? extends Call<?>> calls) {
        int done = 0;
        for (Call<?> call : calls) {
            if (call.done.get()) {
                done++;
            }
        }
        return done;
    }

    private static <E> void offerWithRetry(BoundedFifoQueue<E> queue, E item) {
        long deadline = System.nanoTime() + Duration.ofMillis(TIMEOUT_MILLIS).toNanos();
        while (!queue.offer(item)) {
            if (System.nanoTime() > deadline) {
                throw new IllegalStateException("offer never succeeded");
            }
            Thread.yield();
        }
    }

    private static <E> E pollWithRetry(BoundedFifoQueue<E> queue) {
        long deadline = System.nanoTime() + Duration.ofMillis(TIMEOUT_MILLIS).toNanos();
        E item;
        while ((item = queue.poll()) == null) {
            if (System.nanoTime() > deadline) {
                throw new IllegalStateException("poll never returned an item");
            }
            Thread.yield();
        }
        return item;
    }

    private void runProducersAndConsumers(int capacity, int producers, int consumers, int perProducer)
        throws InterruptedException {
        runProducersAndConsumers(capacity, producers, consumers, perProducer, true, true);
    }

    private void runProducersAndConsumers(int capacity, int producers, int consumers, int perProducer,
                                          boolean blockingProducers, boolean blockingConsumers)
        throws InterruptedException {
        int total = producers * perProducer;
        assertEquals(0, total % consumers, "test setup: items must divide evenly among consumers");
        int perConsumer = total / consumers;

        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(capacity);
        ConcurrentLinkedQueue<Integer> received = new ConcurrentLinkedQueue<>();
        AtomicInteger maxObservedSize = new AtomicInteger();
        AtomicBoolean finished = new AtomicBoolean();

        Thread sampler = new Thread(() -> {
            while (!finished.get()) {
                maxObservedSize.accumulateAndGet(queue.size(), Math::max);
                Thread.onSpinWait();
            }
        });
        sampler.setDaemon(true);
        sampler.start();

        List<Call<Void>> calls = new ArrayList<>();
        for (int p = 0; p < producers; p++) {
            int base = p * perProducer;
            calls.add(new Call<>(() -> {
                for (int i = 0; i < perProducer; i++) {
                    if (blockingProducers) {
                        queue.put(base + i);
                    } else {
                        offerWithRetry(queue, base + i);
                    }
                }
                return null;
            }));
        }
        for (int c = 0; c < consumers; c++) {
            calls.add(new Call<>(() -> {
                for (int i = 0; i < perConsumer; i++) {
                    received.add(blockingConsumers ? queue.take() : pollWithRetry(queue));
                }
                return null;
            }));
        }

        try {
            for (Call<Void> call : calls) {
                call.join();
            }
        } finally {
            finished.set(true);
            sampler.join(TIMEOUT_MILLIS);
        }

        assertEquals(total, received.size());
        Set<Integer> distinct = new HashSet<>(received);
        assertEquals(total, distinct.size(), "an item was delivered more than once");
        for (int value = 0; value < total; value++) {
            assertTrue(distinct.contains(value), "item " + value + " was lost");
        }
        assertEquals(0, queue.size());
        assertTrue(maxObservedSize.get() <= capacity,
            "size " + maxObservedSize.get() + " exceeded capacity " + capacity);
    }
}
