package com.safenest.child.core.storage;

import android.content.Context;
import com.safenest.child.data.remote.CloudinaryManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class SupabaseStorageManager_Factory implements Factory<SupabaseStorageManager> {
  private final Provider<Context> contextProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  public SupabaseStorageManager_Factory(Provider<Context> contextProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider) {
    this.contextProvider = contextProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
  }

  @Override
  public SupabaseStorageManager get() {
    return newInstance(contextProvider.get(), cloudinaryManagerProvider.get());
  }

  public static SupabaseStorageManager_Factory create(
      javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<CloudinaryManager> cloudinaryManagerProvider) {
    return new SupabaseStorageManager_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(cloudinaryManagerProvider));
  }

  public static SupabaseStorageManager_Factory create(Provider<Context> contextProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider) {
    return new SupabaseStorageManager_Factory(contextProvider, cloudinaryManagerProvider);
  }

  public static SupabaseStorageManager newInstance(Context context,
      CloudinaryManager cloudinaryManager) {
    return new SupabaseStorageManager(context, cloudinaryManager);
  }
}
