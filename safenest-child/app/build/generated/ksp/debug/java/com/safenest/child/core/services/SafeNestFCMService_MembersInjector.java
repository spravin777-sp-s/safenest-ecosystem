package com.safenest.child.core.services;

import com.safenest.child.core.commands.CommandExecutor;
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
public final class SafeNestFCMService_MembersInjector implements MembersInjector<SafeNestFCMService> {
  private final Provider<CommandExecutor> commandExecutorProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public SafeNestFCMService_MembersInjector(Provider<CommandExecutor> commandExecutorProvider,
      Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.commandExecutorProvider = commandExecutorProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<SafeNestFCMService> create(
      Provider<CommandExecutor> commandExecutorProvider,
      Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new SafeNestFCMService_MembersInjector(commandExecutorProvider, supabaseRepoProvider, dataStoreProvider);
  }

  public static MembersInjector<SafeNestFCMService> create(
      javax.inject.Provider<CommandExecutor> commandExecutorProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new SafeNestFCMService_MembersInjector(Providers.asDaggerProvider(commandExecutorProvider), Providers.asDaggerProvider(supabaseRepoProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  @Override
  public void injectMembers(SafeNestFCMService instance) {
    injectCommandExecutor(instance, commandExecutorProvider.get());
    injectSupabaseRepo(instance, supabaseRepoProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestFCMService.commandExecutor")
  public static void injectCommandExecutor(SafeNestFCMService instance,
      CommandExecutor commandExecutor) {
    instance.commandExecutor = commandExecutor;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestFCMService.supabaseRepo")
  public static void injectSupabaseRepo(SafeNestFCMService instance,
      SupabaseRepository supabaseRepo) {
    instance.supabaseRepo = supabaseRepo;
  }

  @InjectedFieldSignature("com.safenest.child.core.services.SafeNestFCMService.dataStore")
  public static void injectDataStore(SafeNestFCMService instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
