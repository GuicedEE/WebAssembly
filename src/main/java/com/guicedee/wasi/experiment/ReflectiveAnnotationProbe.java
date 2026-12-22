// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import java.lang.annotation.*;

/** No direct calls to annotation getters: their storage must survive reflection. */
public final class ReflectiveAnnotationProbe {
    @Retention(RetentionPolicy.RUNTIME) public @interface Label {
        String value(); int number() default 7; boolean enabled() default true;
    }
    @Label("reflected-only") public static class Subject { }
    public static void main(String[] args) throws Exception {
        Object annotation = Subject.class.getAnnotation(Label.class);
        String[] names = {"value", "number", "enabled"};
        Object[] expected = {"reflected-only", 7, true};
        for (int i = 0; i < names.length; i++) {
            Object actual = Label.class.getDeclaredMethod(names[i]).invoke(annotation);
            if (!expected[i].equals(actual)) throw new AssertionError(names[i] + ": " + actual);
        }
        System.out.println("WASI_REFLECTIVE_ANNOTATION_OK string integer boolean defaults");
    }
}
