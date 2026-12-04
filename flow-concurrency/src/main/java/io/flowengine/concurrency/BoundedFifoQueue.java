package io.flowengine.concurrency;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A bounded first-in-first-out queue of non-null items (SPEC-001 T001).
 *
 * <h2>API choices</h2>
 * <ul>
 *   <li>{@link #offer} and {@link #poll} never wait. A full queue rejects with
 *       {@code false} and an empty queue answers {@code null}. T002 adds separate
 *       waiting operations so these keep their meaning.</li>
 *   <li>Null items are rejected. This is what lets {@code null} from {@link #poll}
 *       unambiguously mean "empty".</li>
 *   <li>Capacity is a positive value fixed at construction.</li>
 *   <li>The class is package-private until a caller outside the package needs it.</li>
 * </ul>
 *
 * <h2>Invariants (FR-001, INV-001)</h2>
 * <ul>
 *   <li>{@code 0 <= size() <= capacity} at every observable moment.</li>
 *   <li>Each successful {@code offer} is matched by at most one removal of that
 *       exact insertion. Nothing is lost or delivered twice.</li>
 *   <li>Items are removed in the order their offers committed.</li>
 *   <li>A rejected call (full queue, null item, invalid capacity) changes nothing.</li>
 * </ul>
 *
 * <h2>Insertion identity</h2>
 * An insertion is identified by the call that committed it, not by the item's
 * {@code equals}. Two distinct but equal instances are two insertions, and the same
 * instance offered twice is also two insertions. The queue never calls
 * {@code equals} or {@code hashCode} on items.
 *
 * <h2>Thread safety</h2>
 * All access to the backing deque happens while holding {@code lock}, so each
 * operation is atomic with respect to the others. T001 only proves the
 * single-threaded contract. Waiting, interruption and the memory-visibility
 * guarantees between producers and consumers arrive in T002 and T003.
 *
 * @param <E> element type
 */
final class BoundedFifoQueue<E> {

    private final int capacity;
    private final Deque<E> items;
    private final ReentrantLock lock = new ReentrantLock();

    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    /**
     * @param capacity maximum number of queued items
     * @throws IllegalArgumentException if {@code capacity} is not positive
     */
    BoundedFifoQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                "capacity must be greater than 0: " + capacity);
        }
        this.capacity = capacity;
        this.items = new ArrayDeque<>();
    }

    /**
     * Appends {@code item} at the tail without waiting.
     *
     * @return {@code true} if the item was accepted, {@code false} if the queue is full
     * @throws NullPointerException if {@code item} is null; the queue is unchanged
     */
    boolean offer(E item) {
        Objects.requireNonNull(item, "item must not be null");
        lock.lock();
        try {
            if (capacity == items.size()) {
                return false;
            }
            items.addLast(item);
            notEmpty.signal();
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns the number of queued items at the moment of the call. The value may be
     * stale as soon as it returns, so use it for observation only, never as a check
     * before {@link #offer} or {@link #poll}.
     */
    int size() {
        lock.lock();
        try {
            return items.size();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Removes and returns the head without waiting.
     *
     * @return the oldest item, or {@code null} if the queue is empty
     */
    E poll() {
        lock.lock();
        try {
            E item = items.pollFirst();

            if (item != null) {
                notFull.signal();
            }
            return item;
        } finally {
            lock.unlock();
        }
    }

    // flow của FlowEngine sẽ có 2 cái Consumer và Producer
    // Producer: thread tạo ra công việc và đưa vào queue.
    // Consumer: thread lấy công việc từ queue để xử lý.
    // put ở đây để coi coi là để nhét vào
    // take ở đây lấy ra
    void put(E item) throws InterruptedException {
        Objects.requireNonNull(item, "item must not be null");
        lock.lockInterruptibly();

        try {
            while (items.size() == capacity) {
                notFull.await();
            }
            items.addLast(item);
            notEmpty.signal();

        } finally {
            lock.unlock();
        }
    }

    E take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while (items.isEmpty()) {
                notEmpty.await();
            }
            E item = items.removeFirst();
            notFull.signal();

            return item;
        } finally {
            lock.unlock();
        }
    }
}
