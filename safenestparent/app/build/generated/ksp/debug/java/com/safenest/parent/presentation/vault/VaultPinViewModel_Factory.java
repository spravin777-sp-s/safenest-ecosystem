package com.safenest.parent.presentation.vault;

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
public final class VaultPinViewModel_Factory implements Factory<VaultPinViewModel> {
  private final Provider<SupabaseDataSource> supabaseDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public VaultPinViewModel_Factory(Provider<SupabaseDataSource> supabaseDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.supabaseDataSourceProvider = supabaseDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public VaultPinViewModel get() {
    return newInstance(supabaseDataSourceProvider.get(), dataStoreProvider.get());
  }

  public static VaultPinViewModel_Factory create(
      javax.inject.Provider<SupabaseDataSource> supabaseDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new VaultPinViewModel_Factory(Providers.asDaggerProvider(supabaseDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static VaultPinViewModel_Factory create(
      Provider<SupabaseDataSource> supabaseDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new VaultPinViewModel_Factory(supabaseDataSourceProvider, dataStoreProvider);
  }

  public static VaultPinViewModel newInstance(SupabaseDataSource supabaseDataSource,
      ParentDataStore dataStore) {
    return new VaultPinViewModel(supabaseDataSource, dataStore);
  }
}
