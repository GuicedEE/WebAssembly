// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.List;

public final class AnnotationMetadataProbe {
    public enum Level { ONE, TWO }
    @Retention(RetentionPolicy.RUNTIME) public @interface Nested { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE)
    public @interface Mark {
        String value(); int number() default 7; Class<?> type() default String.class;
        long wide() default 0x12345678fedcba98L;
        Level level() default Level.ONE; int[] codes() default {1, 2}; Nested nested() default @Nested("nested");
    }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.PARAMETER)
    public @interface Name { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) @Repeatable(Tags.class)
    public @interface Tag { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE)
    public @interface Tags { Tag[] value(); }
    public static class Base<T> { }
    public static class Model extends @Mark("super") Base<@Mark("super-argument") String> {
        public @Mark("field") List<@Mark("element") String @Mark("array") []> values;
        public @Tag("one") @Tag("two") String tagged;
        public Model(@Name("constructor") @Mark("constructor-type") final String input) { }
        public <M extends @Mark("bound") Comparable<M>> void accept(
                @Name("method") @Mark("method-type") M input, String... rest) { }
    }
    private static void require(boolean ok, String message) { if (!ok) throw new IllegalStateException(message); }
    private static void mark(AnnotatedType type, String value) {
        Mark mark = type.getAnnotation(Mark.class);
        require(mark != null && value.equals(mark.value()) && mark.number() == 7 && mark.type() == String.class
                && mark.wide() == 0x12345678fedcba98L && mark.level() == Level.ONE && mark.codes()[1] == 2 && "nested".equals(mark.nested().value()),
                "Type annotation values: " + value);
        int[] codes = mark.codes(); codes[0] = 99;
        require(mark.codes()[0] == 1, "Annotation member arrays are defensive");
        Annotation[] annotations = type.getAnnotations(); annotations[0] = null;
        require(type.getAnnotation(Mark.class) != null, "Annotation arrays are defensive");
    }
    public static String verify() throws Exception {
        AnnotatedType superclass = Model.class.getAnnotatedSuperclass();
        mark(superclass, "super");
        mark(((AnnotatedParameterizedType) superclass).getAnnotatedActualTypeArguments()[0], "super-argument");
        AnnotatedType field = Model.class.getField("values").getAnnotatedType();
        mark(field, "field");
        var array = (AnnotatedArrayType) ((AnnotatedParameterizedType) field).getAnnotatedActualTypeArguments()[0];
        mark(array, "array"); mark(array.getAnnotatedGenericComponentType(), "element");
        Mark first = field.getAnnotation(Mark.class);
        Mark second = Model.class.getField("values").getAnnotatedType().getAnnotation(Mark.class);
        require(first.equals(second) && second.equals(first) && first.hashCode() == second.hashCode(), "Annotation equality and hash");
        Tag[] tags = Model.class.getField("tagged").getAnnotatedType().getAnnotationsByType(Tag.class);
        require(tags.length == 2 && tags[0].value().equals("one") && tags[1].value().equals("two"), "Repeatable type annotations");

        Constructor<Model> constructor = Model.class.getDeclaredConstructor(String.class);
        require(constructor.getName().equals(Model.class.getName()), "Constructor binary name");
        Parameter parameter = constructor.getParameters()[0];
        require(parameter.isNamePresent() && parameter.getName().equals("input") && Modifier.isFinal(parameter.getModifiers()), "Parameter name and modifiers");
        require(parameter.getDeclaringExecutable().equals(constructor) && parameter.getType() == String.class
                && !parameter.isImplicit() && !parameter.isSynthetic() && !parameter.isVarArgs(), "Parameter identity and flags");
        require(parameter.getAnnotation(Name.class).value().equals("constructor"), "Declaration qualifier retained");
        require(parameter.getAnnotation(Mark.class) == null, "Type-use annotation is not a declaration annotation");
        require(parameter.equals(constructor.getParameters()[0]) && parameter.hashCode() == constructor.getParameters()[0].hashCode(), "Parameter equality and hash");
        mark(parameter.getAnnotatedType(), "constructor-type");
        mark(constructor.getAnnotatedParameterTypes()[0], "constructor-type");
        Method method = Model.class.getDeclaredMethod("accept", Comparable.class, String[].class);
        Parameter[] parameters = method.getParameters();
        require(parameters.length == 2 && parameters[0].getParameterizedType() instanceof TypeVariable<?> variable
                && variable.getGenericDeclaration().equals(method) && variable.getName().equals("M") && parameters[1].isVarArgs(), "Method generic parameter and varargs");
        require(parameters[0].getAnnotation(Name.class).value().equals("method"), "Method declaration annotation");
        mark(method.getAnnotatedParameterTypes()[0], "method-type");
        AnnotatedType[] bounds = ((AnnotatedTypeVariable) method.getAnnotatedParameterTypes()[0]).getAnnotatedBounds();
        mark(bounds[0], "bound");
        require(((AnnotatedParameterizedType) bounds[0]).getAnnotatedActualTypeArguments()[0] instanceof AnnotatedTypeVariable,
                "Recursive annotated variable bound");
        require(Mark.class.getDeclaredMethod("number").getDefaultValue().equals(7)
                && Mark.class.getDeclaredMethod("type").getDefaultValue() == String.class
                && Mark.class.getDeclaredMethod("level").getDefaultValue() == Level.ONE
                && ((Nested) Mark.class.getDeclaredMethod("nested").getDefaultValue()).value().equals("nested"), "Annotation defaults");
        int[] defaults = (int[]) Mark.class.getDeclaredMethod("codes").getDefaultValue(); defaults[0] = 99;
        require(((int[]) Mark.class.getDeclaredMethod("codes").getDefaultValue())[0] == 1, "Default arrays are defensive");
        require(Mark.class.getDeclaredMethod("value").getDefaultValue() == null && method.getDefaultValue() == null,
                "Absent and non-annotation defaults are null");
        require(Object.class.getAnnotatedSuperclass() == null && Name.class.getAnnotatedSuperclass() == null,
                "Absent annotated superclass");
        return "WASI_ANNOTATIONS_OK type-use nested repeatable parameters bounds defaults";
    }
    public static void main(String[] args) throws Exception { System.out.println(verify()); }
}
