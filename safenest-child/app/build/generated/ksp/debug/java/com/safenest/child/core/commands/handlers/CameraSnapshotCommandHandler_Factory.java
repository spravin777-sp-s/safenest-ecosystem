package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.capture.CameraCaptureManager;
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
public final class CameraSnapshotCommandHandler_Factory implements Factory<CameraSnapshotCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<CameraCaptureManager> cameraCaptureManagerProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public CameraSnapshotCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<CameraCaptureManager> cameraCaptureManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.cameraCaptureManagerProvider = cameraCaptureManagerProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public CameraSnapshotCommandHandler get() {
    return newInstance(contextProvider.get(), cameraCaptureManagerProvider.get(), cloudinaryManagerProvider.get(), supabaseRepoProvider.get());
  }

  public static CameraSnapshotCommandHandler_Factory create(
      javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<CameraCaptureManager> cameraCaptureManagerProvider,
      javax.inject.Provider<CloudinaryManager> cloudinaryManagerProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new CameraSnapshotCommandHandler_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(cameraCaptureManagerProvider), Providers.asDaggerProvider(cloudinaryManagerProvider), Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static CameraSnapshotCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<CameraCaptureManager> cameraCaptureManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new CameraSnapshotCommandHandler_Factory(contextProvider, cameraCaptureManagerProvider, cloudinaryManagerProvider, supabaseRepoProvider);
  }

  public static CameraSnapshotCommandHandler newInstance(Context context,
      CameraCaptureManager cameraCaptureManager, CloudinaryManager cloudinaryManager,
      SupabaseRepository supabaseRepo) {
    return new CameraSnapshotCommandHandler(context, cameraCaptureManager, cloudinaryManager, supabaseRepo);
  }
}
