package com.safenest.parent.presentation.chat;

import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.FcmDataSource;
import com.safenest.parent.data.remote.FirestoreDataSource;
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
public final class ChatViewModel_Factory implements Factory<ChatViewModel> {
  private final Provider<FirestoreDataSource> firestoreDataSourceProvider;

  private final Provider<FcmDataSource> fcmDataSourceProvider;

  private final Provider<ParentDataStore> dataStoreProvider;

  public ChatViewModel_Factory(Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<FcmDataSource> fcmDataSourceProvider, Provider<ParentDataStore> dataStoreProvider) {
    this.firestoreDataSourceProvider = firestoreDataSourceProvider;
    this.fcmDataSourceProvider = fcmDataSourceProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public ChatViewModel get() {
    return newInstance(firestoreDataSourceProvider.get(), fcmDataSourceProvider.get(), dataStoreProvider.get());
  }

  public static ChatViewModel_Factory create(
      javax.inject.Provider<FirestoreDataSource> firestoreDataSourceProvider,
      javax.inject.Provider<FcmDataSource> fcmDataSourceProvider,
      javax.inject.Provider<ParentDataStore> dataStoreProvider) {
    return new ChatViewModel_Factory(Providers.asDaggerProvider(firestoreDataSourceProvider), Providers.asDaggerProvider(fcmDataSourceProvider), Providers.asDaggerProvider(dataStoreProvider));
  }

  public static ChatViewModel_Factory create(
      Provider<FirestoreDataSource> firestoreDataSourceProvider,
      Provider<FcmDataSource> fcmDataSourceProvider, Provider<ParentDataStore> dataStoreProvider) {
    return new ChatViewModel_Factory(firestoreDataSourceProvider, fcmDataSourceProvider, dataStoreProvider);
  }

  public static ChatViewModel newInstance(FirestoreDataSource firestoreDataSource,
      FcmDataSource fcmDataSource, ParentDataStore dataStore) {
    return new ChatViewModel(firestoreDataSource, fcmDataSource, dataStore);
  }
}
