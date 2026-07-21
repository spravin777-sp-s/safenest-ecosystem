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
public final class SchedulesViewModel_Factory implements Factory<SchedulesViewModel> {
  private final Provider<FirestoreDataSource> firestoreProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public SchedulesViewModel_Factory(Provider<FirestoreDataSource> firestoreProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreProvider = firestoreProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public SchedulesViewModel get() {
    return newInstance(firestoreProvider.get(), dataStoreProvider.get());
  }

  public static SchedulesViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new SchedulesViewModel_Factory(Providers.asDaggerProvider(firestoreProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static SchedulesViewModel_Factory create(Provider<FirestoreDataSource> firestoreProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new SchedulesViewModel_Factory(firestoreProvider, dataStoreProvider);
  }

  public static SchedulesViewModel newInstance(FirestoreDataSource firestore,
      ParentDataStore dataStore) {
    return new SchedulesViewModel(firestore, dataStore);
  }
}
