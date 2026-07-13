package com.safenest.parent.data.remote;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class FcmDataSource_Factory implements Factory<FcmDataSource> {
  private final Provider<FirebaseManager> firebaseProvider;

  private final Provider<OkHttpClient> okHttpClientProvider;

  public FcmDataSource_Factory(Provider<FirebaseManager> firebaseProvider,
      Provider<OkHttpClient> okHttpClientProvider) {
    this.firebaseProvider = firebaseProvider;
    this.okHttpClientProvider = okHttpClientProvider;
  }

  @Override
  public FcmDataSource get() {
    return newInstance(firebaseProvider.get(), okHttpClientProvider.get());
  }

  public static FcmDataSource_Factory create(
      javax.inject.Provider<FirebaseManager> firebaseProvider,
      javax.inject.Provider<OkHttpClient> okHttpClientProvider) {
    return new FcmDataSource_Factory(Providers.asDaggerProvider(firebaseProvider), Providers.asDaggerProvider(okHttpClientProvider));
  }

  public static FcmDataSource_Factory create(Provider<FirebaseManager> firebaseProvider,
      Provider<OkHttpClient> okHttpClientProvider) {
    return new FcmDataSource_Factory(firebaseProvider, okHttpClientProvider);
  }

  public static FcmDataSource newInstance(FirebaseManager firebase, OkHttpClient okHttpClient) {
    return new FcmDataSource(firebase, okHttpClient);
  }
}
