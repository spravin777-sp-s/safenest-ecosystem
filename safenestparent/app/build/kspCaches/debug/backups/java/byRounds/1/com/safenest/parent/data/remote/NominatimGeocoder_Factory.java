package com.safenest.parent.data.remote;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class NominatimGeocoder_Factory implements Factory<NominatimGeocoder> {
  private final Provider<OkHttpClient> okHttpClientProvider;

  public NominatimGeocoder_Factory(Provider<OkHttpClient> okHttpClientProvider) {
    this.okHttpClientProvider = okHttpClientProvider;
  }

  @Override
  public NominatimGeocoder get() {
    return newInstance(okHttpClientProvider.get());
  }

  public static NominatimGeocoder_Factory create(
      javax.inject.Provider<OkHttpClient> okHttpClientProvider) {
    return new NominatimGeocoder_Factory(Providers.asDaggerProvider(okHttpClientProvider));
  }

  public static NominatimGeocoder_Factory create(Provider<OkHttpClient> okHttpClientProvider) {
    return new NominatimGeocoder_Factory(okHttpClientProvider);
  }

  public static NominatimGeocoder newInstance(OkHttpClient okHttpClient) {
    return new NominatimGeocoder(okHttpClient);
  }
}
