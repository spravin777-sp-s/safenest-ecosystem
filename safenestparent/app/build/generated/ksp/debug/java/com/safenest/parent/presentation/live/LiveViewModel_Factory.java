package com.safenest.parent.presentation.live;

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
public final class LiveViewModel_Factory implements Factory<LiveViewModel> {
  private final Provider<FirestoreDataSource> firestoreDataSourceProvider;

  public LiveViewModel_Factory(Provider<FirestoreDataSource> firestoreDataSourceProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
  }

  @Override
  public LiveViewModel get() {
    return newInstance(firestoreDataSourceProvider.get());
  }

  public static LiveViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreDataSourceProvider) {
    return new LiveViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider));
  }

  public static LiveViewModel_Factory create(
      Provider<FirestoreDataSource> firestoreDataSourceProvider) {
    return new LiveViewModel_Factory(firestoreDataSourceProvider);
  }

  public static LiveViewModel newInstance(FirestoreDataSource firestoreDataSource) {
    return new LiveViewModel(firestoreDataSource);
  }
}
