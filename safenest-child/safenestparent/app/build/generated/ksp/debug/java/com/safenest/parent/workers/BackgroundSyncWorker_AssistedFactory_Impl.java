package com.safenest.parent.workers;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class BackgroundSyncWorker_AssistedFactory_Impl implements BackgroundSyncWorker_AssistedFactory {
  private final BackgroundSyncWorker_Factory delegateFactory;

  BackgroundSyncWorker_AssistedFactory_Impl(BackgroundSyncWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public BackgroundSyncWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<BackgroundSyncWorker_AssistedFactory> create(
      BackgroundSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new BackgroundSyncWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<BackgroundSyncWorker_AssistedFactory> createFactoryProvider(
      BackgroundSyncWorker_Factory delegateFactory) {
    return InstanceFactory.create(new BackgroundSyncWorker_AssistedFactory_Impl(delegateFactory));
  }
}
