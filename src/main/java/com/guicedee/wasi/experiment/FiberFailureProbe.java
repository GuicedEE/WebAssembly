// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

/** A caught interruption must not poison later successful asynchronous calls. */
public final class FiberFailureProbe {
    public static String verify() throws InterruptedException {
        int caught = 0;
        for (int i = 0; i < 3; i++) {
            Thread.currentThread().interrupt();
            try { Thread.sleep(1); throw new IllegalStateException("Interruption ignored"); }
            catch (InterruptedException expected) { caught++; }
            if (Thread.currentThread().isInterrupted()) throw new IllegalStateException("Interrupt flag not consumed");
            Thread.sleep(1);
        }
        boolean[] completed = {false};
        Thread worker = new Thread(() -> completed[0] = true);
        worker.start(); worker.join();
        if (caught != 3 || !completed[0]) throw new IllegalStateException("Recovery or subsequent join failed");
        return "WASI_FIBER_FAILURE_OK repeated-interruption recovery sleep join";
    }
    public static void main(String[] args) throws InterruptedException { System.out.println(verify()); }
}
