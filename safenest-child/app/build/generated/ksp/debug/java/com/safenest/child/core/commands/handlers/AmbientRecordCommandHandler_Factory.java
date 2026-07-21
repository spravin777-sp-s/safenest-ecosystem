package com.safenest.child.core.commands.handlers;

import android.content.Context;
import com.safenest.child.core.capture.AudioRecordManager;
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
public final class AmbientRecordCommandHandler_Factory implements Factory<AmbientRecordCommandHandler> {
  private final Provider<Context> contextProvider;

  private final Provider<AudioRecordManager> audioRecordManagerProvider;

  private final Provider<CloudinaryManager> cloudinaryManagerProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public AmbientRecordCommandHandler_Factory(Provider<Context> contextProvider,
      Provider<AudioRecordManager> audioRecordManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.audioRecordManagerProvider = audioRecordManagerProvider;
    this.cloudinaryManagerProvider = cloudinaryManagerProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public AmbientRecordCommandHandler get() {
    return newInstance(contextProvider.get(), audioRecordManagerProvider.get(), cloudinaryManagerProvider.get(), supabaseRepoProvider.get());
  }

  public static AmbientRecordCommandHandler_Factory create(
      javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<AudioRecordManager> audioRecordManagerProvider,
      javax.inject.Provider<CloudinaryManager> cloudinaryManagerProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new AmbientRecordCommandHandler_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(audioRecordManagerProvider), Providers.asDaggerProvider(cloudinaryManagerProvider), Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static AmbientRecordCommandHandler_Factory create(Provider<Context> contextProvider,
      Provider<AudioRecordManager> audioRecordManagerProvider,
      Provider<CloudinaryManager> cloudinaryManagerProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new AmbientRecordCommandHandler_Factory(contextProvider, audioRecordManagerProvider, cloudinaryManagerProvider, supabaseRepoProvider);
  }

  public static AmbientRecordCommandHandler newInstance(Context context,
      AudioRecordManager audioRecordManager, CloudinaryManager cloudinaryManager,
      SupabaseRepository supabaseRepo) {
    return new AmbientRecordCommandHandler(context, audioRecordManager, cloudinaryManager, supabaseRepo);
  }
}
