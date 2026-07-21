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
public final class ScheduleOverviewViewModel_Factory implements Factory<ScheduleOverviewViewModel> {
  private final Provider<ScheduleRepository> scheduleRepoProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public ScheduleOverviewViewModel_Factory(Provider<ScheduleRepository> scheduleRepoProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.scheduleRepoProvider = scheduleRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public ScheduleOverviewViewModel get() {
    return newInstance(scheduleRepoProvider.get(), dataStoreProvider.get());
  }

  public static ScheduleOverviewViewModel_Factory create(
      javax.inject.Provider<ScheduleRepository> scheduleRepoProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new ScheduleOverviewViewModel_Factory(Providers.asDaggerProvider(scheduleRepoProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static ScheduleOverviewViewModel_Factory create(
      Provider<ScheduleRepository> scheduleRepoProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new ScheduleOverviewViewModel_Factory(scheduleRepoProvider, dataStoreProvider);
  }

  public static ScheduleOverviewViewModel newInstance(ScheduleRepository scheduleRepo,
      ParentDataStore dataStore) {
    return new ScheduleOverviewViewModel(scheduleRepo, dataStore);
  }
}
