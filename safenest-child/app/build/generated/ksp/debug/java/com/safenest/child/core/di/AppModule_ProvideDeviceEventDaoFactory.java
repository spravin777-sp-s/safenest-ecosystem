package com.safenest.child.core.di;

import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.data.local.dao.DeviceEventDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideDeviceEventDaoFactory implements Factory<DeviceEventDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public AppModule_ProvideDeviceEventDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public DeviceEventDao get() {
    return provideDeviceEventDao(dbProvider.get());
  }

  public static AppModule_ProvideDeviceEventDaoFactory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideDeviceEventDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static AppModule_ProvideDeviceEventDaoFactory create(
      Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideDeviceEventDaoFactory(dbProvider);
  }

  public static DeviceEventDao provideDeviceEventDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideDeviceEventDao(db));
  }
}
