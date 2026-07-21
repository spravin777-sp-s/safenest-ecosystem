package com.safenest.child.pairing;

import com.google.firebase.auth.FirebaseAuth;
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
public final class PairingManager_Factory implements Factory<PairingManager> {
  private final Provider<FirebaseAuth> authProvider;

  public PairingManager_Factory(Provider<FirebaseAuth> authProvider) {
    this.authProvider = authProvider;
  }

  @Override
  public PairingManager get() {
    return newInstance(authProvider.get());
  }

  public static PairingManager_Factory create(javax.inject.Provider<FirebaseAuth> authProvider) {
    return new PairingManager_Factory(Providers.asDaggerProvider(authProvider));
  }

  public static PairingManager_Factory create(Provider<FirebaseAuth> authProvider) {
    return new PairingManager_Factory(authProvider);
  }

  public static PairingManager newInstance(FirebaseAuth auth) {
    return new PairingManager(auth);
  }
}
