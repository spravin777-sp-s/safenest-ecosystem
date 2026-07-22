package com.safenest.child.data.repository.schedule;

import com.safenest.child.core.data.local.dao.MonitoringRecordDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class ScheduleRepository_Factory implements Factory<ScheduleRepository> {
  private final Provider<MonitoringRecordDao> monitoringRecordDaoProvider;

  public ScheduleRepository_Factory(Provider<MonitoringRecordDao> monitoringRecordDaoProvider) {
    this.monitoringRecordDaoProvider = monitoringRecordDaoProvider;
  }

  @Override
  public ScheduleRepository get() {
    return newInstance(monitoringRecordDaoProvider.get());
  }

  public static ScheduleRepository_Factory create(
      javax.inject.Provider<MonitoringRecordDao> monitoringRecordDaoProvider) {
    return new ScheduleRepository_Factory(Providers.asDaggerProvider(monitoringRecordDaoProvider));
  }

  public static ScheduleRepository_Factory create(
      Provider<MonitoringRecordDao> monitoringRecordDaoProvider) {
    return new ScheduleRepository_Factory(monitoringRecordDaoProvider);
  }

  public static ScheduleRepository newInstance(MonitoringRecordDao monitoringRecordDao) {
    return new ScheduleRepository(monitoringRecordDao);
  }
}
