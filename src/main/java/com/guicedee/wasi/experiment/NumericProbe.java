// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

/** Reduced regression for the class library's floating-point round trips. */
public final class NumericProbe {
    public static void main(String[] args) {
        boolean correct = true;
        for (double value : new double[] {0.0, -0.0, 0.125, -12345.5, Double.MIN_VALUE, -Double.MIN_VALUE,
                Double.MIN_NORMAL, Double.longBitsToDouble(0x000fffffffffffffL), Double.MAX_VALUE}) {
            String text = Double.toString(value);
            double restored = Double.parseDouble(text);
            System.out.println("NUMERIC text=" + text + " bits=" + Long.toHexString(Double.doubleToLongBits(value))
                + " parsed=" + Long.toHexString(Double.doubleToLongBits(restored))
                + " fast=" + Long.toHexString(Double.doubleToLongBits(tools.jackson.core.io.NumberInput.parseDouble(text, true))));
            correct &= Double.doubleToLongBits(value) == Double.doubleToLongBits(restored);
            correct &= Double.doubleToLongBits(value) == Double.doubleToLongBits(tools.jackson.core.io.NumberInput.parseDouble(text, true));
        }
        if (args.length > 0) com.guicedee.wasi.runtime.NativeLog.flush();
        if (!correct) throw new AssertionError("Binary64 round trip lost bits");
        if (Double.doubleToLongBits(Double.parseDouble("2.47e-324")) != 0
            || Double.doubleToLongBits(Double.parseDouble("2.48e-324")) != 1) throw new AssertionError("Subnormal rounding boundary");
        System.out.println("WASI_NUMERIC_OK subnormal signed-zero extrema rounding");
        if (args.length > 0) com.guicedee.wasi.runtime.NativeLog.flush();
    }
}
