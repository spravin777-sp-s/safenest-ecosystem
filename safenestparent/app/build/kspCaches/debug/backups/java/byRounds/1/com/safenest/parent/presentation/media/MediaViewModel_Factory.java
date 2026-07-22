package com.safenest.parent.presentation.media;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.SupabaseDataSource;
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
public final class MediaViewModel_Factory implements Factory<MediaViewModel> {
  private final Provider<SupabaseDataSource> firestoreDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  private final Provider<SupabaseManager> supabaseManagerProvider;

  public MediaViewModel_Factory(Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider,
      Provider<SupabaseManager> supabaseManagerProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
    this.supabaseManagerProvider = supabaseManagerProvider;
  }

  @Override
  public MediaViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), dataStoreProvider.get(), supabaseManagerProvider.get());
  }

  public static MediaViewModel_Factory create(
      javax.inject.Provider<SupabaseDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider,
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider) {
    return new MediaViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(supabaseManagerProvider));
  }

  public static MediaViewModel_Factory create(
      Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider,
      Provider<SupabaseManager> supabaseManagerProvider) {
    return new MediaViewModel_Factory(firestoreDataSourceProvider, dataStoreProvider, supabaseManagerProvider);
  }

  public static MediaViewModel newInstance(SupabaseDataSource firestoreDataSource,
      ParentDataStore dataStore, SupabaseManager supabaseManager) {
    return new MediaViewModel(firestoreDataSource, dataStore, supabaseManager);
  }
}
