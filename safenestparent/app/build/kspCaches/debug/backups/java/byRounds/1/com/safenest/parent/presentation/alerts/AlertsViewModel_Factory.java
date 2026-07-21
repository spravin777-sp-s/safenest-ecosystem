package com.safenest.parent.presentation.alerts;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.SupabaseDataSource;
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
public final class AlertsViewModel_Factory implements Factory<AlertsViewModel> {
  private final Provider<SupabaseDataSource> firestoreDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public AlertsViewModel_Factory(Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public AlertsViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), dataStoreProvider.get());
  }

  public static AlertsViewModel_Factory create(
      javax.inject.Provider<SupabaseDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new AlertsViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static AlertsViewModel_Factory create(
      Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new AlertsViewModel_Factory(firestoreDataSourceProvider, dataStoreProvider);
  }

  public static AlertsViewModel newInstance(SupabaseDataSource firestoreDataSource,
      ParentDataStore dataStore) {
    return new AlertsViewModel(firestoreDataSource, dataStore);
  }
}
