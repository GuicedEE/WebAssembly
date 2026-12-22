// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment.test;

import com.guicedee.wasi.experiment.GuiceScopeProbe;
import com.guicedee.wasi.experiment.MonitorProbe;
import com.guicedee.wasi.experiment.FiberFailureProbe;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

@Timeout(20)
class GuiceScopeProbeTest {
    @Test void caughtAsyncFailuresDoNotPoisonLaterRequests() throws Exception {
        org.junit.jupiter.api.Assertions.assertEquals("WASI_FIBER_FAILURE_OK repeated-interruption recovery sleep join", FiberFailureProbe.verify());
    }
    @Test void monitorQueueIsIndependentOfAsyncCollections() throws Exception {
        org.junit.jupiter.api.Assertions.assertEquals("WASI_MONITOR_OK async-collection wait notify-all join twelve-waiters", MonitorProbe.verify());
    }
    @Test void providersAndSingletons() { GuiceScopeProbe.verifyProvidersAndSingletons(); }
    @Test void requestLifecycle() { GuiceScopeProbe.verifyScopeLifecycle(); }
    @Test void provisioningFailures() { GuiceScopeProbe.verifyProvisionFailures(); }
    @Test void cleanupFailures() throws Exception { GuiceScopeProbe.verifyCleanupFailures(); }
    @Test void overlappingRequests() throws Exception { GuiceScopeProbe.verifyThreadIsolation(); }
}
