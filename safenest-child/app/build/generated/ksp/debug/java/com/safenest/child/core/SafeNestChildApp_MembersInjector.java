package com.safenest.child.core;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class SafeNestChildApp_MembersInjector implements MembersInjector<SafeNestChildApp> {
  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public SafeNestChildApp_MembersInjector(Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.dbProvider = dbProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<SafeNestChildApp> create(Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new SafeNestChildApp_MembersInjector(dbProvider, dataStoreProvider);
  }

  public static MembersInjector<SafeNestChildApp> create(
      javax.inject.Provider<SafeNestDatabase> dbProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new SafeNestChildApp_MembersInjector(Providers.asDaggerProvider(dbProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  @Override
  public void injectMembers(SafeNestChildApp instance) {
    injectDb(instance, dbProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.core.SafeNestChildApp.db")
  public static void injectDb(SafeNestChildApp instance, SafeNestDatabase db) {
    instance.db = db;
  }

  @InjectedFieldSignature("com.safenest.child.core.SafeNestChildApp.dataStore")
  public static void injectDataStore(SafeNestChildApp instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
