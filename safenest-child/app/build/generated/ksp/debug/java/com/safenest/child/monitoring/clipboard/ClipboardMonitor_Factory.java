package com.safenest.child.monitoring.clipboard;

import android.content.Context;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.enforcement.KeywordDetector;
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
public final class ClipboardMonitor_Factory implements Factory<ClipboardMonitor> {
  private final Provider<Context> contextProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<KeywordDetector> keywordDetectorProvider;

  public ClipboardMonitor_Factory(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<KeywordDetector> keywordDetectorProvider) {
    this.contextProvider = contextProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
    this.dbProvider = dbProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.keywordDetectorProvider = keywordDetectorProvider;
  }

  @Override
  public ClipboardMonitor get() {
    return newInstance(contextProvider.get(), supabaseRepoProvider.get(), dbProvider.get(), dataStoreProvider.get(), keywordDetectorProvider.get());
  }

  public static ClipboardMonitor_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider,
      javax.inject.Provider<SafeNestDatabase> dbProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider,
      javax.inject.Provider<KeywordDetector> keywordDetectorProvider) {
    return new ClipboardMonitor_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(supabaseRepoProvider), Providers.asDaggerProvider(dbProvider), Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(keywordDetectorProvider));
  }

  public static ClipboardMonitor_Factory create(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider,
      Provider<KeywordDetector> keywordDetectorProvider) {
    return new ClipboardMonitor_Factory(contextProvider, supabaseRepoProvider, dbProvider, dataStoreProvider, keywordDetectorProvider);
  }

  public static ClipboardMonitor newInstance(Context context, SupabaseRepository supabaseRepo,
      SafeNestDatabase db, DataStoreManager dataStore, KeywordDetector keywordDetector) {
    return new ClipboardMonitor(context, supabaseRepo, db, dataStore, keywordDetector);
  }
}
