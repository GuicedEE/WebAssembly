// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

/** Packed native monitor references must survive collection and relocation. */
public final class MonitorGcProbe {
    private static Object trash;
    public static void main(String[] args) {
        Object[] locks = {new Object(), new Object[2], new int[2]};
        for (Object lock : locks) {
            int identity = System.identityHashCode(lock);
            synchronized (lock) {
                synchronized (lock) {
                    for (int n = 0; n < 3; n++) {
                        System.gc();
                        for (int i = 0; i < 200; i++) trash = new byte[128];
                        lock.notifyAll();
                        if (System.identityHashCode(lock) != identity) throw new AssertionError("Monitor identity changed");
                    }
                }
                lock.notifyAll();
            }
            synchronized (lock) { lock.notifyAll(); }
        }
        System.out.println("WASI_MONITOR_GC_OK object reference-array primitive-array recursive ownership identity");
    }
}
