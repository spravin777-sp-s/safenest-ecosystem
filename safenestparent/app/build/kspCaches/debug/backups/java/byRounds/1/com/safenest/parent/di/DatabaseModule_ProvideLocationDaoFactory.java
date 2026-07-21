package com.safenest.parent.di;

import com.safenest.parent.data.local.SafeNestDatabase;
import com.safenest.parent.data.local.dao.CachedLocationDao;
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
public final class DatabaseModule_ProvideLocationDaoFactory implements Factory<CachedLocationDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public DatabaseModule_ProvideLocationDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CachedLocationDao get() {
    return provideLocationDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideLocationDaoFactory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideLocationDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static DatabaseModule_ProvideLocationDaoFactory create(
      Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideLocationDaoFactory(dbProvider);
  }

  public static CachedLocationDao provideLocationDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideLocationDao(db));
  }
}
