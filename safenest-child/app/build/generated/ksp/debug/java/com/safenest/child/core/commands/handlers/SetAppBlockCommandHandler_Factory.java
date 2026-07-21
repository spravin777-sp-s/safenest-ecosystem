package com.safenest.child.core.commands.handlers;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.supabase.SupabaseRepository;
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
public final class SetAppBlockCommandHandler_Factory implements Factory<SetAppBlockCommandHandler> {
  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public SetAppBlockCommandHandler_Factory(Provider<DataStoreManager> dataStoreProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    this.dataStoreProvider = dataStoreProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public SetAppBlockCommandHandler get() {
    return newInstance(dataStoreProvider.get(), supabaseRepoProvider.get());
  }

  public static SetAppBlockCommandHandler_Factory create(
      javax.inject.Provider<DataStoreManager> dataStoreProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new SetAppBlockCommandHandler_Factory(Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static SetAppBlockCommandHandler_Factory create(
      Provider<DataStoreManager> dataStoreProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new SetAppBlockCommandHandler_Factory(dataStoreProvider, supabaseRepoProvider);
  }

  public static SetAppBlockCommandHandler newInstance(DataStoreManager dataStore,
      SupabaseRepository supabaseRepo) {
    return new SetAppBlockCommandHandler(dataStore, supabaseRepo);
  }
}
