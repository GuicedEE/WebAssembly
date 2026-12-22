// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import java.lang.annotation.*;

/** Deep vtables use sysinitclass in TeaVM C; their metadata must have static lifetime. */
public final class DeepReflectionProbe {
    @Retention(RetentionPolicy.RUNTIME) public @interface Tag { String value(); }
    public static class A { }
    public static class B extends A { }
    public static class C extends B { }
    public static class D extends C { }
    public static class E extends D { }
    public static class F extends E { }
    public static class G extends F { }
    public static class H extends G { }
    public static class I extends H { }
    public static class J extends I { }
    @Tag("left") public static class Left<T> extends J { }
    @Tag("right") public static class Right<T> extends J { }
    public static void main(String[] args) {
        Object[] values = {new Left<String>(), new Right<Integer>()};
        for (int i = 0; i < 32; i++) {
            for (int n = 0; n < values.length; n++) {
                var type = values[n].getClass();
                Tag tag = type.getAnnotation(Tag.class);
                if (tag == null || !tag.value().equals(n == 0 ? "left" : "right"))
                    throw new AssertionError("Deep annotation lifetime: " + type.getName());
                if (type.getTypeParameters().length != 1 || !type.getTypeParameters()[0].getName().equals("T"))
                    throw new AssertionError("Deep type-parameter lifetime");
            }
        }
        System.out.println("WASI_DEEP_REFLECTION_OK annotations generic-parameters stable-lifetime");
    }
}
