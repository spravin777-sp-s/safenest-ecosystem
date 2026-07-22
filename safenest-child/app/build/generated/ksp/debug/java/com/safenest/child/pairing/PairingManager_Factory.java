package com.safenest.child.pairing;

import com.google.firebase.firestore.FirebaseFirestore;
import com.safenest.child.core.supabase.SupabaseManager;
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
public final class PairingManager_Factory implements Factory<PairingManager> {
  private final Provider<SupabaseManager> supabaseManagerProvider;

  private final Provider<FirebaseFirestore> firestoreProvider;

  public PairingManager_Factory(Provider<SupabaseManager> supabaseManagerProvider,
      Provider<FirebaseFirestore> firestoreProvider) {
    this.supabaseManagerProvider = supabaseManagerProvider;
    this.firestoreProvider = firestoreProvider;
  }

  @Override
  public PairingManager get() {
    return newInstance(supabaseManagerProvider.get(), firestoreProvider.get());
  }

  public static PairingManager_Factory create(
      javax.inject.Provider<SupabaseManager> supabaseManagerProvider,
      javax.inject.Provider<FirebaseFirestore> firestoreProvider) {
    return new PairingManager_Factory(Providers.asDaggerProvider(supabaseManagerProvider), Providers.asDaggerProvider(firestoreProvider));
  }

  public static PairingManager_Factory create(Provider<SupabaseManager> supabaseManagerProvider,
      Provider<FirebaseFirestore> firestoreProvider) {
    return new PairingManager_Factory(supabaseManagerProvider, firestoreProvider);
  }

  public static PairingManager newInstance(SupabaseManager supabaseManager,
      FirebaseFirestore firestore) {
    return new PairingManager(supabaseManager, firestore);
  }
}
