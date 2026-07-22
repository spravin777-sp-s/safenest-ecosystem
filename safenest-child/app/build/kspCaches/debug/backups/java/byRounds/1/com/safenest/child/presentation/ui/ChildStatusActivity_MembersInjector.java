package com.safenest.child.presentation.ui;

import com.safenest.child.alerts.SosManager;
import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.supabase.SupabaseRepository;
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
public final class ChildStatusActivity_MembersInjector implements MembersInjector<ChildStatusActivity> {
  private final Provider<DataStoreManager> dataStoreProvider;

  private final Provider<SosManager> sosManagerProvider;

  private final Provider<SupabaseRepository> supabaseRepositoryProvider;

  public ChildStatusActivity_MembersInjector(Provider<DataStoreManager> dataStoreProvider,
      Provider<SosManager> sosManagerProvider,
      Provider<SupabaseRepository> supabaseRepositoryProvider) {
    this.dataStoreProvider = dataStoreProvider;
    this.sosManagerProvider = sosManagerProvider;
    this.supabaseRepositoryProvider = supabaseRepositoryProvider;
  }

  public static MembersInjector<ChildStatusActivity> create(
      Provider<DataStoreManager> dataStoreProvider, Provider<SosManager> sosManagerProvider,
      Provider<SupabaseRepository> supabaseRepositoryProvider) {
    return new ChildStatusActivity_MembersInjector(dataStoreProvider, sosManagerProvider, supabaseRepositoryProvider);
  }

  public static MembersInjector<ChildStatusActivity> create(
      javax.inject.Provider<DataStoreManager> dataStoreProvider,
      javax.inject.Provider<SosManager> sosManagerProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepositoryProvider) {
    return new ChildStatusActivity_MembersInjector(Providers.asDaggerProvider(dataStoreProvider), Providers.asDaggerProvider(sosManagerProvider), Providers.asDaggerProvider(supabaseRepositoryProvider));
  }

  @Override
  public void injectMembers(ChildStatusActivity instance) {
    injectDataStore(instance, dataStoreProvider.get());
    injectSosManager(instance, sosManagerProvider.get());
    injectSupabaseRepository(instance, supabaseRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildStatusActivity.dataStore")
  public static void injectDataStore(ChildStatusActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildStatusActivity.sosManager")
  public static void injectSosManager(ChildStatusActivity instance, SosManager sosManager) {
    instance.sosManager = sosManager;
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildStatusActivity.supabaseRepository")
  public static void injectSupabaseRepository(ChildStatusActivity instance,
      SupabaseRepository supabaseRepository) {
    instance.supabaseRepository = supabaseRepository;
  }
}
