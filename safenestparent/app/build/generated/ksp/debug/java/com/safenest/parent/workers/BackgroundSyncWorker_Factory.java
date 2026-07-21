package com.safenest.parent.workers;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.FirestoreDataSource;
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
public final class BackgroundSyncWorker_Factory {
  private final Provider<ParentDataStore> dataStoreProvider;

  private final Provider<FirestoreDataSource> firestoreDataSourceProvider;

  public BackgroundSyncWorker_Factory(Provider<ParentDataStore> dataStoreProvider,
      Provider<FirestoreDataSource> firestoreDataSourceProvider) {
    this.dataStoreProvider = dataStoreProvider;
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
  }

  public BackgroundSyncWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, dataStoreProvider.get(), firestoreDataSourceProvider.get());
  }

  public static BackgroundSyncWorker_Factory create(
      javax.inject.Provider<ParentDataStore> dataStoreProvider,
      javax.inject.Provider<FirestoreDataSource> firestoreDataSourceProvider) {
    return new BackgroundSyncWorker_Factory(Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(firestoreDataSourceProvider));
  }

  public static BackgroundSyncWorker_Factory create(Provider<ParentDataStore> dataStoreProvider,
      Provider<FirestoreDataSource> firestoreDataSourceProvider) {
    return new BackgroundSyncWorker_Factory(dataStoreProvider, firestoreDataSourceProvider);
  }

  public static BackgroundSyncWorker newInstance(Context context, WorkerParameters params,
      ParentDataStore dataStore, FirestoreDataSource firestoreDataSource) {
    return new BackgroundSyncWorker(context, params, dataStore, firestoreDataSource);
  }
}
