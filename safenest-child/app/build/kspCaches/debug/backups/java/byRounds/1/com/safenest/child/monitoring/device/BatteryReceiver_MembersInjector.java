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

  private final Provider<BatteryMonitor> batteryMonitorProvider;

  public BatteryReceiver_MembersInjector(Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<BatteryMonitor> batteryMonitorProvider) {
    this.supabaseRepoProvider = supabaseRepoProvider;
    this.batteryMonitorProvider = batteryMonitorProvider;
  }

  public static MembersInjector<BatteryReceiver> create(
      Provider<SupabaseRepository> supabaseRepoProvider,
      Provider<BatteryMonitor> batteryMonitorProvider) {
    return new BatteryReceiver_MembersInjector(supabaseRepoProvider, batteryMonitorProvider);
  }

  public static MembersInjector<BatteryReceiver> create(
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider,
      javax.inject.Provider<BatteryMonitor> batteryMonitorProvider) {
    return new BatteryReceiver_MembersInjector(Providers.asDaggerProvider(supabaseRepoProvider), Providers.asDaggerProvider(batteryMonitorProvider));
  }

  @Override
  public void injectMembers(BatteryReceiver instance) {
    injectSupabaseRepo(instance, supabaseRepoProvider.get());
    injectBatteryMonitor(instance, batteryMonitorProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.monitoring.device.BatteryReceiver.supabaseRepo")
  public static void injectSupabaseRepo(BatteryReceiver instance, SupabaseRepository supabaseRepo) {
    instance.supabaseRepo = supabaseRepo;
  }

  @InjectedFieldSignature("com.safenest.child.monitoring.device.BatteryReceiver.batteryMonitor")
  public static void injectBatteryMonitor(BatteryReceiver instance, BatteryMonitor batteryMonitor) {
    instance.batteryMonitor = batteryMonitor;
  }
}
