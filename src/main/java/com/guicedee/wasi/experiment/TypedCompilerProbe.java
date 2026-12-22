// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;

/** Reduced C-generator regressions exposed by Guice/Jackson composition. */
public final class TypedCompilerProbe {
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Tag { String value(); }
    public static final class Target {
        public Target(@Tag("items") List<String> items) { }
        public <T> T unregisteredHelper(T value) { return value; }
    }
    public static void main(String[] args) throws Exception {
        var constructor = Target.class.getConstructor(List.class);
        if (!((Tag) constructor.getParameterAnnotations()[0][0]).value().equals("items"))
            throw new AssertionError("Annotated parameter");
        if (!constructor.getGenericParameterTypes()[0].getTypeName().contains("java.lang.String"))
            throw new AssertionError("Generic parameter");
        if (!new Target(List.of()).unregisteredHelper("direct-call").equals("direct-call"))
            throw new AssertionError("Non-reflective helper");
        if (!constructor.getAnnotatedParameterTypes()[0].getType().getTypeName().contains("java.lang.String"))
            throw new AssertionError("Selected member metadata");
        double[] doubles = {Double.MIN_VALUE, -0.0, 15.5};
        float[] floats = {0.5f, -12.25f};
        int[] ints = {7, 42};
        long[] longs = {9007199254740993L, Long.MAX_VALUE};
        long bits = 0;
        for (double value : doubles) { Thread.sleep(1); bits ^= Double.doubleToLongBits(value); }
        if (bits != (1L ^ Long.MIN_VALUE ^ Double.doubleToLongBits(15.5))) throw new AssertionError("double state");
        float sum = 0;
        for (float value : floats) { Thread.sleep(1); sum += value; }
        if (sum != -11.75f) throw new AssertionError("float state");
        int total = 0;
        for (int value : ints) { Thread.sleep(1); total += value; }
        if (total != 49) throw new AssertionError("int state");
        long combined = 0;
        for (long value : longs) { Thread.sleep(1); combined ^= value; }
        if (combined != (9007199254740993L ^ Long.MAX_VALUE)) throw new AssertionError("long state");
        System.out.println("WASI_TYPED_COMPILER_OK annotated-generics primitive-arrays suspension");
    }
}
