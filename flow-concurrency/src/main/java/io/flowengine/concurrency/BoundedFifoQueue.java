package io.flowengine.concurrency;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

final class BoundedFifoQueue<E> {

    private final int capacity;
    private final Deque<E> items;
    private final ReentrantLock lock = new ReentrantLock();

    BoundedFifoQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be greater than 0");
        }
        this.capacity = capacity;
        this.items = new ArrayDeque<>(capacity);
    }

    boolean offer(E item) {
        Objects.requireNonNull(item, "This object is null");
        lock.lock();
        try {
            if (capacity == items.size()) {
                return false;
            }
            items.addLast(item);
            return true;
        } finally {
            lock.unlock();
        }
    }

//    boolean isFull() {
//        return capacity == items.size();
//    }
//
//    boolean isEmpty() {
//        return items.isEmpty();
//    }

    int size() {
        lock.lock();
        try {
            return items.size();
        } finally {
            lock.unlock();
        }
    }

    E poll() {
        lock.lock();
        try {
            return items.pollFirst();
        } finally {
            lock.unlock();
        }
    }
}
