package com.safenest.child.vault.data;

import com.safenest.child.core.data.local.SafeNestDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class VaultRepository_Factory implements Factory<VaultRepository> {
  private final Provider<SafeNestDatabase> databaseProvider;

  public VaultRepository_Factory(Provider<SafeNestDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public VaultRepository get() {
    return newInstance(databaseProvider.get());
  }

  public static VaultRepository_Factory create(
      javax.inject.Provider<SafeNestDatabase> databaseProvider) {
    return new VaultRepository_Factory(Providers.asDaggerProvider(databaseProvider));
  }

  public static VaultRepository_Factory create(Provider<SafeNestDatabase> databaseProvider) {
    return new VaultRepository_Factory(databaseProvider);
  }

  public static VaultRepository newInstance(SafeNestDatabase database) {
    return new VaultRepository(database);
  }
}
