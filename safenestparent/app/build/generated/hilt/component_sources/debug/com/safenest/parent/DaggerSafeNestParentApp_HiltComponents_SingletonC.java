package com.safenest.parent;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.safenest.child.schedule.ScheduleBootReceiver;
import com.safenest.child.schedule.ScheduleBootReceiver_MembersInjector;
import com.safenest.parent.data.local.ParentDataStore;
import com.safenest.parent.data.remote.FcmDataSource;
import com.safenest.parent.data.remote.FirebaseManager;
import com.safenest.parent.data.remote.FirestoreDataSource;
import com.safenest.parent.data.remote.LogRepository;
import com.safenest.parent.data.remote.NominatimGeocoder;
import com.safenest.parent.data.repository.schedule.ScheduleRepository;
import com.safenest.parent.di.AppModule_ProvideOkHttpClientFactory;
import com.safenest.parent.di.FirebaseModule_ProvideFirebaseAuthFactory;
import com.safenest.parent.di.FirebaseModule_ProvideFirebaseFirestoreFactory;
import com.safenest.parent.presentation.activity.ActivityViewModel;
import com.safenest.parent.presentation.activity.ActivityViewModel_HiltModules;
import com.safenest.parent.presentation.activity.ActivityViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.activity.ActivityViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.alerts.AlertsViewModel;
import com.safenest.parent.presentation.alerts.AlertsViewModel_HiltModules;
import com.safenest.parent.presentation.alerts.AlertsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.alerts.AlertsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.auth.AuthViewModel;
import com.safenest.parent.presentation.auth.AuthViewModel_HiltModules;
import com.safenest.parent.presentation.auth.AuthViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.auth.AuthViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.chat.ChatViewModel;
import com.safenest.parent.presentation.chat.ChatViewModel_HiltModules;
import com.safenest.parent.presentation.chat.ChatViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.chat.ChatViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.contacts.ContactsViewModel;
import com.safenest.parent.presentation.contacts.ContactsViewModel_HiltModules;
import com.safenest.parent.presentation.contacts.ContactsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.contacts.ContactsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.controls.ControlsViewModel;
import com.safenest.parent.presentation.controls.ControlsViewModel_HiltModules;
import com.safenest.parent.presentation.controls.ControlsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.controls.ControlsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.device.DeviceEventsViewModel;
import com.safenest.parent.presentation.device.DeviceEventsViewModel_HiltModules;
import com.safenest.parent.presentation.device.DeviceEventsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.device.DeviceEventsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.device.DeviceViewModel;
import com.safenest.parent.presentation.device.DeviceViewModel_HiltModules;
import com.safenest.parent.presentation.device.DeviceViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.device.DeviceViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.home.HomeViewModel;
import com.safenest.parent.presentation.home.HomeViewModel_HiltModules;
import com.safenest.parent.presentation.home.HomeViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.home.HomeViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.keywords.KeywordsViewModel;
import com.safenest.parent.presentation.keywords.KeywordsViewModel_HiltModules;
import com.safenest.parent.presentation.keywords.KeywordsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.keywords.KeywordsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.limits.AppLimitsViewModel;
import com.safenest.parent.presentation.limits.AppLimitsViewModel_HiltModules;
import com.safenest.parent.presentation.limits.AppLimitsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.limits.AppLimitsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.live.LiveViewModel;
import com.safenest.parent.presentation.live.LiveViewModel_HiltModules;
import com.safenest.parent.presentation.live.LiveViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.live.LiveViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.location.LocationViewModel;
import com.safenest.parent.presentation.location.LocationViewModel_HiltModules;
import com.safenest.parent.presentation.location.LocationViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.location.LocationViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.locationhistory.LocationHistoryViewModel;
import com.safenest.parent.presentation.locationhistory.LocationHistoryViewModel_HiltModules;
import com.safenest.parent.presentation.locationhistory.LocationHistoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.locationhistory.LocationHistoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.log.LogViewModel;
import com.safenest.parent.presentation.log.LogViewModel_HiltModules;
import com.safenest.parent.presentation.log.LogViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.log.LogViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.media.MediaViewModel;
import com.safenest.parent.presentation.media.MediaViewModel_HiltModules;
import com.safenest.parent.presentation.media.MediaViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.media.MediaViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.messages.MessagesViewModel;
import com.safenest.parent.presentation.messages.MessagesViewModel_HiltModules;
import com.safenest.parent.presentation.messages.MessagesViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.messages.MessagesViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.reports.ReportsViewModel;
import com.safenest.parent.presentation.reports.ReportsViewModel_HiltModules;
import com.safenest.parent.presentation.reports.ReportsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.reports.ReportsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.rules.RulesViewModel;
import com.safenest.parent.presentation.rules.RulesViewModel_HiltModules;
import com.safenest.parent.presentation.rules.RulesViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.rules.RulesViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.schedule.RecordsViewModel;
import com.safenest.parent.presentation.schedule.RecordsViewModel_HiltModules;
import com.safenest.parent.presentation.schedule.RecordsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.schedule.RecordsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.schedule.ScheduleConfigViewModel;
import com.safenest.parent.presentation.schedule.ScheduleConfigViewModel_HiltModules;
import com.safenest.parent.presentation.schedule.ScheduleConfigViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.schedule.ScheduleConfigViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.schedule.ScheduleOverviewViewModel;
import com.safenest.parent.presentation.schedule.ScheduleOverviewViewModel_HiltModules;
import com.safenest.parent.presentation.schedule.ScheduleOverviewViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.schedule.ScheduleOverviewViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.schedule.ScheduledMonitoringViewModel;
import com.safenest.parent.presentation.schedule.ScheduledMonitoringViewModel_HiltModules;
import com.safenest.parent.presentation.schedule.ScheduledMonitoringViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.schedule.ScheduledMonitoringViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.settings.SettingsViewModel;
import com.safenest.parent.presentation.settings.SettingsViewModel_HiltModules;
import com.safenest.parent.presentation.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.setup.SetupViewModel;
import com.safenest.parent.presentation.setup.SetupViewModel_HiltModules;
import com.safenest.parent.presentation.setup.SetupViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.setup.SetupViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.sos.GlobalSosViewModel;
import com.safenest.parent.presentation.sos.GlobalSosViewModel_HiltModules;
import com.safenest.parent.presentation.sos.GlobalSosViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.sos.GlobalSosViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.stubs.CallsViewModel;
import com.safenest.parent.presentation.stubs.CallsViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.CallsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.stubs.CallsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.stubs.GeofenceViewModel;
import com.safenest.parent.presentation.stubs.GeofenceViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.GeofenceViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.stubs.GeofenceViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.stubs.InstalledAppsViewModel;
import com.safenest.parent.presentation.stubs.InstalledAppsViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.InstalledAppsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.stubs.InstalledAppsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.stubs.SchedulesViewModel;
import com.safenest.parent.presentation.stubs.SchedulesViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.SchedulesViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.stubs.SchedulesViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.stubs.SosCenterViewModel;
import com.safenest.parent.presentation.stubs.SosCenterViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.SosCenterViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.stubs.SosCenterViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.web.SearchHistoryViewModel;
import com.safenest.parent.presentation.web.SearchHistoryViewModel_HiltModules;
import com.safenest.parent.presentation.web.SearchHistoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.web.SearchHistoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.presentation.web.WebHistoryViewModel;
import com.safenest.parent.presentation.web.WebHistoryViewModel_HiltModules;
import com.safenest.parent.presentation.web.WebHistoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.safenest.parent.presentation.web.WebHistoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.safenest.parent.services.SafeNestFCMService;
import com.safenest.parent.services.SafeNestFCMService_MembersInjector;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import okhttp3.OkHttpClient;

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
public final class DaggerSafeNestParentApp_HiltComponents_SingletonC {
  private DaggerSafeNestParentApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public SafeNestParentApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements SafeNestParentApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public SafeNestParentApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements SafeNestParentApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public SafeNestParentApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements SafeNestParentApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public SafeNestParentApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements SafeNestParentApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public SafeNestParentApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements SafeNestParentApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public SafeNestParentApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements SafeNestParentApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public SafeNestParentApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements SafeNestParentApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public SafeNestParentApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends SafeNestParentApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends SafeNestParentApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends SafeNestParentApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends SafeNestParentApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(ImmutableMap.<String, Boolean>builderWithExpectedSize(33).put(ActivityViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ActivityViewModel_HiltModules.KeyModule.provide()).put(AlertsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, AlertsViewModel_HiltModules.KeyModule.provide()).put(AppLimitsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, AppLimitsViewModel_HiltModules.KeyModule.provide()).put(AuthViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, AuthViewModel_HiltModules.KeyModule.provide()).put(CallsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, CallsViewModel_HiltModules.KeyModule.provide()).put(ChatViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ChatViewModel_HiltModules.KeyModule.provide()).put(ContactsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ContactsViewModel_HiltModules.KeyModule.provide()).put(ControlsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ControlsViewModel_HiltModules.KeyModule.provide()).put(DeviceEventsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, DeviceEventsViewModel_HiltModules.KeyModule.provide()).put(DeviceViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, DeviceViewModel_HiltModules.KeyModule.provide()).put(GeofenceViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, GeofenceViewModel_HiltModules.KeyModule.provide()).put(GlobalSosViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, GlobalSosViewModel_HiltModules.KeyModule.provide()).put(HomeViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, HomeViewModel_HiltModules.KeyModule.provide()).put(InstalledAppsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, InstalledAppsViewModel_HiltModules.KeyModule.provide()).put(KeywordsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, KeywordsViewModel_HiltModules.KeyModule.provide()).put(LiveViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, LiveViewModel_HiltModules.KeyModule.provide()).put(LocationHistoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, LocationHistoryViewModel_HiltModules.KeyModule.provide()).put(LocationViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, LocationViewModel_HiltModules.KeyModule.provide()).put(LogViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, LogViewModel_HiltModules.KeyModule.provide()).put(MediaViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MediaViewModel_HiltModules.KeyModule.provide()).put(MessagesViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MessagesViewModel_HiltModules.KeyModule.provide()).put(RecordsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, RecordsViewModel_HiltModules.KeyModule.provide()).put(ReportsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ReportsViewModel_HiltModules.KeyModule.provide()).put(RulesViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, RulesViewModel_HiltModules.KeyModule.provide()).put(ScheduleConfigViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ScheduleConfigViewModel_HiltModules.KeyModule.provide()).put(ScheduleOverviewViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ScheduleOverviewViewModel_HiltModules.KeyModule.provide()).put(ScheduledMonitoringViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ScheduledMonitoringViewModel_HiltModules.KeyModule.provide()).put(SchedulesViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SchedulesViewModel_HiltModules.KeyModule.provide()).put(SearchHistoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SearchHistoryViewModel_HiltModules.KeyModule.provide()).put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide()).put(SetupViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SetupViewModel_HiltModules.KeyModule.provide()).put(SosCenterViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SosCenterViewModel_HiltModules.KeyModule.provide()).put(WebHistoryViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, WebHistoryViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }
  }

  private static final class ViewModelCImpl extends SafeNestParentApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<ActivityViewModel> activityViewModelProvider;

    private Provider<AlertsViewModel> alertsViewModelProvider;

    private Provider<AppLimitsViewModel> appLimitsViewModelProvider;

    private Provider<AuthViewModel> authViewModelProvider;

    private Provider<CallsViewModel> callsViewModelProvider;

    private Provider<ChatViewModel> chatViewModelProvider;

    private Provider<ContactsViewModel> contactsViewModelProvider;

    private Provider<ControlsViewModel> controlsViewModelProvider;

    private Provider<DeviceEventsViewModel> deviceEventsViewModelProvider;

    private Provider<DeviceViewModel> deviceViewModelProvider;

    private Provider<GeofenceViewModel> geofenceViewModelProvider;

    private Provider<GlobalSosViewModel> globalSosViewModelProvider;

    private Provider<HomeViewModel> homeViewModelProvider;

    private Provider<InstalledAppsViewModel> installedAppsViewModelProvider;

    private Provider<KeywordsViewModel> keywordsViewModelProvider;

    private Provider<LiveViewModel> liveViewModelProvider;

    private Provider<LocationHistoryViewModel> locationHistoryViewModelProvider;

    private Provider<LocationViewModel> locationViewModelProvider;

    private Provider<LogViewModel> logViewModelProvider;

    private Provider<MediaViewModel> mediaViewModelProvider;

    private Provider<MessagesViewModel> messagesViewModelProvider;

    private Provider<RecordsViewModel> recordsViewModelProvider;

    private Provider<ReportsViewModel> reportsViewModelProvider;

    private Provider<RulesViewModel> rulesViewModelProvider;

    private Provider<ScheduleConfigViewModel> scheduleConfigViewModelProvider;

    private Provider<ScheduleOverviewViewModel> scheduleOverviewViewModelProvider;

    private Provider<ScheduledMonitoringViewModel> scheduledMonitoringViewModelProvider;

    private Provider<SchedulesViewModel> schedulesViewModelProvider;

    private Provider<SearchHistoryViewModel> searchHistoryViewModelProvider;

    private Provider<SettingsViewModel> settingsViewModelProvider;

    private Provider<SetupViewModel> setupViewModelProvider;

    private Provider<SosCenterViewModel> sosCenterViewModelProvider;

    private Provider<WebHistoryViewModel> webHistoryViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);
      initialize2(savedStateHandleParam, viewModelLifecycleParam);

    }

    private NominatimGeocoder nominatimGeocoder() {
      return new NominatimGeocoder(singletonCImpl.provideOkHttpClientProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.activityViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.alertsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.appLimitsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.authViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.callsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.chatViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.contactsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.controlsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.deviceEventsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
      this.deviceViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 9);
      this.geofenceViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 10);
      this.globalSosViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 11);
      this.homeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 12);
      this.installedAppsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 13);
      this.keywordsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 14);
      this.liveViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 15);
      this.locationHistoryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 16);
      this.locationViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 17);
      this.logViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 18);
      this.mediaViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 19);
      this.messagesViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 20);
      this.recordsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 21);
      this.reportsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 22);
      this.rulesViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 23);
      this.scheduleConfigViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 24);
    }

    @SuppressWarnings("unchecked")
    private void initialize2(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.scheduleOverviewViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 25);
      this.scheduledMonitoringViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 26);
      this.schedulesViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 27);
      this.searchHistoryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 28);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 29);
      this.setupViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 30);
      this.sosCenterViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 31);
      this.webHistoryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 32);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(ImmutableMap.<String, javax.inject.Provider<ViewModel>>builderWithExpectedSize(33).put(ActivityViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) activityViewModelProvider)).put(AlertsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) alertsViewModelProvider)).put(AppLimitsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) appLimitsViewModelProvider)).put(AuthViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) authViewModelProvider)).put(CallsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) callsViewModelProvider)).put(ChatViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) chatViewModelProvider)).put(ContactsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) contactsViewModelProvider)).put(ControlsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) controlsViewModelProvider)).put(DeviceEventsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) deviceEventsViewModelProvider)).put(DeviceViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) deviceViewModelProvider)).put(GeofenceViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) geofenceViewModelProvider)).put(GlobalSosViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) globalSosViewModelProvider)).put(HomeViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) homeViewModelProvider)).put(InstalledAppsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) installedAppsViewModelProvider)).put(KeywordsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) keywordsViewModelProvider)).put(LiveViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) liveViewModelProvider)).put(LocationHistoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) locationHistoryViewModelProvider)).put(LocationViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) locationViewModelProvider)).put(LogViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) logViewModelProvider)).put(MediaViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) mediaViewModelProvider)).put(MessagesViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) messagesViewModelProvider)).put(RecordsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) recordsViewModelProvider)).put(ReportsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) reportsViewModelProvider)).put(RulesViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) rulesViewModelProvider)).put(ScheduleConfigViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) scheduleConfigViewModelProvider)).put(ScheduleOverviewViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) scheduleOverviewViewModelProvider)).put(ScheduledMonitoringViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) scheduledMonitoringViewModelProvider)).put(SchedulesViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) schedulesViewModelProvider)).put(SearchHistoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) searchHistoryViewModelProvider)).put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) settingsViewModelProvider)).put(SetupViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) setupViewModelProvider)).put(SosCenterViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) sosCenterViewModelProvider)).put(WebHistoryViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) webHistoryViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return ImmutableMap.<Class<?>, Object>of();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.safenest.parent.presentation.activity.ActivityViewModel 
          return (T) new ActivityViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 1: // com.safenest.parent.presentation.alerts.AlertsViewModel 
          return (T) new AlertsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 2: // com.safenest.parent.presentation.limits.AppLimitsViewModel 
          return (T) new AppLimitsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get(), singletonCImpl.fcmDataSourceProvider.get(), singletonCImpl.firebaseManagerProvider.get());

          case 3: // com.safenest.parent.presentation.auth.AuthViewModel 
          return (T) new AuthViewModel(singletonCImpl.firebaseManagerProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 4: // com.safenest.parent.presentation.stubs.CallsViewModel 
          return (T) new CallsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 5: // com.safenest.parent.presentation.chat.ChatViewModel 
          return (T) new ChatViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.fcmDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 6: // com.safenest.parent.presentation.contacts.ContactsViewModel 
          return (T) new ContactsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 7: // com.safenest.parent.presentation.controls.ControlsViewModel 
          return (T) new ControlsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.fcmDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get(), singletonCImpl.firebaseManagerProvider.get());

          case 8: // com.safenest.parent.presentation.device.DeviceEventsViewModel 
          return (T) new DeviceEventsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 9: // com.safenest.parent.presentation.device.DeviceViewModel 
          return (T) new DeviceViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 10: // com.safenest.parent.presentation.stubs.GeofenceViewModel 
          return (T) new GeofenceViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 11: // com.safenest.parent.presentation.sos.GlobalSosViewModel 
          return (T) new GlobalSosViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 12: // com.safenest.parent.presentation.home.HomeViewModel 
          return (T) new HomeViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.logRepositoryProvider.get(), singletonCImpl.parentDataStoreProvider.get(), viewModelCImpl.nominatimGeocoder());

          case 13: // com.safenest.parent.presentation.stubs.InstalledAppsViewModel 
          return (T) new InstalledAppsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 14: // com.safenest.parent.presentation.keywords.KeywordsViewModel 
          return (T) new KeywordsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 15: // com.safenest.parent.presentation.live.LiveViewModel 
          return (T) new LiveViewModel(singletonCImpl.firestoreDataSourceProvider.get());

          case 16: // com.safenest.parent.presentation.locationhistory.LocationHistoryViewModel 
          return (T) new LocationHistoryViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 17: // com.safenest.parent.presentation.location.LocationViewModel 
          return (T) new LocationViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get(), viewModelCImpl.nominatimGeocoder());

          case 18: // com.safenest.parent.presentation.log.LogViewModel 
          return (T) new LogViewModel(singletonCImpl.logRepositoryProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 19: // com.safenest.parent.presentation.media.MediaViewModel 
          return (T) new MediaViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 20: // com.safenest.parent.presentation.messages.MessagesViewModel 
          return (T) new MessagesViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 21: // com.safenest.parent.presentation.schedule.RecordsViewModel 
          return (T) new RecordsViewModel(singletonCImpl.scheduleRepositoryProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 22: // com.safenest.parent.presentation.reports.ReportsViewModel 
          return (T) new ReportsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 23: // com.safenest.parent.presentation.rules.RulesViewModel 
          return (T) new RulesViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get(), singletonCImpl.fcmDataSourceProvider.get(), singletonCImpl.firebaseManagerProvider.get());

          case 24: // com.safenest.parent.presentation.schedule.ScheduleConfigViewModel 
          return (T) new ScheduleConfigViewModel(singletonCImpl.scheduleRepositoryProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 25: // com.safenest.parent.presentation.schedule.ScheduleOverviewViewModel 
          return (T) new ScheduleOverviewViewModel(singletonCImpl.scheduleRepositoryProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 26: // com.safenest.parent.presentation.schedule.ScheduledMonitoringViewModel 
          return (T) new ScheduledMonitoringViewModel(singletonCImpl.scheduleRepositoryProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 27: // com.safenest.parent.presentation.stubs.SchedulesViewModel 
          return (T) new SchedulesViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 28: // com.safenest.parent.presentation.web.SearchHistoryViewModel 
          return (T) new SearchHistoryViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 29: // com.safenest.parent.presentation.settings.SettingsViewModel 
          return (T) new SettingsViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get(), singletonCImpl.firebaseManagerProvider.get());

          case 30: // com.safenest.parent.presentation.setup.SetupViewModel 
          return (T) new SetupViewModel(singletonCImpl.firebaseManagerProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 31: // com.safenest.parent.presentation.stubs.SosCenterViewModel 
          return (T) new SosCenterViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          case 32: // com.safenest.parent.presentation.web.WebHistoryViewModel 
          return (T) new WebHistoryViewModel(singletonCImpl.firestoreDataSourceProvider.get(), singletonCImpl.parentDataStoreProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends SafeNestParentApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends SafeNestParentApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectSafeNestFCMService(SafeNestFCMService safeNestFCMService) {
      injectSafeNestFCMService2(safeNestFCMService);
    }

    @CanIgnoreReturnValue
    private SafeNestFCMService injectSafeNestFCMService2(SafeNestFCMService instance) {
      SafeNestFCMService_MembersInjector.injectFirebaseManager(instance, singletonCImpl.firebaseManagerProvider.get());
      return instance;
    }
  }

  private static final class SingletonCImpl extends SafeNestParentApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<FirebaseFirestore> provideFirebaseFirestoreProvider;

    private Provider<FirebaseAuth> provideFirebaseAuthProvider;

    private Provider<ScheduleRepository> scheduleRepositoryProvider;

    private Provider<ParentDataStore> parentDataStoreProvider;

    private Provider<FirebaseManager> firebaseManagerProvider;

    private Provider<FirestoreDataSource> firestoreDataSourceProvider;

    private Provider<OkHttpClient> provideOkHttpClientProvider;

    private Provider<FcmDataSource> fcmDataSourceProvider;

    private Provider<LogRepository> logRepositoryProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideFirebaseFirestoreProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseFirestore>(singletonCImpl, 1));
      this.provideFirebaseAuthProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseAuth>(singletonCImpl, 2));
      this.scheduleRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ScheduleRepository>(singletonCImpl, 0));
      this.parentDataStoreProvider = DoubleCheck.provider(new SwitchingProvider<ParentDataStore>(singletonCImpl, 3));
      this.firebaseManagerProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseManager>(singletonCImpl, 5));
      this.firestoreDataSourceProvider = DoubleCheck.provider(new SwitchingProvider<FirestoreDataSource>(singletonCImpl, 4));
      this.provideOkHttpClientProvider = DoubleCheck.provider(new SwitchingProvider<OkHttpClient>(singletonCImpl, 7));
      this.fcmDataSourceProvider = DoubleCheck.provider(new SwitchingProvider<FcmDataSource>(singletonCImpl, 6));
      this.logRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<LogRepository>(singletonCImpl, 8));
    }

    @Override
    public void injectScheduleBootReceiver(ScheduleBootReceiver scheduleBootReceiver) {
      injectScheduleBootReceiver2(scheduleBootReceiver);
    }

    @Override
    public void injectSafeNestParentApp(SafeNestParentApp safeNestParentApp) {
      injectSafeNestParentApp2(safeNestParentApp);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return ImmutableSet.<Boolean>of();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    @CanIgnoreReturnValue
    private ScheduleBootReceiver injectScheduleBootReceiver2(ScheduleBootReceiver instance) {
      ScheduleBootReceiver_MembersInjector.injectRepo(instance, scheduleRepositoryProvider.get());
      ScheduleBootReceiver_MembersInjector.injectDataStore(instance, parentDataStoreProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private SafeNestParentApp injectSafeNestParentApp2(SafeNestParentApp instance2) {
      SafeNestParentApp_MembersInjector.injectRepo(instance2, scheduleRepositoryProvider.get());
      return instance2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.safenest.parent.data.repository.schedule.ScheduleRepository 
          return (T) new ScheduleRepository(singletonCImpl.provideFirebaseFirestoreProvider.get(), singletonCImpl.provideFirebaseAuthProvider.get());

          case 1: // com.google.firebase.firestore.FirebaseFirestore 
          return (T) FirebaseModule_ProvideFirebaseFirestoreFactory.provideFirebaseFirestore();

          case 2: // com.google.firebase.auth.FirebaseAuth 
          return (T) FirebaseModule_ProvideFirebaseAuthFactory.provideFirebaseAuth();

          case 3: // com.safenest.parent.data.local.ParentDataStore 
          return (T) new ParentDataStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 4: // com.safenest.parent.data.remote.FirestoreDataSource 
          return (T) new FirestoreDataSource(singletonCImpl.firebaseManagerProvider.get());

          case 5: // com.safenest.parent.data.remote.FirebaseManager 
          return (T) new FirebaseManager();

          case 6: // com.safenest.parent.data.remote.FcmDataSource 
          return (T) new FcmDataSource(singletonCImpl.firebaseManagerProvider.get(), singletonCImpl.provideOkHttpClientProvider.get());

          case 7: // okhttp3.OkHttpClient 
          return (T) AppModule_ProvideOkHttpClientFactory.provideOkHttpClient();

          case 8: // com.safenest.parent.data.remote.LogRepository 
          return (T) new LogRepository(singletonCImpl.firebaseManagerProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
