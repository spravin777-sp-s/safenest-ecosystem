package com.safenest.child.core.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.safenest.child.core.data.DataStoreManager;
import dagger.internal.DaggerGenerated;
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
public final class WatchdogWorker_Factory {
  private final Provider<DataStoreManager> dataStoreProvider;

  public WatchdogWorker_Factory(Provider<DataStoreManager> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  public WatchdogWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, dataStoreProvider.get());
  }

  public static WatchdogWorker_Factory create(
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new WatchdogWorker_Factory(Providers.asDaggerProvider(dataStoreProvider));
  }

  public static WatchdogWorker_Factory create(Provider<DataStoreManager> dataStoreProvider) {
    return new WatchdogWorker_Factory(dataStoreProvider);
  }

  public static WatchdogWorker newInstance(Context context, WorkerParameters params,
      DataStoreManager dataStore) {
    return new WatchdogWorker(context, params, dataStore);
  }
}
