// SPDX-License-Identifier: Apache-2.0
import java.util.*;
import org.teavm.classlib.java.util.concurrent.TCopyOnWriteArraySet;

/** Compares the collection operations used by Angular configuration to the JDK. */
public final class CopyOnWriteSetCheck {
    private static List<Object> exercise(Set<String> values) {
        List<Object> result=new ArrayList<>();
        result.add(values.add("a"));result.add(values.add("a"));values.add(null);
        Iterator<String> before=values.iterator();
        values.addAll(Arrays.asList("b",null,"c","b"));values.remove("a");
        List<String> snapshot=new ArrayList<>();before.forEachRemaining(snapshot::add);result.add(snapshot);
        try { before.remove();throw new AssertionError("Mutable snapshot"); }
        catch(UnsupportedOperationException expected) { result.add("immutable iterator"); }
        result.add(values.removeIf(Objects::isNull));
        List<String> unchanged=new ArrayList<>(values);
        try { values.removeIf(v->{throw new IllegalArgumentException("predicate failure");}); }
        catch(IllegalArgumentException expected) { result.add("predicate failure"); }
        if(!new ArrayList<>(values).equals(unchanged)) throw new AssertionError("Failed mutation published");
        result.add(values.retainAll(List.of("b","d")));result.add(new ArrayList<>(values));
        result.add(values.removeAll(List.of("b")));values.clear();result.add(values.isEmpty());
        return result;
    }
    public static void main(String[] args) {
        var standard=exercise(new java.util.concurrent.CopyOnWriteArraySet<String>());
        var portable=exercise(new TCopyOnWriteArraySet<String>());
        if(!standard.equals(portable)) throw new AssertionError(standard+" != "+portable);
        System.out.println("COPY_ON_WRITE_SET_OK snapshot duplicate null bulk predicate-failure cleanup");
    }
}
