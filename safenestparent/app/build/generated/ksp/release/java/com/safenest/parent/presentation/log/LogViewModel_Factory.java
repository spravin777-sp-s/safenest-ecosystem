package com.safenest.parent.presentation.log;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.LogRepository;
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
public final class LogViewModel_Factory implements Factory<LogViewModel> {
  private final Provider<LogRepository> logRepositoryProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public LogViewModel_Factory(Provider<LogRepository> logRepositoryProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.logRepositoryProvider = logRepositoryProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public LogViewModel get() {
    return newInstance(logRepositoryProvider.get(), dataStoreProvider.get());
  }

  public static LogViewModel_Factory create(
      javax.inject.Provider<LogRepository> logRepositoryProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new LogViewModel_Factory(Providers.asDaggerProvider(logRepositoryProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static LogViewModel_Factory create(Provider<LogRepository> logRepositoryProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new LogViewModel_Factory(logRepositoryProvider, dataStoreProvider);
  }

  public static LogViewModel newInstance(LogRepository logRepository, ParentDataStore dataStore) {
    return new LogViewModel(logRepository, dataStore);
  }
}
