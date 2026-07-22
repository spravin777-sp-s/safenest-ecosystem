package com.safenest.parent.presentation.schedule;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.repository.schedule.ScheduleRepository;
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
public final class ScheduledMonitoringViewModel_Factory implements Factory<ScheduledMonitoringViewModel> {
  private final Provider<ScheduleRepository> repoProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public ScheduledMonitoringViewModel_Factory(Provider<ScheduleRepository> repoProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.repoProvider = repoProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public ScheduledMonitoringViewModel get() {
    return newInstance(repoProvider.get(), dataStoreProvider.get());
  }

  public static ScheduledMonitoringViewModel_Factory create(
      javax.inject.Provider<ScheduleRepository> repoProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new ScheduledMonitoringViewModel_Factory(Providers.asDaggerProvider(repoProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static ScheduledMonitoringViewModel_Factory create(
      Provider<ScheduleRepository> repoProvider, Provider<ParentDataStore> dataStoreProvider) {
    return new ScheduledMonitoringViewModel_Factory(repoProvider, dataStoreProvider);
  }

  public static ScheduledMonitoringViewModel newInstance(ScheduleRepository repo,
      ParentDataStore dataStore) {
    return new ScheduledMonitoringViewModel(repo, dataStore);
  }
}
