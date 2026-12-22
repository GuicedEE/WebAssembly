// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

/** System-property initialization must not require a host filesystem. */
public final class PropertiesProbe {
    public static String verify() {
        for (String key : new String[] {"user.home", "java.io.tmpdir"}) {
            String value = System.getProperty(key);
            if (value == null || value.isEmpty()) throw new IllegalStateException("Missing guest path: " + key);
        }
        String key = "guicedee.wasi.property-probe";
        String previous = System.setProperty(key, "guest");
        try {
            if (!System.getProperty(key).equals("guest") || !System.clearProperty(key).equals("guest")
                    || !System.getProperty(key, "fallback").equals("fallback")) {
                throw new IllegalStateException("Property override/clear contract");
            }
        } finally {
            if (previous != null) System.setProperty(key, previous);
        }
        return "WASI_PROPERTIES_OK paths override clear";
    }
    public static void main(String[] args) {
        System.out.println(verify());
        if (args.length == 2) {
            if (!System.getProperty("user.home").equals(args[0]) || !System.getProperty("java.io.tmpdir").equals(args[1])) {
                throw new IllegalStateException("Guest path configuration was not preserved");
            }
            System.out.println("WASI_PROPERTIES_PATHS_OK");
        }
    }
}
