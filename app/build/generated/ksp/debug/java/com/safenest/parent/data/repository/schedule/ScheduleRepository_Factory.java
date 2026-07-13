package com.safenest.parent.data.repository.schedule;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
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
public final class ScheduleRepository_Factory implements Factory<ScheduleRepository> {
  private final Provider<FirebaseFirestore> dbProvider;

  private final Provider<FirebaseAuth> authProvider;

  public ScheduleRepository_Factory(Provider<FirebaseFirestore> dbProvider,
      Provider<FirebaseAuth> authProvider) {
    this.dbProvider = dbProvider;
    this.authProvider = authProvider;
  }

  @Override
  public ScheduleRepository get() {
    return newInstance(dbProvider.get(), authProvider.get());
  }

  public static ScheduleRepository_Factory create(
      javax.inject.Provider<FirebaseFirestore> dbProvider,
      javax.inject.Provider<FirebaseAuth> authProvider) {
    return new ScheduleRepository_Factory(Providers.asDaggerProvider(dbProvider), Providers.asDaggerProvider(authProvider));
  }

  public static ScheduleRepository_Factory create(Provider<FirebaseFirestore> dbProvider,
      Provider<FirebaseAuth> authProvider) {
    return new ScheduleRepository_Factory(dbProvider, authProvider);
  }

  public static ScheduleRepository newInstance(FirebaseFirestore db, FirebaseAuth auth) {
    return new ScheduleRepository(db, auth);
  }
}
