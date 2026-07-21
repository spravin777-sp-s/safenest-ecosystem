package com.safenest.parent.presentation.setup;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.FirebaseManager;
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
public final class SetupViewModel_Factory implements Factory<SetupViewModel> {
  private final Provider<FirebaseManager> firebaseProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public SetupViewModel_Factory(Provider<FirebaseManager> firebaseProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firebaseProvider = firebaseProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public SetupViewModel get() {
    return newInstance(firebaseProvider.get(), dataStoreProvider.get());
  }

  public static SetupViewModel_Factory create(
      javax.inject.Provider<FirebaseManager> firebaseProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new SetupViewModel_Factory(Providers.asDaggerProvider(firebaseProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static SetupViewModel_Factory create(Provider<FirebaseManager> firebaseProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new SetupViewModel_Factory(firebaseProvider, dataStoreProvider);
  }

  public static SetupViewModel newInstance(FirebaseManager firebase, ParentDataStore dataStore) {
    return new SetupViewModel(firebase, dataStore);
  }
}
