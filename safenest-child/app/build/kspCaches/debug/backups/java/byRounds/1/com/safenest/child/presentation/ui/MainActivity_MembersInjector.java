package com.safenest.child.presentation.ui;

import com.safenest.child.core.data.DataStoreManager;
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
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<DataStoreManager> dataStoreProvider;

  public MainActivity_MembersInjector(Provider<DataStoreManager> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<MainActivity> create(Provider<DataStoreManager> dataStoreProvider) {
    return new MainActivity_MembersInjector(dataStoreProvider);
  }

  public static MembersInjector<MainActivity> create(
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new MainActivity_MembersInjector(Providers.asDaggerProvider(dataStoreProvider));
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.MainActivity.dataStore")
  public static void injectDataStore(MainActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
