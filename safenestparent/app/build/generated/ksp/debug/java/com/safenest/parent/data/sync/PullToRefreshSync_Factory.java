package com.safenest.parent.data.sync;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.local.SafeNestDatabase;
import com.safenest.parent.data.remote.SupabaseManager;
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
public final class PullToRefreshSync_Factory implements Factory<PullToRefreshSync> {
  private final Provider<SupabaseManager> supabaseManagerProvider;

  private final Provider<SafeNestDatabase> localDbProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public PullToRefreshSync_Factory(Provider<SupabaseManager> supabaseManagerProvider,
      Provider<SafeNestDatabase> localDbProvider, Provider<ParentDataStore> dataStoreProvider) {
    this.supabaseManagerProvider = supabaseManagerProvider;
    this.localDbProvider = localDbProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public PullToRefreshSync get() {
    return newInstance(supabaseManagerProvider.get(), localDbProvider.get(), dataStoreProvider.get());
  }

  public static PullToRefreshSync_Factory create(
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider,
      javax.inject.Provider<SafeNestDatabase> localDbProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new PullToRefreshSync_Factory(Providers.asDaggerProvider(supabaseManagerProvider), Providers.asDaggerProvider(localDbProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static PullToRefreshSync_Factory create(Provider<SupabaseManager> supabaseManagerProvider,
      Provider<SafeNestDatabase> localDbProvider, Provider<ParentDataStore> dataStoreProvider) {
    return new PullToRefreshSync_Factory(supabaseManagerProvider, localDbProvider, dataStoreProvider);
  }

  public static PullToRefreshSync newInstance(SupabaseManager supabaseManager,
      SafeNestDatabase localDb, ParentDataStore dataStore) {
    return new PullToRefreshSync(supabaseManager, localDb, dataStore);
  }
}
