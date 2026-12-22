// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import com.google.common.util.concurrent.SettableFuture;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;

/** Real Guava futures and the same parking assertions on JVM and cooperative WASI. */
public final class FutureProbe {
    private static final class Result implements Runnable {
        final SettableFuture<String> future;
        volatile String value;
        volatile Throwable failure;
        volatile boolean interrupted;
        Result(SettableFuture<String> future) { this.future = future; }
        @Override public void run() {
            try { value = future.get(); }
            catch (InterruptedException expected) { interrupted = !Thread.currentThread().isInterrupted(); }
            catch (Throwable error) { failure = error; }
        }
    }
    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
    private static void await(BooleanSupplier ready) throws InterruptedException {
        long start = System.nanoTime();
        while (!ready.getAsBoolean()) {
            if (System.nanoTime() - start > TimeUnit.SECONDS.toNanos(3)) {
                throw new IllegalStateException("Cooperative thread did not reach its parking point");
            }
            Thread.sleep(1);
        }
    }
    public static String verify() throws Exception {
        var listeners = new AtomicInteger();
        var completed = SettableFuture.<String>create();
        completed.addListener(listeners::incrementAndGet, Runnable::run);
        require(!completed.isDone() && !completed.isCancelled(), "Initial future state");
        require(completed.set("complete") && !completed.set("wrong"), "Completion occurs once");
        require(completed.isDone() && "complete".equals(completed.get()), "Completed value");
        require(!completed.cancel(true), "Completed future cannot be cancelled");
        completed.addListener(listeners::incrementAndGet, Runnable::run);
        require(listeners.get() == 2, "Listeners before and after completion");

        var failed = SettableFuture.<String>create();
        var cause = new IllegalArgumentException("expected failure");
        require(failed.setException(cause), "Exceptional completion");
        try { failed.get(); throw new IllegalStateException("Missing ExecutionException"); }
        catch (ExecutionException expected) { require(expected.getCause() == cause, "Original exception cause"); }

        var cancelled = SettableFuture.<String>create();
        require(cancelled.cancel(true) && cancelled.isDone() && cancelled.isCancelled(), "Cancellation state");
        require(!cancelled.set("late"), "Cancellation preserves terminal state");
        try { cancelled.get(); throw new IllegalStateException("Missing CancellationException"); }
        catch (CancellationException expected) { }

        var delegated = SettableFuture.<String>create();
        var delegate = SettableFuture.<String>create();
        require(delegated.setFuture(delegate) && !delegated.isDone(), "Pending delegation");
        delegate.set("delegated");
        require("delegated".equals(delegated.get()), "Delegated completion");
        var cancelledDelegate = SettableFuture.<String>create();
        var cancellingOwner = SettableFuture.<String>create();
        cancellingOwner.setFuture(cancelledDelegate);
        require(cancellingOwner.cancel(true) && cancelledDelegate.isCancelled(), "Cancellation propagates to delegate");

        var timed = SettableFuture.<String>create();
        try { timed.get(2, TimeUnit.MILLISECONDS); throw new IllegalStateException("Missing timeout"); }
        catch (TimeoutException expected) { require(!timed.isDone(), "Timeout does not complete future"); }

        var pending = SettableFuture.<String>create();
        var first = new Result(pending);
        var second = new Result(pending);
        Thread firstThread = new Thread(first);
        Thread secondThread = new Thread(second);
        firstThread.start();
        secondThread.start();
        await(() -> LockSupport.getBlocker(firstThread) == pending && LockSupport.getBlocker(secondThread) == pending);
        pending.set("awakened");
        firstThread.join();
        secondThread.join();
        require(first.failure == null && second.failure == null
                && "awakened".equals(first.value) && "awakened".equals(second.value), "Wake both Guava future waiters");

        var failingWaiter = new Result(SettableFuture.create());
        Thread failingThread = new Thread(failingWaiter);
        failingThread.start();
        await(() -> LockSupport.getBlocker(failingThread) == failingWaiter.future);
        failingWaiter.future.setException(cause);
        failingThread.join();
        require(failingWaiter.failure instanceof ExecutionException && failingWaiter.failure.getCause() == cause,
                "Exceptional completion wakes waiter with original cause");

        var cancellingWaiter = new Result(SettableFuture.create());
        Thread cancellingThread = new Thread(cancellingWaiter);
        cancellingThread.start();
        await(() -> LockSupport.getBlocker(cancellingThread) == cancellingWaiter.future);
        cancellingWaiter.future.cancel(false);
        cancellingThread.join();
        require(cancellingWaiter.failure instanceof CancellationException, "Cancellation wakes waiter");

        var interruptible = SettableFuture.<String>create();
        var interruption = new Result(interruptible);
        Thread interruptedThread = new Thread(interruption);
        interruptedThread.start();
        await(() -> LockSupport.getBlocker(interruptedThread) == interruptible);
        interruptedThread.interrupt();
        interruptedThread.join();
        require(interruption.interrupted && interruption.failure == null && !interruptible.isDone(), "Interrupted get clears flag without cancelling");

        ParkingProbe.verify();

        return "WASI_FUTURE_OK completion listeners failure cancellation delegation timeout multi-waiter interruption permits";
    }
    public static void main(String[] args) throws Exception { System.out.println(verify()); }
}
