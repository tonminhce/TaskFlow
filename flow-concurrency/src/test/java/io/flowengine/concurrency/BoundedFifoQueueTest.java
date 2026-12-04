package io.flowengine.concurrency;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoundedFifoQueueTest {

    @Test
    void rejectsZeroCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new BoundedFifoQueue<String>(0));
    }

    @Test
    void rejectsNegativeCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new BoundedFifoQueue<String>(-1));
        assertThrows(IllegalArgumentException.class, () -> new BoundedFifoQueue<String>(Integer.MIN_VALUE));
    }

    @Test
    void acceptsCapacityOneAndLarge() {
        assertEquals(0, new BoundedFifoQueue<String>(1).size());
        assertEquals(0, new BoundedFifoQueue<String>(1_000).size());
    }

    @Test
    void newQueueIsEmptyAndPollReturnsNull() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(3);

        assertEquals(0, queue.size());
        assertNull(queue.poll());
        assertEquals(0, queue.size());
    }

    @Test
    void offerBelowCapacitySucceedsAndGrowsSize() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(3);

        assertTrue(queue.offer("a"));
        assertEquals(1, queue.size());
        assertTrue(queue.offer("b"));
        assertEquals(2, queue.size());
    }

    @Test
    void offerWhenFullReturnsFalseAndLeavesQueueUnchanged() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(2);
        queue.offer("a");
        queue.offer("b");

        assertFalse(queue.offer("c"));

        assertEquals(2, queue.size());
        assertEquals("a", queue.poll());
        assertEquals("b", queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void offerNullThrowsNullPointerException() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(2);

        assertThrows(NullPointerException.class, () -> queue.offer(null));
    }

    @Test
    void offerNullDoesNotChangeQueuedItems() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(3);
        queue.offer("a");
        queue.offer("b");

        assertThrows(NullPointerException.class, () -> queue.offer(null));

        assertEquals(2, queue.size());
        assertEquals("a", queue.poll());
        assertEquals("b", queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void offerNullToFullQueueStillThrowsAndLeavesItemsUnchanged() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(1);
        queue.offer("a");

        assertThrows(NullPointerException.class, () -> queue.offer(null));

        assertEquals(1, queue.size());
        assertEquals("a", queue.poll());
    }

    @Test
    void pollReturnsItemsInInsertionOrder() {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(5);
        for (int i = 1; i <= 5; i++) {
            assertTrue(queue.offer(i));
        }

        for (int i = 1; i <= 5; i++) {
            assertEquals(i, queue.poll());
        }
        assertNull(queue.poll());
    }

    @Test
    void interleavedOffersAndPollsPreserveOrder() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(3);

        queue.offer("a");
        queue.offer("b");
        assertEquals("a", queue.poll());
        queue.offer("c");
        queue.offer("d");
        assertEquals("b", queue.poll());
        assertEquals("c", queue.poll());
        assertEquals("d", queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void capacityOneAcceptsOneItemThenReusesSlot() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(1);

        assertTrue(queue.offer("a"));
        assertFalse(queue.offer("b"));
        assertEquals("a", queue.poll());
        assertTrue(queue.offer("c"));
        assertFalse(queue.offer("d"));
        assertEquals("c", queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void pollFromFullQueueFreesExactlyOneSlot() {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(3);
        queue.offer(1);
        queue.offer(2);
        queue.offer(3);

        assertEquals(1, queue.poll());

        assertTrue(queue.offer(4));
        assertFalse(queue.offer(5));
        assertEquals(3, queue.size());
    }

    @Test
    void repeatedFillAndDrainNeverLeaksOrLosesSlots() {
        int capacity = 4;
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(capacity);

        for (int round = 0; round < 50; round++) {
            for (int i = 0; i < capacity; i++) {
                assertTrue(queue.offer(round * capacity + i));
            }
            assertFalse(queue.offer(-1));
            assertEquals(capacity, queue.size());

            for (int i = 0; i < capacity; i++) {
                assertEquals(round * capacity + i, queue.poll());
            }
            assertNull(queue.poll());
            assertEquals(0, queue.size());
        }
    }

    @Test
    void distinctEqualInstancesAreTransferredAsSeparateInsertions() {
        BoundedFifoQueue<String> queue = new BoundedFifoQueue<>(3);
        String first = new String("same");
        String second = new String("same");
        assertEquals(first, second);
        assertTrue(first != second);

        queue.offer(first);
        queue.offer(second);

        assertEquals(2, queue.size());
        assertSame(first, queue.poll());
        assertSame(second, queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void sameInstanceOfferedTwiceIsDeliveredTwice() {
        BoundedFifoQueue<Object> queue = new BoundedFifoQueue<>(3);
        Object item = new Object();

        assertTrue(queue.offer(item));
        assertTrue(queue.offer(item));

        assertEquals(2, queue.size());
        assertSame(item, queue.poll());
        assertSame(item, queue.poll());
        assertNull(queue.poll());
    }

    @Test
    void duplicateValuesCountAgainstCapacity() {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(2);

        assertTrue(queue.offer(7));
        assertTrue(queue.offer(7));
        assertFalse(queue.offer(7));
        assertEquals(2, queue.size());
    }

    @Test
    void everySuccessfulOfferIsRemovedExactlyOnce() {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(3);
        List<Integer> accepted = new ArrayList<>();
        List<Integer> removed = new ArrayList<>();

        for (int i = 0; i < 20; i++) {
            if (queue.offer(i)) {
                accepted.add(i);
            }
            if (i % 2 == 1) {
                Integer value = queue.poll();
                if (value != null) {
                    removed.add(value);
                }
            }
        }
        Integer value;
        while ((value = queue.poll()) != null) {
            removed.add(value);
        }

        assertEquals(accepted, removed);
        assertEquals(0, queue.size());
    }

    @Test
    void sizeNeverExceedsCapacity() {
        BoundedFifoQueue<Integer> queue = new BoundedFifoQueue<>(3);

        for (int i = 0; i < 10; i++) {
            queue.offer(i);
            assertTrue(queue.size() <= 3);
        }
        assertEquals(3, queue.size());
    }
}
