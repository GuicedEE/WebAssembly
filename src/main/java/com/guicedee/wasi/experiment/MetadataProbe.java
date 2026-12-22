// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import com.google.inject.TypeLiteral;
import java.io.Serializable;
import java.lang.reflect.*;
import java.util.List;

public final class MetadataProbe {
    public Parent<List<String>> reference;
    public static class Parent<T> { }
    private static class PrivateMember { }
    protected class ProtectedMember { }
    class PackageMember { }
    public interface Contract<T> { }
    public static class Child extends Parent<List<String>> implements Contract<Integer>, Serializable { }
    public static class Generic<T extends Number> extends Parent<List<? super T[]>> { }
    public static class Owner<T> { public class Member<U> { } }
    public static class Nested extends Owner<String>.Member<Integer> {
        public Nested(Owner<String> owner) { owner.super(); }
    }
    private static void require(boolean ok, String message) { if (!ok) throw new IllegalStateException(message); }
    public static String verify() throws Exception {
        for (Class<?> cls : new Class<?>[] {Integer.class, List.class}) {
            Class<?>[] rawInterfaces = cls.getInterfaces();
            Type[] genericInterfaces = cls.getGenericInterfaces();
            require(rawInterfaces.length == genericInterfaces.length, "Runtime and generic interface counts agree");
            for (int i = 0; i < rawInterfaces.length; i++) {
                Type entry = genericInterfaces[i];
                require((entry instanceof ParameterizedType p ? p.getRawType() : entry) == rawInterfaces[i],
                    "Generic interfaces describe the guest class hierarchy");
                if (cls == List.class && entry instanceof ParameterizedType p) {
                    require(p.getActualTypeArguments()[0] instanceof TypeVariable<?> v && v.getGenericDeclaration() == List.class,
                        "Intermediate interface substitution preserves the declaring type variable");
                }
            }
        }
        require(Modifier.isStatic(Parent.class.getModifiers()) && Modifier.isPublic(Parent.class.getModifiers()),
                "Public static member modifiers");
        require(Modifier.isStatic(PrivateMember.class.getModifiers()) && Modifier.isPrivate(PrivateMember.class.getModifiers()),
                "Private static member modifiers");
        require(!Modifier.isStatic(ProtectedMember.class.getModifiers()) && Modifier.isProtected(ProtectedMember.class.getModifiers()),
                "Protected non-static member modifiers");
        require((PackageMember.class.getModifiers() & (Modifier.PUBLIC | Modifier.PROTECTED | Modifier.PRIVATE | Modifier.STATIC)) == 0,
                "Package non-static member modifiers");
        require(!Modifier.isStatic(Owner.Member.class.getModifiers()) && Owner.Member.class.getDeclaringClass() == Owner.class,
                "Non-static owner member metadata");
        Type parent = Child.class.getGenericSuperclass();
        require(parent instanceof ParameterizedType p && p.getRawType() == Parent.class, "Parameterized parent");
        Type list = ((ParameterizedType) parent).getActualTypeArguments()[0];
        require(list instanceof ParameterizedType p && p.getRawType() == List.class && p.getActualTypeArguments()[0] == String.class,
                "Nested parent type argument");
        Type[] interfaces = Child.class.getGenericInterfaces();
        require(interfaces.length == 2 && interfaces[0] instanceof ParameterizedType p && p.getRawType() == Contract.class
                && p.getActualTypeArguments()[0] == Integer.class && interfaces[1] == Serializable.class, "Ordered generic and raw interfaces");
        interfaces[0] = null;
        require(Child.class.getGenericInterfaces()[0] != null, "Defensive interface array");
        var genericParent = (ParameterizedType) Generic.class.getGenericSuperclass();
        var genericList = (ParameterizedType) genericParent.getActualTypeArguments()[0];
        var wildcard = (WildcardType) genericList.getActualTypeArguments()[0];
        var component = ((GenericArrayType) wildcard.getLowerBounds()[0]).getGenericComponentType();
        require(component instanceof TypeVariable<?> v && v.getGenericDeclaration() == Generic.class
                && v.getName().equals("T") && v.getBounds()[0] == Number.class, "Bounded variable in wildcard array");
        Type nested = Nested.class.getGenericSuperclass();
        require(nested instanceof ParameterizedType member && member.getActualTypeArguments()[0] == Integer.class
                && member.getOwnerType() instanceof ParameterizedType owner && owner.getActualTypeArguments()[0] == String.class,
                "Parameterized owner type");
        Type again = Child.class.getGenericSuperclass();
        require(parent.equals(again) && again.equals(parent) && parent.hashCode() == again.hashCode(), "Type equality and hash");
        Type reflectedField = MetadataProbe.class.getField("reference").getGenericType();
        require(parent.equals(reflectedField) && reflectedField.equals(parent) && parent.hashCode() == reflectedField.hashCode(),
                "Equality and hash agree across emitted and native reflection types");
        require(Object.class.getGenericSuperclass() == null && Contract.class.getGenericSuperclass() == null
                && int.class.getGenericSuperclass() == null && void.class.getGenericSuperclass() == null
                && String[].class.getGenericSuperclass() == Object.class,
                "Root, interface, primitive and array superclass");
        Type[] arrayInterfaces = String[].class.getGenericInterfaces();
        require(int.class.getGenericInterfaces().length == 0 && void.class.getGenericInterfaces().length == 0
                && Object.class.getGenericInterfaces().length == 0 && arrayInterfaces.length == 2
                && arrayInterfaces[0] == Cloneable.class && arrayInterfaces[1] == Serializable.class,
                "Primitive, void, root and array interfaces");
        require(int.class.getAnnotatedSuperclass() == null && void.class.getAnnotatedSuperclass() == null
                && String[].class.getAnnotatedSuperclass() == null, "Primitive, void and array annotated superclass");
        Type captured = new TypeLiteral<List<String>>() { }.getType();
        require(captured instanceof ParameterizedType p && p.getRawType() == List.class && p.getActualTypeArguments()[0] == String.class,
                "Actual Guice TypeLiteral capture");
        Object[] skipped = com.google.common.collect.ImmutableSet.<Class<?>>builder()
                .add(com.google.inject.multibindings.MapBinder.class, com.google.inject.multibindings.Multibinder.class)
                .build().toArray();
        for (Object cls : skipped) {
            require(((Class<?>) cls).getName().startsWith("com.google.inject.multibindings."),
                    "Class names survive erased Guava collection/array flow");
        }
        return "WASI_METADATA_OK inheritance interfaces owner wildcard variable type-literal";
    }
    public static void main(String[] args) throws Exception {
        System.out.println(verify());
        if (args.length > 0 && args[0].equals("--wasi-limits")) {
            Runnable generated = () -> { };
            try {
                generated.getClass().getGenericSuperclass();
                throw new IllegalStateException("Missing input metadata was silently accepted");
            } catch (UnsupportedOperationException expected) {
                System.out.println("WASI_METADATA_LIMITS_OK unavailable metadata rejected");
            }
        }
    }
}
