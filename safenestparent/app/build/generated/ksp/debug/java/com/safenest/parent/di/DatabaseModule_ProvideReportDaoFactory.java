package com.safenest.parent.di;

import com.safenest.parent.data.local.SafeNestDatabase;
import com.safenest.parent.data.local.dao.CachedReportDao;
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
public final class DatabaseModule_ProvideReportDaoFactory implements Factory<CachedReportDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public DatabaseModule_ProvideReportDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CachedReportDao get() {
    return provideReportDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideReportDaoFactory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideReportDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static DatabaseModule_ProvideReportDaoFactory create(
      Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideReportDaoFactory(dbProvider);
  }

  public static CachedReportDao provideReportDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideReportDao(db));
  }
}
