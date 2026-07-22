package com.safenest.parent.di;

import com.safenest.parent.data.local.SafeNestDatabase;
import com.safenest.parent.data.local.dao.CachedChildStatusDao;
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
public final class DatabaseModule_ProvideChildStatusDaoFactory implements Factory<CachedChildStatusDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public DatabaseModule_ProvideChildStatusDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CachedChildStatusDao get() {
    return provideChildStatusDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideChildStatusDaoFactory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideChildStatusDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static DatabaseModule_ProvideChildStatusDaoFactory create(
      Provider<SafeNestDatabase> dbProvider) {
    return new DatabaseModule_ProvideChildStatusDaoFactory(dbProvider);
  }

  public static CachedChildStatusDao provideChildStatusDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideChildStatusDao(db));
  }
}
