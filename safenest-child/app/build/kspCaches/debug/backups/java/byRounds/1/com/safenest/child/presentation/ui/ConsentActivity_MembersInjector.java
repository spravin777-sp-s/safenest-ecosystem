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
public final class ConsentActivity_MembersInjector implements MembersInjector<ConsentActivity> {
  private final Provider<DataStoreManager> dataStoreProvider;

  public ConsentActivity_MembersInjector(Provider<DataStoreManager> dataStoreProvider) {
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<ConsentActivity> create(
      Provider<DataStoreManager> dataStoreProvider) {
    return new ConsentActivity_MembersInjector(dataStoreProvider);
  }

  public static MembersInjector<ConsentActivity> create(
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new ConsentActivity_MembersInjector(Providers.asDaggerProvider(dataStoreProvider));
  }

  @Override
  public void injectMembers(ConsentActivity instance) {
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ConsentActivity.dataStore")
  public static void injectDataStore(ConsentActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
