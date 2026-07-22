package com.safenest.child.broadcaster;

import android.content.Context;
import com.safenest.child.core.data.local.SafeNestDatabase;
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
public final class LiveKitBroadcaster_Factory implements Factory<LiveKitBroadcaster> {
  private final Provider<Context> contextProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  public LiveKitBroadcaster_Factory(Provider<Context> contextProvider,
      Provider<SafeNestDatabase> dbProvider) {
    this.contextProvider = contextProvider;
    this.dbProvider = dbProvider;
  }

  @Override
  public LiveKitBroadcaster get() {
    return newInstance(contextProvider.get(), dbProvider.get());
  }

  public static LiveKitBroadcaster_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new LiveKitBroadcaster_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(dbProvider));
  }

  public static LiveKitBroadcaster_Factory create(Provider<Context> contextProvider,
      Provider<SafeNestDatabase> dbProvider) {
    return new LiveKitBroadcaster_Factory(contextProvider, dbProvider);
  }

  public static LiveKitBroadcaster newInstance(Context context, SafeNestDatabase db) {
    return new LiveKitBroadcaster(context, db);
  }
}
