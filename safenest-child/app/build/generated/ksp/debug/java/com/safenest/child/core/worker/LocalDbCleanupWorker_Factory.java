package com.safenest.child.core.worker;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.safenest.child.core.data.local.SafeNestDatabase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class LocalDbCleanupWorker_Factory {
  private final Provider<SafeNestDatabase> dbProvider;

  public LocalDbCleanupWorker_Factory(Provider<SafeNestDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  public LocalDbCleanupWorker get(Context context, WorkerParameters params) {
    return newInstance(context, params, dbProvider.get());
  }

  public static LocalDbCleanupWorker_Factory create(
      javax.inject.Provider<SafeNestDatabase> dbProvider) {
    return new LocalDbCleanupWorker_Factory(Providers.asDaggerProvider(dbProvider));
  }

  public static LocalDbCleanupWorker_Factory create(Provider<SafeNestDatabase> dbProvider) {
    return new LocalDbCleanupWorker_Factory(dbProvider);
  }

  public static LocalDbCleanupWorker newInstance(Context context, WorkerParameters params,
      SafeNestDatabase db) {
    return new LocalDbCleanupWorker(context, params, db);
  }
}
