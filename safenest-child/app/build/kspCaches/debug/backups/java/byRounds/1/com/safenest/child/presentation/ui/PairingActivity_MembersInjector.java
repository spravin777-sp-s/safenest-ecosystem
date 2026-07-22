package com.safenest.child.presentation.ui;

import com.safenest.child.core.data.DataStoreManager;
import com.safenest.child.pairing.PairingManager;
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
public final class PairingActivity_MembersInjector implements MembersInjector<PairingActivity> {
  private final Provider<PairingManager> pairingManagerProvider;

  private final Provider<DataStoreManager> dataStoreProvider;

  public PairingActivity_MembersInjector(Provider<PairingManager> pairingManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    this.pairingManagerProvider = pairingManagerProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  public static MembersInjector<PairingActivity> create(
      Provider<PairingManager> pairingManagerProvider,
      Provider<DataStoreManager> dataStoreProvider) {
    return new PairingActivity_MembersInjector(pairingManagerProvider, dataStoreProvider);
  }

  public static MembersInjector<PairingActivity> create(
      javax.inject.Provider<PairingManager> pairingManagerProvider,
      javax.inject.Provider<DataStoreManager> dataStoreProvider) {
    return new PairingActivity_MembersInjector(Providers.asDaggerProvider(pairingManagerProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  @Override
  public void injectMembers(PairingActivity instance) {
    injectPairingManager(instance, pairingManagerProvider.get());
    injectDataStore(instance, dataStoreProvider.get());
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.PairingActivity.pairingManager")
  public static void injectPairingManager(PairingActivity instance, PairingManager pairingManager) {
    instance.pairingManager = pairingManager;
  }

  @InjectedFieldSignature("com.safenest.child.presentation.ui.PairingActivity.dataStore")
  public static void injectDataStore(PairingActivity instance, DataStoreManager dataStore) {
    instance.dataStore = dataStore;
  }
}
