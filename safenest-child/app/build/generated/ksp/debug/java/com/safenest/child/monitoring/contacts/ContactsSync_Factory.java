package com.safenest.child.monitoring.contacts;

import android.content.Context;
import com.safenest.child.core.supabase.SupabaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class ContactsSync_Factory implements Factory<ContactsSync> {
  private final Provider<Context> contextProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public ContactsSync_Factory(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    this.contextProvider = contextProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public ContactsSync get() {
    return newInstance(contextProvider.get(), supabaseRepoProvider.get());
  }

  public static ContactsSync_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new ContactsSync_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static ContactsSync_Factory create(Provider<Context> contextProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new ContactsSync_Factory(contextProvider, supabaseRepoProvider);
  }

  public static ContactsSync newInstance(Context context, SupabaseRepository supabaseRepo) {
    return new ContactsSync(context, supabaseRepo);
  }
}
