package com.safenest.parent.presentation.sos;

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
public final class GlobalSosViewModel_Factory implements Factory<GlobalSosViewModel> {
  private final Provider<SupabaseDataSource> firestoreDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public GlobalSosViewModel_Factory(Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public GlobalSosViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), dataStoreProvider.get());
  }

  public static GlobalSosViewModel_Factory create(
      javax.inject.Provider<SupabaseDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new GlobalSosViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static GlobalSosViewModel_Factory create(
      Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new GlobalSosViewModel_Factory(firestoreDataSourceProvider, dataStoreProvider);
  }

  public static GlobalSosViewModel newInstance(SupabaseDataSource firestoreDataSource,
      ParentDataStore dataStore) {
    return new GlobalSosViewModel(firestoreDataSource, dataStore);
  }
}
