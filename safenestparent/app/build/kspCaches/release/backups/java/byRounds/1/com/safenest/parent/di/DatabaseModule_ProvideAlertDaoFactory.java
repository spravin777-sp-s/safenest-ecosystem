package com.safenest.parent.di;

import com.safenest.parent.data.local.SafeNestDatabase;
import com.safenest.parent.data.local.dao.CachedAlertDao;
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
public final class DatabaseModule_ProvideAlertDaoFactory implements Factory<CachedAlertDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public DatabaseModule_ProvideAlertDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CachedAlertDao get() {
    return provideAlertDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideAlertDaoFactory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideAlertDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static DatabaseModule_ProvideAlertDaoFactory create(
      Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideAlertDaoFactory(dbProvider);
  }

  public static CachedAlertDao provideAlertDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideAlertDao(db));
  }
}
