// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

/** Isolate parking semantics from Guava and the compiler's future call graph. */
public final class ParkingProbe {
    private static final class Parker implements Runnable {
        volatile boolean release;
        volatile boolean finished;
        volatile boolean interrupted;
        @Override public void run() {
            while (!release && !Thread.currentThread().isInterrupted()) LockSupport.park(this);
            interrupted = Thread.currentThread().isInterrupted();
            finished = true;
        }
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
    private static void awaitPark(Thread thread, Object blocker) throws InterruptedException {
        long start = System.nanoTime();
        while (LockSupport.getBlocker(thread) != blocker) {
            if (System.nanoTime() - start > TimeUnit.SECONDS.toNanos(3)) {
                throw new IllegalStateException("Thread did not park");
            }
            Thread.sleep(1);
        }
    }
    public static String verify() throws Exception {
        Object blocker = new Object();
        Thread current = Thread.currentThread();
        LockSupport.setCurrentBlocker(blocker);
        require(LockSupport.getBlocker(current) == blocker, "Explicit blocker");
        LockSupport.setCurrentBlocker(null);
        LockSupport.unpark(null);
        LockSupport.unpark(current);
        LockSupport.parkNanos(0);
        LockSupport.park(blocker);
        require(LockSupport.getBlocker(current) == null, "Pre-issued permit and cleared blocker");

        LockSupport.parkNanos(blocker, TimeUnit.MILLISECONDS.toNanos(2));
        LockSupport.parkUntil(blocker, System.currentTimeMillis() + 2);
        require(LockSupport.getBlocker(current) == null, "Timed park clears blocker");
        current.interrupt();
        LockSupport.park(blocker);
        require(current.isInterrupted() && Thread.interrupted(), "Park preserves interrupt flag");

        var released = new Parker();
        Thread releasedThread = new Thread(released);
        releasedThread.start();
        awaitPark(releasedThread, released);
        require(!released.finished, "Blocked until released");
        released.release = true;
        LockSupport.unpark(releasedThread);
        releasedThread.join();
        require(released.finished && !released.interrupted && LockSupport.getBlocker(releasedThread) == null,
                "Unpark wakes the target and clears blocker");

        var interrupted = new Parker();
        Thread interruptedThread = new Thread(interrupted);
        interruptedThread.start();
        awaitPark(interruptedThread, interrupted);
        interruptedThread.interrupt();
        interruptedThread.join();
        require(interrupted.finished && interrupted.interrupted && LockSupport.getBlocker(interruptedThread) == null,
                "Interrupt wakes the target and preserves flag");
        return "WASI_PARKING_OK permits blocker timeout unpark interruption";
    }
    public static void main(String[] args) throws Exception { System.out.println(verify()); }
}
