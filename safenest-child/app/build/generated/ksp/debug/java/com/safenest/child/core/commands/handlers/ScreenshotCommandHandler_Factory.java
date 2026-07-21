package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.capture.ScreenCaptureManager;
import com.safenest.child.core.supabase.SupabaseRepository;
import com.safenest.child.data.remote.CloudinaryManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class ScreenshotCommandHandler_Factory implements Factory<ScreenshotCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<ScreenCaptureManager> screenCaptureManagerProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public ScreenshotCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<ScreenCaptureManager> screenCaptureManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.screenCaptureManagerProvider = screenCaptureManagerProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public ScreenshotCommandHandler get() {
    return newInstance(contextProvider.get(), screenCaptureManagerProvider.get(), cloudinaryManagerProvider.get(), supabaseRepoProvider.get());
  }

  public static ScreenshotCommandHandler_Factory create(
      javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<ScreenCaptureManager> screenCaptureManagerProvider,
      javax.inject.Provider<CloudinaryManager> cloudinaryManagerProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new ScreenshotCommandHandler_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(screenCaptureManagerProvider), Providers.asDaggerProvider(cloudinaryManagerProvider), Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static ScreenshotCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<ScreenCaptureManager> screenCaptureManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new ScreenshotCommandHandler_Factory(contextProvider, screenCaptureManagerProvider, cloudinaryManagerProvider, supabaseRepoProvider);
  }

  public static ScreenshotCommandHandler newInstance(Context context,
      ScreenCaptureManager screenCaptureManager, CloudinaryManager cloudinaryManager,
      SupabaseRepository supabaseRepo) {
    return new ScreenshotCommandHandler(context, screenCaptureManager, cloudinaryManager, supabaseRepo);
  }
}
