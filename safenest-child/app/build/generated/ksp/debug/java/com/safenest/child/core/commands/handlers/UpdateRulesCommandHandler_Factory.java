package com.safenest.child.core.commands.handlers;

import com.safenest.child.core.enforcement.RulesManager;
import com.safenest.child.core.supabase.SupabaseRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class UpdateRulesCommandHandler_Factory implements Factory<UpdateRulesCommandHandler> {
  private final Provider<RulesManager> rulesManagerProvider;

  private final Provider<SupabaseRepository> supabaseRepoProvider;

  public UpdateRulesCommandHandler_Factory(Provider<RulesManager> rulesManagerProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    this.rulesManagerProvider = rulesManagerProvider;
    this.supabaseRepoProvider = supabaseRepoProvider;
  }

  @Override
  public UpdateRulesCommandHandler get() {
    return newInstance(rulesManagerProvider.get(), supabaseRepoProvider.get());
  }

  public static UpdateRulesCommandHandler_Factory create(
      javax.inject.Provider<RulesManager> rulesManagerProvider,
      javax.inject.Provider<SupabaseRepository> supabaseRepoProvider) {
    return new UpdateRulesCommandHandler_Factory(Providers.asDaggerProvider(rulesManagerProvider), Providers.asDaggerProvider(supabaseRepoProvider));
  }

  public static UpdateRulesCommandHandler_Factory create(
      Provider<RulesManager> rulesManagerProvider,
      Provider<SupabaseRepository> supabaseRepoProvider) {
    return new UpdateRulesCommandHandler_Factory(rulesManagerProvider, supabaseRepoProvider);
  }

  public static UpdateRulesCommandHandler newInstance(RulesManager rulesManager,
      SupabaseRepository supabaseRepo) {
    return new UpdateRulesCommandHandler(rulesManager, supabaseRepo);
  }
}
