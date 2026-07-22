package com.safenest.child.core.commands.handlers;

import android.app.admin.DevicePolicyManager;
import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class WipeDataCommandHandler_Factory implements Factory<WipeDataCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<DevicePolicyManager> devicePolicyManagerProvider;

  public WipeDataCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<DevicePolicyManager> devicePolicyManagerProvider) {
    this.contextProvider = contextProvider;
    this.devicePolicyManagerProvider = devicePolicyManagerProvider;
  }

  @Override
  public WipeDataCommandHandler get() {
    return newInstance(contextProvider.get(), devicePolicyManagerProvider.get());
  }

  public static WipeDataCommandHandler_Factory create(
      javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<DevicePolicyManager> devicePolicyManagerProvider) {
    return new WipeDataCommandHandler_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(devicePolicyManagerProvider));
  }

  public static WipeDataCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<DevicePolicyManager> devicePolicyManagerProvider) {
    return new WipeDataCommandHandler_Factory(contextProvider, devicePolicyManagerProvider);
  }

  public static WipeDataCommandHandler newInstance(Context context,
      DevicePolicyManager devicePolicyManager) {
    return new WipeDataCommandHandler(context, devicePolicyManager);
  }
}
