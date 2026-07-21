package com.safenest.child.monitoring.appusage;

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
public final class AppUsageMonitor_Factory implements Factory<AppUsageMonitor> {
  private final Provider<Context> contextProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public AppUsageMonitor_Factory(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.contextProvider = contextProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
    this.dbProvider = dbProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public AppUsageMonitor get() {
    return newInstance(contextProvider.get(), supabaseRepoProvider.get(), dbProvider.get(), dataStoreProvider.get());
  }

  public static AppUsageMonitor_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider,
      javax.inject.Provider<SafeNestDatabase> dbProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new AppUsageMonitor_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(supabaseRepoProvider), Providers.asDaggerProvider(dbProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static AppUsageMonitor_Factory create(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new AppUsageMonitor_Factory(contextProvider, supabaseRepoProvider, dbProvider, dataStoreProvider);
  }

  public static AppUsageMonitor newInstance(Context context, SupabaseRepository supabaseRepo,
      SafeNestDatabase db, DataStoreManager dataStore) {
    return new AppUsageMonitor(context, supabaseRepo, db, dataStore);
  }
}
