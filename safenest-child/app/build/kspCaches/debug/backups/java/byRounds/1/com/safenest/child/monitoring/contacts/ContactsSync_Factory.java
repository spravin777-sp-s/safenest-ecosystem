package com.safenest.child.monitoring.contacts;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class ContactsSync_Factory implements Factory<ContactsSync> {
  @Override
  public ContactsSync get() {
    return newInstance();
  }

  public static ContactsSync_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ContactsSync newInstance() {
    return new ContactsSync();
  }

  private static final class InstanceHolder {
    static final ContactsSync_Factory INSTANCE = new ContactsSync_Factory();
  }
}
