// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import java.util.ArrayDeque;
import java.util.Queue;

/** A suspendable collection implementation must not make monitor setup suspend. */
public final class MonitorProbe {
    private static final class SleepingQueue extends ArrayDeque<Object> {
        @Override public boolean add(Object value) {
            try { Thread.sleep(1); }
            catch (InterruptedException error) { Thread.currentThread().interrupt(); throw new IllegalStateException(error); }
            return super.add(value);
        }
    }
    public static String verify() throws InterruptedException {
        Queue<Object> unrelated = new SleepingQueue();
        unrelated.add("value");
        if (!unrelated.remove().equals("value")) throw new IllegalStateException("Unrelated queue changed");
        Object lock = new Object();
        int[] ready = {0};
        int[] completed = {0};
        boolean[] release = {false};
        Thread[] threads = new Thread[12];
        Throwable[] errors = new Throwable[12];
        for (int i = 0; i < threads.length; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                try {
                    synchronized (lock) {
                        ready[0]++;
                        while (!release[0]) lock.wait();
                        completed[0]++;
                    }
                    Thread.sleep(1);
                } catch (Throwable failure) { errors[index] = failure; }
            });
            threads[i].start();
        }
        long deadline = System.currentTimeMillis() + 5000;
        try {
            while (true) {
                synchronized (lock) { if (ready[0] == threads.length) break; }
                if (System.currentTimeMillis() > deadline) throw new IllegalStateException("Waiters failed to start");
                Thread.sleep(1);
            }
        } finally {
            synchronized (lock) { release[0] = true; lock.notifyAll(); }
        }
        for (Thread thread : threads) thread.join();
        for (Throwable failure : errors) if (failure != null) throw new IllegalStateException("Monitor waiter failed", failure);
        if (completed[0] != threads.length) throw new IllegalStateException("Lost monitor notification");
        return "WASI_MONITOR_OK async-collection wait notify-all join twelve-waiters";
    }
    public static void main(String[] args) throws InterruptedException { System.out.println(verify()); }
}
