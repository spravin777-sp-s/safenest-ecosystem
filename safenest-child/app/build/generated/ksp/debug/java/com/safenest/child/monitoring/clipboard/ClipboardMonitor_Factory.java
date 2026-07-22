package com.safenest.child.monitoring.clipboard;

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
public final class ClipboardMonitor_Factory implements Factory<ClipboardMonitor> {
  private final Provider<Context> contextProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  public ClipboardMonitor_Factory(Provider<Context> contextProvider,
      Provider<SafeNestDatabase> dbProvider) {
    this.contextProvider = contextProvider;
    this.dbProvider = dbProvider;
  }

  @Override
  public ClipboardMonitor get() {
    return newInstance(contextProvider.get(), dbProvider.get());
  }

  public static ClipboardMonitor_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new ClipboardMonitor_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(dbProvider));
  }

  public static ClipboardMonitor_Factory create(Provider<Context> contextProvider,
      Provider<SafeNestDatabase> dbProvider) {
    return new ClipboardMonitor_Factory(contextProvider, dbProvider);
  }

  public static ClipboardMonitor newInstance(Context context, SafeNestDatabase db) {
    return new ClipboardMonitor(context, db);
  }
}
