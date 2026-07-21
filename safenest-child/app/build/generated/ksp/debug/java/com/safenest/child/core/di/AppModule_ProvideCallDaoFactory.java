package com.safenest.child.core.di;

import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.data.local.dao.CallDao;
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
public final class AppModule_ProvideCallDaoFactory implements Factory<CallDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public AppModule_ProvideCallDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public CallDao get() {
    return provideCallDao(dbProvider.get());
  }

  public static AppModule_ProvideCallDaoFactory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideCallDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static AppModule_ProvideCallDaoFactory create(Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideCallDaoFactory(dbProvider);
  }

  public static CallDao provideCallDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCallDao(db));
  }
}
