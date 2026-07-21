package com.safenest.parent.presentation.keywords;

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
public final class KeywordsViewModel_Factory implements Factory<KeywordsViewModel> {
  private final Provider<FirestoreDataSource> firestoreDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public KeywordsViewModel_Factory(Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public KeywordsViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), dataStoreProvider.get());
  }

  public static KeywordsViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new KeywordsViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static KeywordsViewModel_Factory create(
      Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new KeywordsViewModel_Factory(firestoreDataSourceProvider, dataStoreProvider);
  }

  public static KeywordsViewModel newInstance(FirestoreDataSource firestoreDataSource,
      ParentDataStore dataStore) {
    return new KeywordsViewModel(firestoreDataSource, dataStore);
  }
}
