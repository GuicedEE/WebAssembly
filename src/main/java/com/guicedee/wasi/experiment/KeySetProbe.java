// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public final class KeySetProbe {
    private static void require(boolean ok, String message) { if (!ok) throw new IllegalStateException(message); }
    public static String verify() {
        var keys = ConcurrentHashMap.<String>newKeySet();
        require(keys.add("one") && !keys.add("one") && keys.addAll(List.of("two", "three")) && keys.size() == 3,
                "Set insertion and duplicate handling");
        require(keys.getMappedValue() == Boolean.TRUE && keys.getMap().get("one") == Boolean.TRUE, "Mapped values");
        keys.getMap().put("four", Boolean.TRUE);
        require(keys.contains("four") && keys.remove("two") && !keys.getMap().containsKey("two"), "Backed view changes");
        var iterator = keys.iterator();
        String first = iterator.next(); iterator.remove();
        require(!keys.contains(first), "Iterator removal updates map");
        keys.add("five");
        while (iterator.hasNext()) require(iterator.next() != null, "Weak iteration survives mutation");
        try { keys.add(null); throw new IllegalStateException("Null key accepted"); } catch (NullPointerException expected) { }
        try { keys.contains(null); throw new IllegalStateException("Null lookup accepted"); } catch (NullPointerException expected) { }
        try { ConcurrentHashMap.newKeySet(-1); throw new IllegalStateException("Negative capacity accepted"); } catch (IllegalArgumentException expected) { }
        require(ConcurrentHashMap.newKeySet(0).isEmpty(), "Zero initial capacity");
        keys.clear(); require(keys.getMap().isEmpty(), "Clear updates backing map");
        return "WASI_KEYSET_OK insertion backing iteration null capacity";
    }
    public static void main(String[] args) { System.out.println(verify()); }
}
