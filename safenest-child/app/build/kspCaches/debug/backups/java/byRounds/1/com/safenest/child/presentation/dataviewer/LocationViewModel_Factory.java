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
public final class LocationViewModel_Factory implements Factory<LocationViewModel> {
  private final Provider<SafeNestDatabase> dbProvider;

  public LocationViewModel_Factory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public LocationViewModel get() {
    return newInstance(dbProvider.get());
  }

  public static LocationViewModel_Factory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new LocationViewModel_Factory(Providers.asDaggerProvider(dbProvider));
  }

  public static LocationViewModel_Factory create(Provider<SafeNestDatabase> dbProvider) {
    return new LocationViewModel_Factory(dbProvider);
  }

  public static LocationViewModel newInstance(SafeNestDatabase db) {
    return new LocationViewModel(db);
  }
}
