package com.safenest.parent.data.remote;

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
public final class FirestoreDataSource_Factory implements Factory<FirestoreDataSource> {
  private final Provider<FirebaseManager> firebaseProvider;

  public FirestoreDataSource_Factory(Provider<FirebaseManager> firebaseProvider) {
    this.firebaseProvider = firebaseProvider;
  }

  @Override
  public FirestoreDataSource get() {
    return newInstance(firebaseProvider.get());
  }

  public static FirestoreDataSource_Factory create(
      javax.inject.Provider<FirebaseManager> firebaseProvider) {
    return new FirestoreDataSource_Factory(Providers.asDaggerProvider(firebaseProvider));
  }

  public static FirestoreDataSource_Factory create(Provider<FirebaseManager> firebaseProvider) {
    return new FirestoreDataSource_Factory(firebaseProvider);
  }

  public static FirestoreDataSource newInstance(FirebaseManager firebase) {
    return new FirestoreDataSource(firebase);
  }
}
