package com.safenest.parent.workers;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.safenest.parent.data.local.ParentDataStore;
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
public final class LogCleanupWorker_Factory {
  private final Provider<ParentDataStore> dataStoreProvider;

  public LogCleanupWorker_Factory(Provider<ParentDataStore> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  public LogCleanupWorker get(Context context, WorkerParameters workerParams) {
    return newInstance(context, workerParams, dataStoreProvider.get());
  }

  public static LogCleanupWorker_Factory create(
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new LogCleanupWorker_Factory(Providers.asDaggerProvider(dataStoreProvider));
  }

  public static LogCleanupWorker_Factory create(Provider<ParentDataStore> dataStoreProvider) {
    return new LogCleanupWorker_Factory(dataStoreProvider);
  }

  public static LogCleanupWorker newInstance(Context context, WorkerParameters workerParams,
      ParentDataStore dataStore) {
    return new LogCleanupWorker(context, workerParams, dataStore);
  }
}
