package com.safenest.child.monitoring.device;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.core.data.local.SafeNestDatabase;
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
public final class AppInstallReceiver_MembersInjector implements MembersInjector<AppInstallReceiver> {
  private final Provider<AppInstallMonitor> appInstallMonitorProvider;

  private final Provider<SafeNestDatabase> dbProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public AppInstallReceiver_MembersInjector(Provider<AppInstallMonitor> appInstallMonitorProvider,
      Provider<SafeNestDatabase> dbProvider, Provider<DataStoreManager> dataStoreProvider) {
    this.appInstallMonitorProvider = appInstallMonitorProvider;
    this.dbProvider = dbProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<AppInstallReceiver> create(
      Provider<AppInstallMonitor> appInstallMonitorProvider, Provider<SafeNestDatabase> dbProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new AppInstallReceiver_MembersInjector(appInstallMonitorProvider, dbProvider, dataStoreProvider);
  }

  public static MembersInjector<AppInstallReceiver> create(
      javax.inject.Provider<AppInstallMonitor> appInstallMonitorProvider,
      javax.inject.Provider<SafeNestDatabase> dbProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new AppInstallReceiver_MembersInjector(Providers.asDaggerProvider(appInstallMonitorProvider), Providers.asDaggerProvider(dbProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  @Override
  public void injectMembers(AppInstallReceiver instance) {
    injectAppInstallMonitor(instance, appInstallMonitorProvider.get());
    injectDb(instance, dbProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.monitoring.device.AppInstallReceiver.appInstallMonitor")
  public static void injectAppInstallMonitor(AppInstallReceiver instance,
      AppInstallMonitor appInstallMonitor) {
    instance.appInstallMonitor = appInstallMonitor;
  }

  @InjectedFieldSignature("com.safenest.child.monitoring.device.AppInstallReceiver.db")
  public static void injectDb(AppInstallReceiver instance, SafeNestDatabase db) {
    instance.db = db;
  }

  @InjectedFieldSignature("com.safenest.child.monitoring.device.AppInstallReceiver.dataStore")
  public static void injectDataStore(AppInstallReceiver instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
