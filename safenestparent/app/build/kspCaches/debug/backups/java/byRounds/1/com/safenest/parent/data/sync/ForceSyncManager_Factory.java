package com.safenest.parent.data.sync;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.local.SafeNestDatabase;
import com.safenest.parent.data.remote.FcmDataSource;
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
public final class ForceSyncManager_Factory implements Factory<ForceSyncManager> {
  private final Provider<SupabaseManager> supabaseManagerProvider;

  private final Provider<FcmDataSource> fcmDataSourceProvider;

  private final Provider<SafeNestDatabase> localDbProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public ForceSyncManager_Factory(Provider<SupabaseManager> supabaseManagerProvider,
      Provider<FcmDataSource> fcmDataSourceProvider, Provider<SafeNestDatabase> localDbProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.supabaseManagerProvider = supabaseManagerProvider;
    this.fcmDataSourceProvider = fcmDataSourceProvider;
    this.localDbProvider = localDbProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public ForceSyncManager get() {
    return newInstance(supabaseManagerProvider.get(), fcmDataSourceProvider.get(), localDbProvider.get(), dataStoreProvider.get());
  }

  public static ForceSyncManager_Factory create(
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider,
      javax.inject.Provider<FcmDataSource> fcmDataSourceProvider,
      javax.inject.Provider<SafeNestDatabase> localDbProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new ForceSyncManager_Factory(Providers.asDaggerProvider(supabaseManagerProvider), Providers.asDaggerProvider(fcmDataSourceProvider), Providers.asDaggerProvider(localDbProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static ForceSyncManager_Factory create(Provider<SupabaseManager> supabaseManagerProvider,
      Provider<FcmDataSource> fcmDataSourceProvider, Provider<SafeNestDatabase> localDbProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new ForceSyncManager_Factory(supabaseManagerProvider, fcmDataSourceProvider, localDbProvider, dataStoreProvider);
  }

  public static ForceSyncManager newInstance(SupabaseManager supabaseManager,
      FcmDataSource fcmDataSource, SafeNestDatabase localDb, ParentDataStore dataStore) {
    return new ForceSyncManager(supabaseManager, fcmDataSource, localDb, dataStore);
  }
}
