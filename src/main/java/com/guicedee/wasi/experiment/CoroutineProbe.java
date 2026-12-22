// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import java.util.List;

/** A loop resumes both inside a try block and inside its exception handler. */
public final class CoroutineProbe {
    interface Reader { String[] read() throws InterruptedException; }
    private static String[] pause(String text, boolean fail) throws InterruptedException {
        Thread.sleep(1);
        if (fail) throw new IllegalArgumentException(text);
        return new String[] {text};
    }
    private static String collect(List<Integer> indices, Reader[] readers, String[][] parameters) throws InterruptedException {
        StringBuilder output = new StringBuilder();
        for (Integer index : indices) {
            try {
                String[] annotations = readers[index].read();
                String[] parameter = parameters[index];
                Thread.sleep(1);
                output.append(annotations[0]).append(':').append(parameter[0]).append(';');
            } catch (IllegalArgumentException error) {
                Thread.sleep(1);
                output.append(error.getMessage()).append(';');
            }
        }
        return output.toString();
    }
    public static String verify() throws Exception {
        Reader[] readers = {() -> pause("a", false), () -> pause("failed", true), () -> pause("c", false)};
        String result = collect(List.of(0, 1, 2, 0), readers, new String[][] {{"A"}, {"B"}, {"C"}});
        if (!result.equals("a:A;failed;c:C;a:A;")) throw new IllegalStateException("Resumed loop lost state: " + result);
        return "WASI_COROUTINE_OK resumed-loop exception-handler preserved-parameters";
    }
    public static void main(String[] args) throws Exception { System.out.println(verify()); }
}
