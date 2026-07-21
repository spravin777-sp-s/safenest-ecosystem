package com.safenest.child.core.di;

import com.safenest.child.core.data.local.SafeNestDatabase;
import com.safenest.child.core.data.local.dao.WebHistoryDao;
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
public final class AppModule_ProvideWebHistoryDaoFactory implements Factory<WebHistoryDao> {
  private final Provider<SafeNestDatabase> dbProvider;

  public AppModule_ProvideWebHistoryDaoFactory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public WebHistoryDao get() {
    return provideWebHistoryDao(dbProvider.get());
  }

  public static AppModule_ProvideWebHistoryDaoFactory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideWebHistoryDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static AppModule_ProvideWebHistoryDaoFactory create(
      Provider<SafeNestDatabase> dbProvider) {
    return new AppModule_ProvideWebHistoryDaoFactory(dbProvider);
  }

  public static WebHistoryDao provideWebHistoryDao(SafeNestDatabase db) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideWebHistoryDao(db));
  }
}
