package com.safenest.child.core.di;

import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.data.local.dao.SearchDao;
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
public final class AppModule_ProvideSearchDaoFactory implements Factory<SearchDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public AppModule_ProvideSearchDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public SearchDao get() {
    return provideSearchDao(dbProvider.get());
  }

  public static AppModule_ProvideSearchDaoFactory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideSearchDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static AppModule_ProvideSearchDaoFactory create(Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideSearchDaoFactory(dbProvider);
  }

  public static SearchDao provideSearchDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideSearchDao(db));
  }
}
