// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment.test;

import com.guicedee.wasi.experiment.BaselineProbe;
import com.guicedee.wasi.experiment.GuiceProbe;
import com.guicedee.wasi.experiment.GuiceMinimalProbe;
import com.guicedee.wasi.experiment.ReflectionProbe;
import com.guicedee.wasi.experiment.RuntimeProbe;
import com.guicedee.wasi.experiment.ConcurrencyProbe;
import com.guicedee.wasi.experiment.FutureProbe;
import com.guicedee.wasi.experiment.ParkingProbe;
import com.guicedee.wasi.experiment.MetadataProbe;
import com.guicedee.wasi.experiment.AnnotationMetadataProbe;
import com.guicedee.wasi.experiment.KeySetProbe;
import com.guicedee.wasi.experiment.CoroutineProbe;
import com.guicedee.wasi.experiment.PropertiesProbe;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ProbeTest {
    @Test void systemPropertiesWorkOnJvm() {
        assertEquals("WASI_PROPERTIES_OK paths override clear", PropertiesProbe.verify());
    }
    @Test @Timeout(15) void resumedLoopPreservesStateOnJvm() throws Exception {
        assertEquals("WASI_COROUTINE_OK resumed-loop exception-handler preserved-parameters", CoroutineProbe.verify());
    }
    @Test void backedKeySetWorksOnJvm() {
        assertEquals("WASI_KEYSET_OK insertion backing iteration null capacity", KeySetProbe.verify());
    }
    @Test void annotationMetadataWorksOnJvm() throws Exception {
        assertEquals("WASI_ANNOTATIONS_OK type-use nested repeatable parameters bounds defaults", AnnotationMetadataProbe.verify());
    }
    @Test void genericMetadataWorksOnJvm() throws Exception {
        assertEquals("WASI_METADATA_OK inheritance interfaces owner wildcard variable type-literal", MetadataProbe.verify());
    }
    @Test @Timeout(15) void parkingWorksOnJvm() throws Exception {
        assertEquals("WASI_PARKING_OK permits blocker timeout unpark interruption", ParkingProbe.verify());
    }
    @Test @Timeout(15) void futuresAndParkingWorkOnJvm() throws Exception {
        assertEquals("WASI_FUTURE_OK completion listeners failure cancellation delegation timeout multi-waiter interruption permits", FutureProbe.verify());
    }
    @Test void concurrencyOperationsWorkOnJvm() throws Exception {
        assertEquals("WASI_CONCURRENCY_OK queue identity-cas update-retry lock-owner cooperative-thread", ConcurrencyProbe.verify());
    }
    @Test void reflectiveOperationsWorkOnJvm() throws Exception {
        assertEquals("WASI_REFLECTION_OK constructor annotation generic-field method", ReflectionProbe.verify());
    }
    @Test void runtimeOperationsWorkOnJvm() throws Exception {
        assertEquals("WASI_RUNTIME_OK heap-gc array-clone timer", RuntimeProbe.verify());
    }
    @Test void minimalGuiceWorksOnJvm() {
        assertEquals("WASI_GUICE_MINIMAL_OK constructor", GuiceMinimalProbe.verify());
    }
    @Test void baselineWorksOnJvm() {
        assertEquals("WASI_BASELINE_OK sum=42 exception=caught", BaselineProbe.verify());
    }
    @Test void actualGuiceWorksOnJvm() {
        assertEquals("WASI_GUICE_OK constructor provider singleton scope interceptor", GuiceProbe.verify());
    }
}
