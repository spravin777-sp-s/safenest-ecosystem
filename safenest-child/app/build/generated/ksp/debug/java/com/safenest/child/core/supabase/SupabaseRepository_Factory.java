package com.safenest.child.core.supabase;

import com.safenest.child.core.data.DataStoreManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class SupabaseRepository_Factory implements Factory<SupabaseRepository> {
  private final Provider<SupabaseManager> supabaseManagerProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public SupabaseRepository_Factory(Provider<SupabaseManager> supabaseManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.supabaseManagerProvider = supabaseManagerProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public SupabaseRepository get() {
    return newInstance(supabaseManagerProvider.get(), dataStoreProvider.get());
  }

  public static SupabaseRepository_Factory create(
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new SupabaseRepository_Factory(Providers.asDaggerProvider(supabaseManagerProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static SupabaseRepository_Factory create(Provider<SupabaseManager> supabaseManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new SupabaseRepository_Factory(supabaseManagerProvider, dataStoreProvider);
  }

  public static SupabaseRepository newInstance(SupabaseManager supabaseManager,
      DataStoreManager dataStore) {
    return new SupabaseRepository(supabaseManager, dataStore);
  }
}
