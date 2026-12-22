// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.angular;

import com.jwebmp.core.base.angular.client.annotations.angular.NgApp;
import com.jwebmp.core.base.angular.services.NGApplication;

@NgApp(value="wasi-angular-probe", bootComponent=AngularInventory.class)
public final class ProbeApp extends NGApplication<ProbeApp> { }
