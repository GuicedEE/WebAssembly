// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.angular;

/** Console-only WASI logger. Generated signatures from the pinned Log4j API;
 * unsupported advanced operations fail explicitly. No JVM provider discovery. */
public final class AngularConsoleLogger implements org.apache.logging.log4j.Logger {
    private static final AngularConsoleLogger INSTANCE = new AngularConsoleLogger();
    public static org.apache.logging.log4j.Logger instance() { return INSTANCE; }
    private static boolean enabled(org.apache.logging.log4j.Level level) { return level.intLevel() <= org.apache.logging.log4j.Level.INFO.intLevel(); }
    private static void emit(String level, Object... values) {
        System.err.print("WASI_LOG " + level + ":");
        for(Object value:values) {
            if(value instanceof Throwable t) { System.err.println(); t.printStackTrace(); }
            else if(value instanceof org.apache.logging.log4j.message.Message m) System.err.print(" " + m.getFormattedMessage());
            else System.err.print(" " + value);
        }
        System.err.println();
    }
    @Override public void catching(org.apache.logging.log4j.Level a0, java.lang.Throwable a1) { emit("CATCHING", a0, a1); }
    @Override public void catching(java.lang.Throwable a0) { emit("CATCHING", a0); }
    @Override public void debug(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1, java.lang.Throwable a2) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1, java.lang.Throwable a2) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1, java.lang.Throwable a2) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.Object a1) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.Object a1, java.lang.Throwable a2) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object... a2) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, org.apache.logging.log4j.util.Supplier<?>... a2) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Throwable a2) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1, java.lang.Throwable a2) {  }
    @Override public void debug(org.apache.logging.log4j.message.Message a0) {  }
    @Override public void debug(org.apache.logging.log4j.message.Message a0, java.lang.Throwable a1) {  }
    @Override public void debug(org.apache.logging.log4j.util.MessageSupplier a0) {  }
    @Override public void debug(org.apache.logging.log4j.util.MessageSupplier a0, java.lang.Throwable a1) {  }
    @Override public void debug(java.lang.CharSequence a0) {  }
    @Override public void debug(java.lang.CharSequence a0, java.lang.Throwable a1) {  }
    @Override public void debug(java.lang.Object a0) {  }
    @Override public void debug(java.lang.Object a0, java.lang.Throwable a1) {  }
    @Override public void debug(java.lang.String a0) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object... a1) {  }
    @Override public void debug(java.lang.String a0, org.apache.logging.log4j.util.Supplier<?>... a1) {  }
    @Override public void debug(java.lang.String a0, java.lang.Throwable a1) {  }
    @Override public void debug(org.apache.logging.log4j.util.Supplier<?> a0) {  }
    @Override public void debug(org.apache.logging.log4j.util.Supplier<?> a0, java.lang.Throwable a1) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) {  }
    @Override public void debug(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10, java.lang.Object a11) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1, java.lang.Object a2) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) {  }
    @Override public void debug(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) {  }
    @Override public void entry() {  }
    @Override public void entry(java.lang.Object... a0) {  }
    @Override public void error(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1) { emit("ERROR", a0, a1); }
    @Override public void error(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1, java.lang.Throwable a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1) { emit("ERROR", a0, a1); }
    @Override public void error(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1, java.lang.Throwable a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1) { emit("ERROR", a0, a1); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1, java.lang.Throwable a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.Object a1) { emit("ERROR", a0, a1); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.Object a1, java.lang.Throwable a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1) { emit("ERROR", a0, a1); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object... a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, org.apache.logging.log4j.util.Supplier<?>... a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Throwable a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1) { emit("ERROR", a0, a1); }
    @Override public void error(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1, java.lang.Throwable a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(org.apache.logging.log4j.message.Message a0) { emit("ERROR", a0); }
    @Override public void error(org.apache.logging.log4j.message.Message a0, java.lang.Throwable a1) { emit("ERROR", a0, a1); }
    @Override public void error(org.apache.logging.log4j.util.MessageSupplier a0) { emit("ERROR", a0); }
    @Override public void error(org.apache.logging.log4j.util.MessageSupplier a0, java.lang.Throwable a1) { emit("ERROR", a0, a1); }
    @Override public void error(java.lang.CharSequence a0) { emit("ERROR", a0); }
    @Override public void error(java.lang.CharSequence a0, java.lang.Throwable a1) { emit("ERROR", a0, a1); }
    @Override public void error(java.lang.Object a0) { emit("ERROR", a0); }
    @Override public void error(java.lang.Object a0, java.lang.Throwable a1) { emit("ERROR", a0, a1); }
    @Override public void error(java.lang.String a0) { emit("ERROR", a0); }
    @Override public void error(java.lang.String a0, java.lang.Object... a1) { emit("ERROR", a0, a1); }
    @Override public void error(java.lang.String a0, org.apache.logging.log4j.util.Supplier<?>... a1) { emit("ERROR", a0, a1); }
    @Override public void error(java.lang.String a0, java.lang.Throwable a1) { emit("ERROR", a0, a1); }
    @Override public void error(org.apache.logging.log4j.util.Supplier<?> a0) { emit("ERROR", a0); }
    @Override public void error(org.apache.logging.log4j.util.Supplier<?> a0, java.lang.Throwable a1) { emit("ERROR", a0, a1); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3) { emit("ERROR", a0, a1, a2, a3); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) { emit("ERROR", a0, a1, a2, a3, a4); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { emit("ERROR", a0, a1, a2, a3, a4, a5); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6, a7); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
    @Override public void error(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10, java.lang.Object a11) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11); }
    @Override public void error(java.lang.String a0, java.lang.Object a1) { emit("ERROR", a0, a1); }
    @Override public void error(java.lang.String a0, java.lang.Object a1, java.lang.Object a2) { emit("ERROR", a0, a1, a2); }
    @Override public void error(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3) { emit("ERROR", a0, a1, a2, a3); }
    @Override public void error(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) { emit("ERROR", a0, a1, a2, a3, a4); }
    @Override public void error(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { emit("ERROR", a0, a1, a2, a3, a4, a5); }
    @Override public void error(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6); }
    @Override public void error(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6, a7); }
    @Override public void error(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void error(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void error(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { emit("ERROR", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
    @Override public void exit() {  }
    @Override public <R> R exit(R a0) { return a0; }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1, java.lang.Throwable a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1, java.lang.Throwable a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1, java.lang.Throwable a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.Object a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.Object a1, java.lang.Throwable a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object... a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, org.apache.logging.log4j.util.Supplier<?>... a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Throwable a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1, java.lang.Throwable a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(org.apache.logging.log4j.message.Message a0) { emit("FATAL", a0); }
    @Override public void fatal(org.apache.logging.log4j.message.Message a0, java.lang.Throwable a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(org.apache.logging.log4j.util.MessageSupplier a0) { emit("FATAL", a0); }
    @Override public void fatal(org.apache.logging.log4j.util.MessageSupplier a0, java.lang.Throwable a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(java.lang.CharSequence a0) { emit("FATAL", a0); }
    @Override public void fatal(java.lang.CharSequence a0, java.lang.Throwable a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(java.lang.Object a0) { emit("FATAL", a0); }
    @Override public void fatal(java.lang.Object a0, java.lang.Throwable a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(java.lang.String a0) { emit("FATAL", a0); }
    @Override public void fatal(java.lang.String a0, java.lang.Object... a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(java.lang.String a0, org.apache.logging.log4j.util.Supplier<?>... a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(java.lang.String a0, java.lang.Throwable a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(org.apache.logging.log4j.util.Supplier<?> a0) { emit("FATAL", a0); }
    @Override public void fatal(org.apache.logging.log4j.util.Supplier<?> a0, java.lang.Throwable a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3) { emit("FATAL", a0, a1, a2, a3); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) { emit("FATAL", a0, a1, a2, a3, a4); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { emit("FATAL", a0, a1, a2, a3, a4, a5); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6, a7); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
    @Override public void fatal(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10, java.lang.Object a11) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1) { emit("FATAL", a0, a1); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1, java.lang.Object a2) { emit("FATAL", a0, a1, a2); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3) { emit("FATAL", a0, a1, a2, a3); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) { emit("FATAL", a0, a1, a2, a3, a4); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { emit("FATAL", a0, a1, a2, a3, a4, a5); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6, a7); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void fatal(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { emit("FATAL", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
    @Override public org.apache.logging.log4j.Level getLevel() { return org.apache.logging.log4j.Level.INFO; }
    @Override public <MF extends org.apache.logging.log4j.message.MessageFactory> MF getMessageFactory() { throw new UnsupportedOperationException("Unsupported console logger operation: getMessageFactory"); }
    @Override public org.apache.logging.log4j.message.FlowMessageFactory getFlowMessageFactory() { throw new UnsupportedOperationException("Unsupported console logger operation: getFlowMessageFactory"); }
    @Override public java.lang.String getName() { return "wasi-angular"; }
    @Override public void info(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1) { emit("INFO", a0, a1); }
    @Override public void info(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1, java.lang.Throwable a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1) { emit("INFO", a0, a1); }
    @Override public void info(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1, java.lang.Throwable a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1) { emit("INFO", a0, a1); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1, java.lang.Throwable a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.Object a1) { emit("INFO", a0, a1); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.Object a1, java.lang.Throwable a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1) { emit("INFO", a0, a1); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object... a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, org.apache.logging.log4j.util.Supplier<?>... a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Throwable a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1) { emit("INFO", a0, a1); }
    @Override public void info(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1, java.lang.Throwable a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(org.apache.logging.log4j.message.Message a0) { emit("INFO", a0); }
    @Override public void info(org.apache.logging.log4j.message.Message a0, java.lang.Throwable a1) { emit("INFO", a0, a1); }
    @Override public void info(org.apache.logging.log4j.util.MessageSupplier a0) { emit("INFO", a0); }
    @Override public void info(org.apache.logging.log4j.util.MessageSupplier a0, java.lang.Throwable a1) { emit("INFO", a0, a1); }
    @Override public void info(java.lang.CharSequence a0) { emit("INFO", a0); }
    @Override public void info(java.lang.CharSequence a0, java.lang.Throwable a1) { emit("INFO", a0, a1); }
    @Override public void info(java.lang.Object a0) { emit("INFO", a0); }
    @Override public void info(java.lang.Object a0, java.lang.Throwable a1) { emit("INFO", a0, a1); }
    @Override public void info(java.lang.String a0) { emit("INFO", a0); }
    @Override public void info(java.lang.String a0, java.lang.Object... a1) { emit("INFO", a0, a1); }
    @Override public void info(java.lang.String a0, org.apache.logging.log4j.util.Supplier<?>... a1) { emit("INFO", a0, a1); }
    @Override public void info(java.lang.String a0, java.lang.Throwable a1) { emit("INFO", a0, a1); }
    @Override public void info(org.apache.logging.log4j.util.Supplier<?> a0) { emit("INFO", a0); }
    @Override public void info(org.apache.logging.log4j.util.Supplier<?> a0, java.lang.Throwable a1) { emit("INFO", a0, a1); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3) { emit("INFO", a0, a1, a2, a3); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) { emit("INFO", a0, a1, a2, a3, a4); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { emit("INFO", a0, a1, a2, a3, a4, a5); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { emit("INFO", a0, a1, a2, a3, a4, a5, a6); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { emit("INFO", a0, a1, a2, a3, a4, a5, a6, a7); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { emit("INFO", a0, a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { emit("INFO", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { emit("INFO", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
    @Override public void info(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10, java.lang.Object a11) { emit("INFO", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11); }
    @Override public void info(java.lang.String a0, java.lang.Object a1) { emit("INFO", a0, a1); }
    @Override public void info(java.lang.String a0, java.lang.Object a1, java.lang.Object a2) { emit("INFO", a0, a1, a2); }
    @Override public void info(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3) { emit("INFO", a0, a1, a2, a3); }
    @Override public void info(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) { emit("INFO", a0, a1, a2, a3, a4); }
    @Override public void info(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { emit("INFO", a0, a1, a2, a3, a4, a5); }
    @Override public void info(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { emit("INFO", a0, a1, a2, a3, a4, a5, a6); }
    @Override public void info(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { emit("INFO", a0, a1, a2, a3, a4, a5, a6, a7); }
    @Override public void info(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { emit("INFO", a0, a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void info(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { emit("INFO", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void info(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { emit("INFO", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
    @Override public boolean isDebugEnabled() { return false; }
    @Override public boolean isDebugEnabled(org.apache.logging.log4j.Marker a0) { return false; }
    @Override public boolean isEnabled(org.apache.logging.log4j.Level a0) { return enabled(a0); }
    @Override public boolean isEnabled(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1) { return enabled(a0); }
    @Override public boolean isErrorEnabled() { return true; }
    @Override public boolean isErrorEnabled(org.apache.logging.log4j.Marker a0) { return true; }
    @Override public boolean isFatalEnabled() { return true; }
    @Override public boolean isFatalEnabled(org.apache.logging.log4j.Marker a0) { return true; }
    @Override public boolean isInfoEnabled() { return true; }
    @Override public boolean isInfoEnabled(org.apache.logging.log4j.Marker a0) { return true; }
    @Override public boolean isTraceEnabled() { return false; }
    @Override public boolean isTraceEnabled(org.apache.logging.log4j.Marker a0) { return false; }
    @Override public boolean isWarnEnabled() { return true; }
    @Override public boolean isWarnEnabled(org.apache.logging.log4j.Marker a0) { return true; }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, org.apache.logging.log4j.message.Message a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, org.apache.logging.log4j.message.Message a2, java.lang.Throwable a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, org.apache.logging.log4j.util.MessageSupplier a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, org.apache.logging.log4j.util.MessageSupplier a2, java.lang.Throwable a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.CharSequence a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.CharSequence a2, java.lang.Throwable a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.Object a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.Object a2, java.lang.Throwable a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object... a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, org.apache.logging.log4j.util.Supplier<?>... a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Throwable a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, org.apache.logging.log4j.util.Supplier<?> a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, org.apache.logging.log4j.util.Supplier<?> a2, java.lang.Throwable a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.message.Message a1) { if(enabled(a0)) emit(a0.toString(), a1); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.message.Message a1, java.lang.Throwable a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.util.MessageSupplier a1) { if(enabled(a0)) emit(a0.toString(), a1); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.util.MessageSupplier a1, java.lang.Throwable a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.CharSequence a1) { if(enabled(a0)) emit(a0.toString(), a1); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.CharSequence a1, java.lang.Throwable a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.Object a1) { if(enabled(a0)) emit(a0.toString(), a1); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.Object a1, java.lang.Throwable a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1) { if(enabled(a0)) emit(a0.toString(), a1); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object... a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, org.apache.logging.log4j.util.Supplier<?>... a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Throwable a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.util.Supplier<?> a1) { if(enabled(a0)) emit(a0.toString(), a1); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.util.Supplier<?> a1, java.lang.Throwable a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3, java.lang.Object a4) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10, java.lang.Object a11) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11); }
    @Override public void log(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10, java.lang.Object a11, java.lang.Object a12) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11, a12); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2) { if(enabled(a0)) emit(a0.toString(), a1, a2); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
    @Override public void log(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10, java.lang.Object a11) { if(enabled(a0)) emit(a0.toString(), a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11); }
    @Override public void printf(org.apache.logging.log4j.Level a0, org.apache.logging.log4j.Marker a1, java.lang.String a2, java.lang.Object... a3) { throw new UnsupportedOperationException("Unsupported console logger operation: printf"); }
    @Override public void printf(org.apache.logging.log4j.Level a0, java.lang.String a1, java.lang.Object... a2) { throw new UnsupportedOperationException("Unsupported console logger operation: printf"); }
    @Override public <T extends java.lang.Throwable> T throwing(org.apache.logging.log4j.Level a0, T a1) { emit("THROWING", a0, a1); return a1; }
    @Override public <T extends java.lang.Throwable> T throwing(T a0) { emit("THROWING", a0); return a0; }
    @Override public void trace(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1, java.lang.Throwable a2) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1, java.lang.Throwable a2) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1, java.lang.Throwable a2) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.Object a1) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.Object a1, java.lang.Throwable a2) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object... a2) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, org.apache.logging.log4j.util.Supplier<?>... a2) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Throwable a2) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1, java.lang.Throwable a2) {  }
    @Override public void trace(org.apache.logging.log4j.message.Message a0) {  }
    @Override public void trace(org.apache.logging.log4j.message.Message a0, java.lang.Throwable a1) {  }
    @Override public void trace(org.apache.logging.log4j.util.MessageSupplier a0) {  }
    @Override public void trace(org.apache.logging.log4j.util.MessageSupplier a0, java.lang.Throwable a1) {  }
    @Override public void trace(java.lang.CharSequence a0) {  }
    @Override public void trace(java.lang.CharSequence a0, java.lang.Throwable a1) {  }
    @Override public void trace(java.lang.Object a0) {  }
    @Override public void trace(java.lang.Object a0, java.lang.Throwable a1) {  }
    @Override public void trace(java.lang.String a0) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object... a1) {  }
    @Override public void trace(java.lang.String a0, org.apache.logging.log4j.util.Supplier<?>... a1) {  }
    @Override public void trace(java.lang.String a0, java.lang.Throwable a1) {  }
    @Override public void trace(org.apache.logging.log4j.util.Supplier<?> a0) {  }
    @Override public void trace(org.apache.logging.log4j.util.Supplier<?> a0, java.lang.Throwable a1) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) {  }
    @Override public void trace(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10, java.lang.Object a11) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1, java.lang.Object a2) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) {  }
    @Override public void trace(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) {  }
    @Override public org.apache.logging.log4j.message.EntryMessage traceEntry() { throw new UnsupportedOperationException("Unsupported console logger operation: traceEntry"); }
    @Override public org.apache.logging.log4j.message.EntryMessage traceEntry(java.lang.String a0, java.lang.Object... a1) { throw new UnsupportedOperationException("Unsupported console logger operation: traceEntry"); }
    @Override public org.apache.logging.log4j.message.EntryMessage traceEntry(org.apache.logging.log4j.util.Supplier<?>... a0) { throw new UnsupportedOperationException("Unsupported console logger operation: traceEntry"); }
    @Override public org.apache.logging.log4j.message.EntryMessage traceEntry(java.lang.String a0, org.apache.logging.log4j.util.Supplier<?>... a1) { throw new UnsupportedOperationException("Unsupported console logger operation: traceEntry"); }
    @Override public org.apache.logging.log4j.message.EntryMessage traceEntry(org.apache.logging.log4j.message.Message a0) { throw new UnsupportedOperationException("Unsupported console logger operation: traceEntry"); }
    @Override public void traceExit() { throw new UnsupportedOperationException("Unsupported console logger operation: traceExit"); }
    @Override public <R> R traceExit(R a0) { throw new UnsupportedOperationException("Unsupported console logger operation: traceExit"); }
    @Override public <R> R traceExit(java.lang.String a0, R a1) { throw new UnsupportedOperationException("Unsupported console logger operation: traceExit"); }
    @Override public void traceExit(org.apache.logging.log4j.message.EntryMessage a0) { throw new UnsupportedOperationException("Unsupported console logger operation: traceExit"); }
    @Override public <R> R traceExit(org.apache.logging.log4j.message.EntryMessage a0, R a1) { throw new UnsupportedOperationException("Unsupported console logger operation: traceExit"); }
    @Override public <R> R traceExit(org.apache.logging.log4j.message.Message a0, R a1) { throw new UnsupportedOperationException("Unsupported console logger operation: traceExit"); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1) { emit("WARN", a0, a1); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.message.Message a1, java.lang.Throwable a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1) { emit("WARN", a0, a1); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.MessageSupplier a1, java.lang.Throwable a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1) { emit("WARN", a0, a1); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.CharSequence a1, java.lang.Throwable a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.Object a1) { emit("WARN", a0, a1); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.Object a1, java.lang.Throwable a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1) { emit("WARN", a0, a1); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object... a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, org.apache.logging.log4j.util.Supplier<?>... a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Throwable a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1) { emit("WARN", a0, a1); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, org.apache.logging.log4j.util.Supplier<?> a1, java.lang.Throwable a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(org.apache.logging.log4j.message.Message a0) { emit("WARN", a0); }
    @Override public void warn(org.apache.logging.log4j.message.Message a0, java.lang.Throwable a1) { emit("WARN", a0, a1); }
    @Override public void warn(org.apache.logging.log4j.util.MessageSupplier a0) { emit("WARN", a0); }
    @Override public void warn(org.apache.logging.log4j.util.MessageSupplier a0, java.lang.Throwable a1) { emit("WARN", a0, a1); }
    @Override public void warn(java.lang.CharSequence a0) { emit("WARN", a0); }
    @Override public void warn(java.lang.CharSequence a0, java.lang.Throwable a1) { emit("WARN", a0, a1); }
    @Override public void warn(java.lang.Object a0) { emit("WARN", a0); }
    @Override public void warn(java.lang.Object a0, java.lang.Throwable a1) { emit("WARN", a0, a1); }
    @Override public void warn(java.lang.String a0) { emit("WARN", a0); }
    @Override public void warn(java.lang.String a0, java.lang.Object... a1) { emit("WARN", a0, a1); }
    @Override public void warn(java.lang.String a0, org.apache.logging.log4j.util.Supplier<?>... a1) { emit("WARN", a0, a1); }
    @Override public void warn(java.lang.String a0, java.lang.Throwable a1) { emit("WARN", a0, a1); }
    @Override public void warn(org.apache.logging.log4j.util.Supplier<?> a0) { emit("WARN", a0); }
    @Override public void warn(org.apache.logging.log4j.util.Supplier<?> a0, java.lang.Throwable a1) { emit("WARN", a0, a1); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3) { emit("WARN", a0, a1, a2, a3); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) { emit("WARN", a0, a1, a2, a3, a4); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { emit("WARN", a0, a1, a2, a3, a4, a5); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { emit("WARN", a0, a1, a2, a3, a4, a5, a6); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { emit("WARN", a0, a1, a2, a3, a4, a5, a6, a7); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { emit("WARN", a0, a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { emit("WARN", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { emit("WARN", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
    @Override public void warn(org.apache.logging.log4j.Marker a0, java.lang.String a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10, java.lang.Object a11) { emit("WARN", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10, a11); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1) { emit("WARN", a0, a1); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1, java.lang.Object a2) { emit("WARN", a0, a1, a2); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3) { emit("WARN", a0, a1, a2, a3); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4) { emit("WARN", a0, a1, a2, a3, a4); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5) { emit("WARN", a0, a1, a2, a3, a4, a5); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6) { emit("WARN", a0, a1, a2, a3, a4, a5, a6); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7) { emit("WARN", a0, a1, a2, a3, a4, a5, a6, a7); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8) { emit("WARN", a0, a1, a2, a3, a4, a5, a6, a7, a8); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9) { emit("WARN", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9); }
    @Override public void warn(java.lang.String a0, java.lang.Object a1, java.lang.Object a2, java.lang.Object a3, java.lang.Object a4, java.lang.Object a5, java.lang.Object a6, java.lang.Object a7, java.lang.Object a8, java.lang.Object a9, java.lang.Object a10) { emit("WARN", a0, a1, a2, a3, a4, a5, a6, a7, a8, a9, a10); }
}
