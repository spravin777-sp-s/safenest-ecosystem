package com.safenest.child.monitoring.device;

import android.content.Context;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.storage.SupabaseStorageManager;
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
public final class AppInstallMonitor_Factory implements Factory<AppInstallMonitor> {
  private final Provider<Context> contextProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  private final Provider<SupabaseStorageManager> storageManagerProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public AppInstallMonitor_Factory(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<SupabaseStorageManager> storageManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.contextProvider = contextProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
    this.storageManagerProvider = storageManagerProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public AppInstallMonitor get() {
    return newInstance(contextProvider.get(), supabaseRepoProvider.get(), storageManagerProvider.get(), dataStoreProvider.get());
  }

  public static AppInstallMonitor_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider,
      javax.inject.Provider<SupabaseStorageManager> storageManagerProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new AppInstallMonitor_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(supabaseRepoProvider), Providers.asDaggerProvider(storageManagerProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static AppInstallMonitor_Factory create(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<SupabaseStorageManager> storageManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new AppInstallMonitor_Factory(contextProvider, supabaseRepoProvider, storageManagerProvider, dataStoreProvider);
  }

  public static AppInstallMonitor newInstance(Context context, SupabaseRepository supabaseRepo,
      SupabaseStorageManager storageManager, DataStoreManager dataStore) {
    return new AppInstallMonitor(context, supabaseRepo, storageManager, dataStore);
  }
}
