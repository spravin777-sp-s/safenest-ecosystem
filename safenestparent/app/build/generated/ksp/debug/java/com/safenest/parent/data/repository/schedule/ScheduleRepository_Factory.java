package com.safenest.parent.data.repository.schedule;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.github.jan.supabase.SupabaseClient;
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
public final class ScheduleRepository_Factory implements Factory<ScheduleRepository> {
  private final Provider<SupabaseClient> supabaseClientProvider;

  public ScheduleRepository_Factory(Provider<SupabaseClient> supabaseClientProvider) {
    this.supabaseClientProvider = supabaseClientProvider;
  }

  @Override
  public ScheduleRepository get() {
    return newInstance(supabaseClientProvider.get());
  }

  public static ScheduleRepository_Factory create(
      javax.inject.Provider<SupabaseClient> supabaseClientProvider) {
    return new ScheduleRepository_Factory(Providers.asDaggerProvider(supabaseClientProvider));
  }

  public static ScheduleRepository_Factory create(Provider<SupabaseClient> supabaseClientProvider) {
    return new ScheduleRepository_Factory(supabaseClientProvider);
  }

  public static ScheduleRepository newInstance(SupabaseClient supabaseClient) {
    return new ScheduleRepository(supabaseClient);
  }
}
