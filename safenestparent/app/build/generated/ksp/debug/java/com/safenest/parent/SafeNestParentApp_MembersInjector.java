package com.safenest.parent;

import com.safenest.parent.data.repository.schedule.ScheduleRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class SafeNestParentApp_MembersInjector implements MembersInjector<SafeNestParentApp> {
  private final Provider<ScheduleRepository> repoProvider;

  public SafeNestParentApp_MembersInjector(Provider<ScheduleRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  public static MembersInjector<SafeNestParentApp> create(
      Provider<ScheduleRepository> repoProvider) {
    return new SafeNestParentApp_MembersInjector(repoProvider);
  }

  public static MembersInjector<SafeNestParentApp> create(
      javax.inject.Provider<ScheduleRepository> repoProvider) {
    return new SafeNestParentApp_MembersInjector(Providers.asDaggerProvider(repoProvider));
  }

  @Override
  public void injectMembers(SafeNestParentApp instance) {
    injectRepo(instance, repoProvider.get());
  }

  @InjectedFieldSignature("com.safenest.parent.SafeNestParentApp.repo")
  public static void injectRepo(SafeNestParentApp instance, ScheduleRepository repo) {
    instance.repo = repo;
  }
}
