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
public final class ScheduleConfigViewModel_Factory implements Factory<ScheduleConfigViewModel> {
  private final Provider<ScheduleRepository> scheduleRepoProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public ScheduleConfigViewModel_Factory(Provider<ScheduleRepository> scheduleRepoProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.scheduleRepoProvider = scheduleRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public ScheduleConfigViewModel get() {
    return newInstance(scheduleRepoProvider.get(), dataStoreProvider.get());
  }

  public static ScheduleConfigViewModel_Factory create(
      javax.inject.Provider<ScheduleRepository> scheduleRepoProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new ScheduleConfigViewModel_Factory(Providers.asDaggerProvider(scheduleRepoProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static ScheduleConfigViewModel_Factory create(
      Provider<ScheduleRepository> scheduleRepoProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new ScheduleConfigViewModel_Factory(scheduleRepoProvider, dataStoreProvider);
  }

  public static ScheduleConfigViewModel newInstance(ScheduleRepository scheduleRepo,
      ParentDataStore dataStore) {
    return new ScheduleConfigViewModel(scheduleRepo, dataStore);
  }
}
