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
public final class AlertsViewModel_Factory implements Factory<AlertsViewModel> {
  private final Provider<SafeNestDatabase> dbProvider;

  public AlertsViewModel_Factory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public AlertsViewModel get() {
    return newInstance(dbProvider.get());
  }

  public static AlertsViewModel_Factory create(javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new AlertsViewModel_Factory(Providers.asDaggerProvider(dbProvider));
  }

  public static AlertsViewModel_Factory create(Provider<SafeNestDatabase> dbProvider) {
    return new AlertsViewModel_Factory(dbProvider);
  }

  public static AlertsViewModel newInstance(SafeNestDatabase db) {
    return new AlertsViewModel(db);
  }
}
