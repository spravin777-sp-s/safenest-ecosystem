package com.safenest.parent.presentation.controls;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.FcmDataSource;
import com.safenest.parent.data.remote.FirebaseManager;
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
public final class ControlsViewModel_Factory implements Factory<ControlsViewModel> {
  private final Provider<FirestoreDataSource> firestoreDataSourceProvider;

  private final Provider<FcmDataSource> fcmDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  private final Provider<FirebaseManager> firebaseProvider;

  public ControlsViewModel_Factory(Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<FcmDataSource> fcmDataSourceProvider, Provider<ParentDataStore> dataStoreProvider,
      Provider<FirebaseManager> firebaseProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.fcmDataSourceProvider = fcmDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.firebaseProvider = firebaseProvider;
  }

  @Override
  public ControlsViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), fcmDataSourceProvider.get(), dataStoreProvider.get(), firebaseProvider.get());
  }

  public static ControlsViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<FcmDataSource> fcmDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider,
      javax.inject.Provider<FirebaseManager> firebaseProvider) {
    return new ControlsViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(fcmDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(firebaseProvider));
  }

  public static ControlsViewModel_Factory create(
      Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<FcmDataSource> fcmDataSourceProvider, Provider<ParentDataStore> dataStoreProvider,
      Provider<FirebaseManager> firebaseProvider) {
    return new ControlsViewModel_Factory(firestoreDataSourceProvider, fcmDataSourceProvider, dataStoreProvider, firebaseProvider);
  }

  public static ControlsViewModel newInstance(FirestoreDataSource firestoreDataSource,
      FcmDataSource fcmDataSource, ParentDataStore dataStore, FirebaseManager firebase) {
    return new ControlsViewModel(firestoreDataSource, fcmDataSource, dataStore, firebase);
  }
}
