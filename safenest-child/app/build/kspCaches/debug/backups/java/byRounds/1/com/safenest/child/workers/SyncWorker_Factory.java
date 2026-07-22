package com.safenest.child.workers;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.supabase.SupabaseManager;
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
public final class SyncWorker_Factory {
  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<SupabaseManager> supabaseManagerProvider;

  public SyncWorker_Factory(Provider<SafeNestDatabase> dbProvider,
      Provider<SupabaseManager> supabaseManagerProvider) {
    this.dbProvider = dbProvider;
    this.supabaseManagerProvider = supabaseManagerProvider;
  }

  public SyncWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, dbProvider.get(), supabaseManagerProvider.get());
  }

  public static SyncWorker_Factory create(javax.inject.Provider<SafeNestDatabase> dbProvider,
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider) {
    return new SyncWorker_Factory(Providers.asDaggerProvider(dbProvider), Providers.asDaggerProvider(supabaseManagerProvider));
  }

  public static SyncWorker_Factory create(Provider<SafeNestDatabase> dbProvider,
      Provider<SupabaseManager> supabaseManagerProvider) {
    return new SyncWorker_Factory(dbProvider, supabaseManagerProvider);
  }

  public static SyncWorker newInstance(Context context, WorkerParameters params,
      SafeNestDatabase db, SupabaseManager supabaseManager) {
    return new SyncWorker(context, params, db, supabaseManager);
  }
}
