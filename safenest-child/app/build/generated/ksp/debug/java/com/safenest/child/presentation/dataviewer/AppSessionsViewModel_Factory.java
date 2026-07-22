package com.safenest.child.presentation.dataviewer;

import com.safenest.child.core.data.local.SafeNestDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class AppSessionsViewModel_Factory implements Factory<AppSessionsViewModel> {
  private final Provider<SafeNestDatabase> dbProvider;

  public AppSessionsViewModel_Factory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AppSessionsViewModel get() {
    return newInstance(dbProvider.get());
  }

  public static AppSessionsViewModel_Factory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new AppSessionsViewModel_Factory(Providers.asDaggerProvider(dbProvider));
  }

  public static AppSessionsViewModel_Factory create(Provider<SafeNestDatabase> dbProvider) {
    return new AppSessionsViewModel_Factory(dbProvider);
  }

  public static AppSessionsViewModel newInstance(SafeNestDatabase db) {
    return new AppSessionsViewModel(db);
  }
}
