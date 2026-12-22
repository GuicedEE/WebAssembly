// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

/** Compaction must preserve the alignment expected by C 64-bit array access. */
public final class ArrayGcProbe {
    private static Object junk;
    private static int identity;
    public static void main(String[] args) {
        for (int n=0;n<12;n++) {
            junk = new byte[5]; identity ^= System.identityHashCode(junk);
            long[] longs = {0x123456789abcdef0L, -42L, Long.MAX_VALUE};
            double[] values = {12.0, 15.5, -0.0, Double.MIN_VALUE};
            String before = Double.toString(15.5);
            junk = null; System.gc();
            if (longs[0]!=0x123456789abcdef0L || longs[1]!=-42L || longs[2]!=Long.MAX_VALUE)
                throw new AssertionError("long array changed after GC");
            if (values[0]!=12 || values[1]!=15.5 || Double.doubleToRawLongBits(values[2])!=Long.MIN_VALUE
                    || Double.doubleToRawLongBits(values[3])!=1L)
                throw new AssertionError("double array changed after GC");
            if (!before.equals("15.5") || !Double.toString(15.5).equals(before) || !Double.toString(12).equals("12.0"))
                throw new AssertionError("decimal tables changed after GC");
        }
        System.out.println("WASI_ARRAY_GC_OK long double signed-zero subnormal decimal-tables twelve-collections");
    }
}
