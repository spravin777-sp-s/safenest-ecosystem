package com.safenest.parent.presentation.stubs;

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
public final class InstalledAppsViewModel_Factory implements Factory<InstalledAppsViewModel> {
  private final Provider<SupabaseDataSource> firestoreProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public InstalledAppsViewModel_Factory(Provider<SupabaseDataSource> firestoreProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreProvider = firestoreProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public InstalledAppsViewModel get() {
    return newInstance(firestoreProvider.get(), dataStoreProvider.get());
  }

  public static InstalledAppsViewModel_Factory create(
      javax.inject.Provider<SupabaseDataSource> firestoreProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new InstalledAppsViewModel_Factory(Providers.asDaggerProvider(firestoreProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static InstalledAppsViewModel_Factory create(
      Provider<SupabaseDataSource> firestoreProvider, Provider<ParentDataStore> dataStoreProvider) {
    return new InstalledAppsViewModel_Factory(firestoreProvider, dataStoreProvider);
  }

  public static InstalledAppsViewModel newInstance(SupabaseDataSource firestore,
      ParentDataStore dataStore) {
    return new InstalledAppsViewModel(firestore, dataStore);
  }
}
