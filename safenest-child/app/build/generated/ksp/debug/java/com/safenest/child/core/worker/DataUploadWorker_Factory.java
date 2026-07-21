package com.safenest.child.core.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.supabase.SupabaseRepository;
import com.safenest.child.data.remote.CloudinaryManager;
import dagger.internal.DaggerGenerated;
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
public final class DataUploadWorker_Factory {
  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  public DataUploadWorker_Factory(Provider<SafeNestDatabase> dbProvider,
      Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider) {
    this.dbProvider = dbProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
  }

  public DataUploadWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, dbProvider.get(), supabaseRepoProvider.get(), dataStoreProvider.get(), cloudinaryManagerProvider.get());
  }

  public static DataUploadWorker_Factory create(javax.inject.Provider<SafeNestDatabase> dbProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider,
      javax.inject.Provider<CloudinaryManager> cloudinaryManagerProvider) {
    return new DataUploadWorker_Factory(Providers.asDaggerProvider(dbProvider), Providers.asDaggerProvider(supabaseRepoProvider), Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(cloudinaryManagerProvider));
  }

  public static DataUploadWorker_Factory create(Provider<SafeNestDatabase> dbProvider,
      Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider) {
    return new DataUploadWorker_Factory(dbProvider, supabaseRepoProvider, dataStoreProvider, cloudinaryManagerProvider);
  }

  public static DataUploadWorker newInstance(Context context, WorkerParameters params,
      SafeNestDatabase db, SupabaseRepository supabaseRepo, DataStoreManager dataStore,
      CloudinaryManager cloudinaryManager) {
    return new DataUploadWorker(context, params, db, supabaseRepo, dataStore, cloudinaryManager);
  }
}
