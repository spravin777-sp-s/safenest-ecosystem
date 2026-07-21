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
public final class SosCenterViewModel_Factory implements Factory<SosCenterViewModel> {
  private final Provider<FirestoreDataSource> firestoreProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public SosCenterViewModel_Factory(Provider<FirestoreDataSource> firestoreProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreProvider = firestoreProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public SosCenterViewModel get() {
    return newInstance(firestoreProvider.get(), dataStoreProvider.get());
  }

  public static SosCenterViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new SosCenterViewModel_Factory(Providers.asDaggerProvider(firestoreProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static SosCenterViewModel_Factory create(Provider<FirestoreDataSource> firestoreProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new SosCenterViewModel_Factory(firestoreProvider, dataStoreProvider);
  }

  public static SosCenterViewModel newInstance(FirestoreDataSource firestore,
      ParentDataStore dataStore) {
    return new SosCenterViewModel(firestore, dataStore);
  }
}
