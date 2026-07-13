package com.safenest.child.schedule;

import com.safenest.parent.data.local.ParentDataStore;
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
public final class ScheduleBootReceiver_MembersInjector implements MembersInjector<ScheduleBootReceiver> {
  private final Provider<ScheduleRepository> repoProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public ScheduleBootReceiver_MembersInjector(Provider<ScheduleRepository> repoProvider,
      Provider<ParentDataStore> dataStoreProvider) {
    this.repoProvider = repoProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<ScheduleBootReceiver> create(
      Provider<ScheduleRepository> repoProvider, Provider<ParentDataStore> dataStoreProvider) {
    return new ScheduleBootReceiver_MembersInjector(repoProvider, dataStoreProvider);
  }

  public static MembersInjector<ScheduleBootReceiver> create(
      javax.inject.Provider<ScheduleRepository> repoProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new ScheduleBootReceiver_MembersInjector(Providers.asDaggerProvider(repoProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  @Override
  public void injectMembers(ScheduleBootReceiver instance) {
    injectRepo(instance, repoProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.schedule.ScheduleBootReceiver.repo")
  public static void injectRepo(ScheduleBootReceiver instance, ScheduleRepository repo) {
    instance.repo = repo;
  }

  @InjectedFieldSignature("com.safenest.child.schedule.ScheduleBootReceiver.dataStore")
  public static void injectDataStore(ScheduleBootReceiver instance, ParentDataStore dataStore) {
    instance.dataStore = dataStore;
  }
}
