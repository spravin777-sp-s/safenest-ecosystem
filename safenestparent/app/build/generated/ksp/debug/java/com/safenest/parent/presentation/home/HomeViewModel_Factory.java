package com.safenest.parent.presentation.home;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.LogRepository;
import com.safenest.parent.data.remote.NominatimGeocoder;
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<SupabaseDataSource> firestoreDataSourceProvider;

  private final Provider<LogRepository> logRepositoryProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  private final Provider<NominatimGeocoder> geocoderProvider;

  public HomeViewModel_Factory(Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<LogRepository> logRepositoryProvider, Provider<ParentDataStore> dataStoreProvider,
      Provider<NominatimGeocoder> geocoderProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.logRepositoryProvider = logRepositoryProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.geocoderProvider = geocoderProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), logRepositoryProvider.get(), dataStoreProvider.get(), geocoderProvider.get());
  }

  public static HomeViewModel_Factory create(
      javax.inject.Provider<SupabaseDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<LogRepository> logRepositoryProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider,
      javax.inject.Provider<NominatimGeocoder> geocoderProvider) {
    return new HomeViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(logRepositoryProvider), Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(geocoderProvider));
  }

  public static HomeViewModel_Factory create(
      Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<LogRepository> logRepositoryProvider, Provider<ParentDataStore> dataStoreProvider,
      Provider<NominatimGeocoder> geocoderProvider) {
    return new HomeViewModel_Factory(firestoreDataSourceProvider, logRepositoryProvider, dataStoreProvider, geocoderProvider);
  }

  public static HomeViewModel newInstance(SupabaseDataSource firestoreDataSource,
      LogRepository logRepository, ParentDataStore dataStore, NominatimGeocoder geocoder) {
    return new HomeViewModel(firestoreDataSource, logRepository, dataStore, geocoder);
  }
}
