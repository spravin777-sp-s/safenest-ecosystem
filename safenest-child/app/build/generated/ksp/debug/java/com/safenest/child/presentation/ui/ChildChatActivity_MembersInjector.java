package com.safenest.child.presentation.ui;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.supabase.SupabaseManager;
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
public final class ChildChatActivity_MembersInjector implements MembersInjector<ChildChatActivity> {
  private final Provider<SupabaseManager> supabaseManagerProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public ChildChatActivity_MembersInjector(Provider<SupabaseManager> supabaseManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.supabaseManagerProvider = supabaseManagerProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<ChildChatActivity> create(
      Provider<SupabaseManager> supabaseManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new ChildChatActivity_MembersInjector(supabaseManagerProvider, dataStoreProvider);
  }

  public static MembersInjector<ChildChatActivity> create(
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new ChildChatActivity_MembersInjector(Providers.asDaggerProvider(supabaseManagerProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  @Override
  public void injectMembers(ChildChatActivity instance) {
    injectSupabaseManager(instance, supabaseManagerProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildChatActivity.supabaseManager")
  public static void injectSupabaseManager(ChildChatActivity instance,
      SupabaseManager supabaseManager) {
    instance.supabaseManager = supabaseManager;
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.ChildChatActivity.dataStore")
  public static void injectDataStore(ChildChatActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
