package com.safenest.parent.presentation.settings;

import com.safenest.parent.data.local.ParentDataStore;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<FirestoreDataSource> firestoreDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  private final Provider<FirebaseManager> firebaseProvider;

  public SettingsViewModel_Factory(Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider, Provider<FirebaseManager> firebaseProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.firebaseProvider = firebaseProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), dataStoreProvider.get(), firebaseProvider.get());
  }

  public static SettingsViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider,
      javax.inject.Provider<FirebaseManager> firebaseProvider) {
    return new SettingsViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(firebaseProvider));
  }

  public static SettingsViewModel_Factory create(
      Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider, Provider<FirebaseManager> firebaseProvider) {
    return new SettingsViewModel_Factory(firestoreDataSourceProvider, dataStoreProvider, firebaseProvider);
  }

  public static SettingsViewModel newInstance(FirestoreDataSource firestoreDataSource,
      ParentDataStore dataStore, FirebaseManager firebase) {
    return new SettingsViewModel(firestoreDataSource, dataStore, firebase);
  }
}
