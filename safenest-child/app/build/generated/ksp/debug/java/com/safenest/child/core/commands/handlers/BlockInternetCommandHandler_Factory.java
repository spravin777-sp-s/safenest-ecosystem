package com.safenest.child.core.commands.handlers;

import android.content.Context;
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
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class BlockInternetCommandHandler_Factory implements Factory<BlockInternetCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public BlockInternetCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public BlockInternetCommandHandler get() {
    return newInstance(contextProvider.get(), dataStoreProvider.get(), supabaseRepoProvider.get());
  }

  public static BlockInternetCommandHandler_Factory create(
      javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new BlockInternetCommandHandler_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static BlockInternetCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new BlockInternetCommandHandler_Factory(contextProvider, dataStoreProvider, supabaseRepoProvider);
  }

  public static BlockInternetCommandHandler newInstance(Context context, DataStoreManager dataStore,
      SupabaseRepository supabaseRepo) {
    return new BlockInternetCommandHandler(context, dataStore, supabaseRepo);
  }
}
