package com.safenest.child.monitoring.device;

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
public final class BatteryReceiver_MembersInjector implements MembersInjector<BatteryReceiver> {
  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public BatteryReceiver_MembersInjector(Provider<SupabaseRepository> supabaseRepoProvider) {
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  public static MembersInjector<BatteryReceiver> create(
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new BatteryReceiver_MembersInjector(supabaseRepoProvider);
  }

  public static MembersInjector<BatteryReceiver> create(
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new BatteryReceiver_MembersInjector(Providers.asDaggerProvider(supabaseRepoProvider));
  }

  @Override
  public void injectMembers(BatteryReceiver instance) {
    injectSupabaseRepo(instance, supabaseRepoProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.monitoring.device.BatteryReceiver.supabaseRepo")
  public static void injectSupabaseRepo(BatteryReceiver instance, SupabaseRepository supabaseRepo) {
    instance.supabaseRepo = supabaseRepo;
  }
}
