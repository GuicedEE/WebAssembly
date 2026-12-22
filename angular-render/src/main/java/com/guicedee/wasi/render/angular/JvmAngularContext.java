// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.angular;

import com.google.inject.Injector;
import com.guicedee.client.IGuiceContext;
import com.guicedee.client.services.IDefaultService;
import com.guicedee.client.services.IGuiceConfig;
import com.guicedee.client.services.lifecycle.IGuicePreDestroy;
import com.guicedee.client.services.lifecycle.IGuicePreStartup;
import io.github.classgraph.ScanResult;
import io.vertx.core.Future;
import java.util.ServiceLoader;
import java.util.Set;

/** Lets the stock JVM generator use actual Guice without starting a server/scanner. */
public final class JvmAngularContext implements IGuiceContext {
    private final Injector injector;
    public JvmAngularContext(Injector injector) { this.injector=injector; }
    public Injector inject() { return injector; }
    public Future<Void> getLoadingFinished() { throw unsupported(); }
    public IGuiceConfig<?> getConfig() { throw unsupported(); }
    public ScanResult getScanResult() { throw unsupported(); }
    public void destroy() { }
    public boolean isBuildingInjector() { return false; }
    public <T extends IDefaultService<T>> Set<T> getLoader(Class<T> type, ServiceLoader<T> loader) { throw unsupported(); }
    public <T extends IDefaultService<T>> Set<T> getLoader(Class<T> type, boolean flag, ServiceLoader<T> loader) { throw unsupported(); }
    public Set<IGuicePreDestroy> loadPreDestroyServices() { throw unsupported(); }
    public Set<IGuicePreStartup> loadPreStartupServices() { throw unsupported(); }
    private static UnsupportedOperationException unsupported() { return new UnsupportedOperationException("Outside closed component generation profile"); }
}
