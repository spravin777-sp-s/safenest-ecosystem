package com.safenest.parent.services;

import com.safenest.parent.data.remote.FirebaseManager;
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
public final class SafeNestFCMService_MembersInjector implements MembersInjector<SafeNestFCMService> {
  private final Provider<FirebaseManager> firebaseManagerProvider;

  public SafeNestFCMService_MembersInjector(Provider<FirebaseManager> firebaseManagerProvider) {
    this.firebaseManagerProvider = firebaseManagerProvider;
  }

  public static MembersInjector<SafeNestFCMService> create(
      Provider<FirebaseManager> firebaseManagerProvider) {
    return new SafeNestFCMService_MembersInjector(firebaseManagerProvider);
  }

  public static MembersInjector<SafeNestFCMService> create(
      javax.inject.Provider<FirebaseManager> firebaseManagerProvider) {
    return new SafeNestFCMService_MembersInjector(Providers.asDaggerProvider(firebaseManagerProvider));
  }

  @Override
  public void injectMembers(SafeNestFCMService instance) {
    injectFirebaseManager(instance, firebaseManagerProvider.get());
  }

  @InjectedFieldSignature("com.safenest.parent.services.SafeNestFCMService.firebaseManager")
  public static void injectFirebaseManager(SafeNestFCMService instance,
      FirebaseManager firebaseManager) {
    instance.firebaseManager = firebaseManager;
  }
}
