package com.safenest.parent.data.repository.schedule;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ScheduleRepository_Factory implements Factory<ScheduleRepository> {
  @Override
  public ScheduleRepository get() {
    return newInstance();
  }

  public static ScheduleRepository_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ScheduleRepository newInstance() {
    return new ScheduleRepository();
  }

  private static final class InstanceHolder {
    static final ScheduleRepository_Factory INSTANCE = new ScheduleRepository_Factory();
  }
}
