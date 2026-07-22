package com.safenest.parent.presentation.device;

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
public final class DeviceEventsViewModel_Factory implements Factory<DeviceEventsViewModel> {
  private final Provider<SupabaseDataSource> firestoreDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public DeviceEventsViewModel_Factory(Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public DeviceEventsViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), dataStoreProvider.get());
  }

  public static DeviceEventsViewModel_Factory create(
      javax.inject.Provider<SupabaseDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new DeviceEventsViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static DeviceEventsViewModel_Factory create(
      Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new DeviceEventsViewModel_Factory(firestoreDataSourceProvider, dataStoreProvider);
  }

  public static DeviceEventsViewModel newInstance(SupabaseDataSource firestoreDataSource,
      ParentDataStore dataStore) {
    return new DeviceEventsViewModel(firestoreDataSource, dataStore);
  }
}
