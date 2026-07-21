package com.safenest.parent.presentation.media;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.FirestoreDataSource;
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
  private final Provider<FirestoreDataSource> firestoreDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public MediaViewModel_Factory(Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public MediaViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), dataStoreProvider.get());
  }

  public static MediaViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new MediaViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static MediaViewModel_Factory create(
      Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new MediaViewModel_Factory(firestoreDataSourceProvider, dataStoreProvider);
  }

  public static MediaViewModel newInstance(FirestoreDataSource firestoreDataSource,
      ParentDataStore dataStore) {
    return new MediaViewModel(firestoreDataSource, dataStore);
  }
}
