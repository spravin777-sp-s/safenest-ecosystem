package com.safenest.child.monitoring.device;

import android.content.Context;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.supabase.SupabaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class BrowserHistoryMonitor_Factory implements Factory<BrowserHistoryMonitor> {
  private final Provider<Context> contextProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public BrowserHistoryMonitor_Factory(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.contextProvider = contextProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
    this.dbProvider = dbProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public BrowserHistoryMonitor get() {
    return newInstance(contextProvider.get(), supabaseRepoProvider.get(), dbProvider.get(), dataStoreProvider.get());
  }

  public static BrowserHistoryMonitor_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider,
      javax.inject.Provider<SafeNestDatabase> dbProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new BrowserHistoryMonitor_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(supabaseRepoProvider), Providers.asDaggerProvider(dbProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static BrowserHistoryMonitor_Factory create(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new BrowserHistoryMonitor_Factory(contextProvider, supabaseRepoProvider, dbProvider, dataStoreProvider);
  }

  public static BrowserHistoryMonitor newInstance(Context context, SupabaseRepository supabaseRepo,
      SafeNestDatabase db, DataStoreManager dataStore) {
    return new BrowserHistoryMonitor(context, supabaseRepo, db, dataStore);
  }
}
