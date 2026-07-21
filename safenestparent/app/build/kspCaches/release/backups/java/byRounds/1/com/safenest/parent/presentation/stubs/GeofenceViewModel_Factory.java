package com.safenest.parent.presentation.stubs;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.FirestoreDataSource;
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
public final class GeofenceViewModel_Factory implements Factory<GeofenceViewModel> {
  private final Provider<FirestoreDataSource> firestoreProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public GeofenceViewModel_Factory(Provider<FirestoreDataSource> firestoreProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreProvider = firestoreProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public GeofenceViewModel get() {
    return newInstance(firestoreProvider.get(), dataStoreProvider.get());
  }

  public static GeofenceViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new GeofenceViewModel_Factory(Providers.asDaggerProvider(firestoreProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static GeofenceViewModel_Factory create(Provider<FirestoreDataSource> firestoreProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new GeofenceViewModel_Factory(firestoreProvider, dataStoreProvider);
  }

  public static GeofenceViewModel newInstance(FirestoreDataSource firestore,
      ParentDataStore dataStore) {
    return new GeofenceViewModel(firestore, dataStore);
  }
}
