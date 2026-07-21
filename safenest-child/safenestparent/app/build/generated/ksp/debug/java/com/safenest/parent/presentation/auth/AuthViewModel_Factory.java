package com.safenest.parent.presentation.auth;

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
public final class AuthViewModel_Factory implements Factory<AuthViewModel> {
  private final Provider<FirebaseManager> firebaseProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public AuthViewModel_Factory(Provider<FirebaseManager> firebaseProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.firebaseProvider = firebaseProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public AuthViewModel get() {
    return newInstance(firebaseProvider.get(), dataStoreProvider.get());
  }

  public static AuthViewModel_Factory create(
      javax.inject.Provider<FirebaseManager> firebaseProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new AuthViewModel_Factory(Providers.asDaggerProvider(firebaseProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static AuthViewModel_Factory create(Provider<FirebaseManager> firebaseProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    return new AuthViewModel_Factory(firebaseProvider, dataStoreProvider);
  }

  public static AuthViewModel newInstance(FirebaseManager firebase, ParentDataStore dataStore) {
    return new AuthViewModel(firebase, dataStore);
  }
}
