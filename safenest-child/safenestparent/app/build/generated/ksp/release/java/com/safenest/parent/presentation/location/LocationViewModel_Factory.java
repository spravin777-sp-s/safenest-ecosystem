package com.safenest.parent.presentation.location;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.FirestoreDataSource;
import com.safenest.parent.data.remote.NominatimGeocoder;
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
public final class LocationViewModel_Factory implements Factory<LocationViewModel> {
  private final Provider<FirestoreDataSource> firestoreDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  private final Provider<NominatimGeocoder> geocoderProvider;

  public LocationViewModel_Factory(Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider, Provider<NominatimGeocoder> geocoderProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.geocoderProvider = geocoderProvider;
  }

  @Override
  public LocationViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), dataStoreProvider.get(), geocoderProvider.get());
  }

  public static LocationViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider,
      javax.inject.Provider<NominatimGeocoder> geocoderProvider) {
    return new LocationViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(geocoderProvider));
  }

  public static LocationViewModel_Factory create(
      Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider, Provider<NominatimGeocoder> geocoderProvider) {
    return new LocationViewModel_Factory(firestoreDataSourceProvider, dataStoreProvider, geocoderProvider);
  }

  public static LocationViewModel newInstance(FirestoreDataSource firestoreDataSource,
      ParentDataStore dataStore, NominatimGeocoder geocoder) {
    return new LocationViewModel(firestoreDataSource, dataStore, geocoder);
  }
}
