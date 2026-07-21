package com.safenest.parent.presentation.live;

import com.safenest.parent.data.remote.SupabaseDataSource;
import com.safenest.parent.services.LiveKitManager;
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
  private final Provider<SupabaseDataSource> firestoreDataSourceProvider;

  private final Provider<LiveKitManager> liveKitManagerProvider;

  public LiveViewModel_Factory(Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<LiveKitManager> liveKitManagerProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.liveKitManagerProvider = liveKitManagerProvider;
  }

  @Override
  public LiveViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), liveKitManagerProvider.get());
  }

  public static LiveViewModel_Factory create(
      javax.inject.Provider<SupabaseDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<LiveKitManager> liveKitManagerProvider) {
    return new LiveViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(liveKitManagerProvider));
  }

  public static LiveViewModel_Factory create(
      Provider<SupabaseDataSource> firestoreDataSourceProvider,
      Provider<LiveKitManager> liveKitManagerProvider) {
    return new LiveViewModel_Factory(firestoreDataSourceProvider, liveKitManagerProvider);
  }

  public static LiveViewModel newInstance(SupabaseDataSource firestoreDataSource,
      LiveKitManager liveKitManager) {
    return new LiveViewModel(firestoreDataSource, liveKitManager);
  }
}
