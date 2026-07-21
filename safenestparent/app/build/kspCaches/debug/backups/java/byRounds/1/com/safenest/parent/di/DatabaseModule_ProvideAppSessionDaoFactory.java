package com.safenest.parent.di;

import com.safenest.parent.data.local.SafeNestDatabase;
import com.safenest.parent.data.local.dao.CachedAppSessionDao;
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
public final class DatabaseModule_ProvideAppSessionDaoFactory implements Factory<CachedAppSessionDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public DatabaseModule_ProvideAppSessionDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CachedAppSessionDao get() {
    return provideAppSessionDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideAppSessionDaoFactory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideAppSessionDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static DatabaseModule_ProvideAppSessionDaoFactory create(
      Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideAppSessionDaoFactory(dbProvider);
  }

  public static CachedAppSessionDao provideAppSessionDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideAppSessionDao(db));
  }
}
