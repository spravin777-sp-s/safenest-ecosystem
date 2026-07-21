package com.safenest.parent.presentation.rules;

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
public final class RulesViewModel_Factory implements Factory<RulesViewModel> {
  private final Provider<FirestoreDataSource> firestoreDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  private final Provider<FcmDataSource> fcmDataSourceProvider;

  private final Provider<FirebaseManager> firebaseManagerProvider;

  public RulesViewModel_Factory(Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider, Provider<FcmDataSource> fcmDataSourceProvider,
      Provider<FirebaseManager> firebaseManagerProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.fcmDataSourceProvider = fcmDataSourceProvider;
    this.firebaseManagerProvider = firebaseManagerProvider;
  }

  @Override
  public RulesViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), dataStoreProvider.get(), fcmDataSourceProvider.get(), firebaseManagerProvider.get());
  }

  public static RulesViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider,
      javax.inject.Provider<FcmDataSource> fcmDataSourceProvider,
      javax.inject.Provider<FirebaseManager> firebaseManagerProvider) {
    return new RulesViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(fcmDataSourceProvider), Providers.asDaggerProvider(firebaseManagerProvider));
  }

  public static RulesViewModel_Factory create(
      Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider, Provider<FcmDataSource> fcmDataSourceProvider,
      Provider<FirebaseManager> firebaseManagerProvider) {
    return new RulesViewModel_Factory(firestoreDataSourceProvider, dataStoreProvider, fcmDataSourceProvider, firebaseManagerProvider);
  }

  public static RulesViewModel newInstance(FirestoreDataSource firestoreDataSource,
      ParentDataStore dataStore, FcmDataSource fcmDataSource, FirebaseManager firebaseManager) {
    return new RulesViewModel(firestoreDataSource, dataStore, fcmDataSource, firebaseManager);
  }
}
