package com.safenest.parent;

import androidx.hilt.work.HiltWrapper_WorkerFactoryModule;
import com.safenest.child.schedule.ScheduleBootReceiver_GeneratedInjector;
import com.safenest.parent.di.AppModule;
import com.safenest.parent.di.DatabaseModule;
import com.safenest.parent.di.FirebaseModule;
import com.safenest.parent.di.RepositoryModule;
import com.safenest.parent.presentation.activity.ActivityViewModel_HiltModules;
import com.safenest.parent.presentation.alerts.AlertsViewModel_HiltModules;
import com.safenest.parent.presentation.auth.AuthViewModel_HiltModules;
import com.safenest.parent.presentation.chat.ChatViewModel_HiltModules;
import com.safenest.parent.presentation.contacts.ContactsViewModel_HiltModules;
import com.safenest.parent.presentation.controls.ControlsViewModel_HiltModules;
import com.safenest.parent.presentation.device.DeviceEventsViewModel_HiltModules;
import com.safenest.parent.presentation.device.DeviceViewModel_HiltModules;
import com.safenest.parent.presentation.home.HomeViewModel_HiltModules;
import com.safenest.parent.presentation.keywords.KeywordsViewModel_HiltModules;
import com.safenest.parent.presentation.limits.AppLimitsViewModel_HiltModules;
import com.safenest.parent.presentation.live.LiveViewModel_HiltModules;
import com.safenest.parent.presentation.location.LocationViewModel_HiltModules;
import com.safenest.parent.presentation.locationhistory.LocationHistoryViewModel_HiltModules;
import com.safenest.parent.presentation.log.LogViewModel_HiltModules;
import com.safenest.parent.presentation.media.MediaViewModel_HiltModules;
import com.safenest.parent.presentation.messages.MessagesViewModel_HiltModules;
import com.safenest.parent.presentation.reports.ReportsViewModel_HiltModules;
import com.safenest.parent.presentation.rules.RulesViewModel_HiltModules;
import com.safenest.parent.presentation.schedule.RecordsViewModel_HiltModules;
import com.safenest.parent.presentation.schedule.ScheduleConfigViewModel_HiltModules;
import com.safenest.parent.presentation.schedule.ScheduleOverviewViewModel_HiltModules;
import com.safenest.parent.presentation.schedule.ScheduledMonitoringViewModel_HiltModules;
import com.safenest.parent.presentation.settings.SettingsViewModel_HiltModules;
import com.safenest.parent.presentation.setup.SetupViewModel_HiltModules;
import com.safenest.parent.presentation.sos.GlobalSosViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.CallsViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.GeofenceViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.InstalledAppsViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.SchedulesViewModel_HiltModules;
import com.safenest.parent.presentation.stubs.SosCenterViewModel_HiltModules;
import com.safenest.parent.presentation.web.SearchHistoryViewModel_HiltModules;
import com.safenest.parent.presentation.web.WebHistoryViewModel_HiltModules;
import com.safenest.parent.services.SafeNestFCMService_GeneratedInjector;
import com.safenest.parent.workers.BackgroundSyncWorker_HiltModule;
import com.safenest.parent.workers.LogCleanupWorker_HiltModule;
import dagger.Binds;
import dagger.Component;
import dagger.Module;
import dagger.Subcomponent;
import dagger.hilt.android.components.ActivityComponent;
import dagger.hilt.android.components.ActivityRetainedComponent;
import dagger.hilt.android.components.FragmentComponent;
import dagger.hilt.android.components.ServiceComponent;
import dagger.hilt.android.components.ViewComponent;
import dagger.hilt.android.components.ViewModelComponent;
import dagger.hilt.android.components.ViewWithFragmentComponent;
import dagger.hilt.android.flags.FragmentGetContextFix;
import dagger.hilt.android.flags.HiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.HiltViewModelFactory;
import dagger.hilt.android.internal.lifecycle.HiltWrapper_DefaultViewModelFactories_ActivityModule;
import dagger.hilt.android.internal.lifecycle.HiltWrapper_HiltViewModelFactory_ActivityCreatorEntryPoint;
import dagger.hilt.android.internal.lifecycle.HiltWrapper_HiltViewModelFactory_ViewModelModule;
import dagger.hilt.android.internal.managers.ActivityComponentManager;
import dagger.hilt.android.internal.managers.FragmentComponentManager;
import dagger.hilt.android.internal.managers.HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedComponentBuilderEntryPoint;
import dagger.hilt.android.internal.managers.HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedLifecycleEntryPoint;
import dagger.hilt.android.internal.managers.HiltWrapper_ActivityRetainedComponentManager_LifecycleModule;
import dagger.hilt.android.internal.managers.HiltWrapper_SavedStateHandleModule;
import dagger.hilt.android.internal.managers.ServiceComponentManager;
import dagger.hilt.android.internal.managers.ViewComponentManager;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.HiltWrapper_ActivityModule;
import dagger.hilt.android.scopes.ActivityRetainedScoped;
import dagger.hilt.android.scopes.ActivityScoped;
import dagger.hilt.android.scopes.FragmentScoped;
import dagger.hilt.android.scopes.ServiceScoped;
import dagger.hilt.android.scopes.ViewModelScoped;
import dagger.hilt.android.scopes.ViewScoped;
import dagger.hilt.components.SingletonComponent;
import dagger.hilt.internal.GeneratedComponent;
import dagger.hilt.migration.DisableInstallInCheck;
import javax.annotation.processing.Generated;
import javax.inject.Singleton;

@Generated("dagger.hilt.processor.internal.root.RootProcessor")
public final class SafeNestParentApp_HiltComponents {
  private SafeNestParentApp_HiltComponents() {
  }

  @Module(
      subcomponents = ServiceC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ServiceCBuilderModule {
    @Binds
    ServiceComponentBuilder bind(ServiceC.Builder builder);
  }

  @Module(
      subcomponents = ActivityRetainedC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ActivityRetainedCBuilderModule {
    @Binds
    ActivityRetainedComponentBuilder bind(ActivityRetainedC.Builder builder);
  }

  @Module(
      subcomponents = ActivityC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ActivityCBuilderModule {
    @Binds
    ActivityComponentBuilder bind(ActivityC.Builder builder);
  }

  @Module(
      subcomponents = ViewModelC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ViewModelCBuilderModule {
    @Binds
    ViewModelComponentBuilder bind(ViewModelC.Builder builder);
  }

  @Module(
      subcomponents = ViewC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ViewCBuilderModule {
    @Binds
    ViewComponentBuilder bind(ViewC.Builder builder);
  }

  @Module(
      subcomponents = FragmentC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface FragmentCBuilderModule {
    @Binds
    FragmentComponentBuilder bind(FragmentC.Builder builder);
  }

  @Module(
      subcomponents = ViewWithFragmentC.class
  )
  @DisableInstallInCheck
  @Generated("dagger.hilt.processor.internal.root.RootProcessor")
  abstract interface ViewWithFragmentCBuilderModule {
    @Binds
    ViewWithFragmentComponentBuilder bind(ViewWithFragmentC.Builder builder);
  }

  @Component(
      modules = {
          AppModule.class,
          ApplicationContextModule.class,
          BackgroundSyncWorker_HiltModule.class,
          DatabaseModule.class,
          FirebaseModule.class,
          HiltWrapper_FragmentGetContextFix_FragmentGetContextFixModule.class,
          HiltWrapper_WorkerFactoryModule.class,
          LogCleanupWorker_HiltModule.class,
          RepositoryModule.class,
          ActivityRetainedCBuilderModule.class,
          ServiceCBuilderModule.class
      }
  )
  @Singleton
  public abstract static class SingletonC implements ScheduleBootReceiver_GeneratedInjector,
      SafeNestParentApp_GeneratedInjector,
      FragmentGetContextFix.FragmentGetContextFixEntryPoint,
      HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedComponentBuilderEntryPoint,
      ServiceComponentManager.ServiceComponentBuilderEntryPoint,
      SingletonComponent,
      GeneratedComponent {
  }

  @Subcomponent
  @ServiceScoped
  public abstract static class ServiceC implements SafeNestFCMService_GeneratedInjector,
      ServiceComponent,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ServiceComponentBuilder {
    }
  }

  @Subcomponent(
      modules = {
          ActivityViewModel_HiltModules.KeyModule.class,
          AlertsViewModel_HiltModules.KeyModule.class,
          AppLimitsViewModel_HiltModules.KeyModule.class,
          AuthViewModel_HiltModules.KeyModule.class,
          CallsViewModel_HiltModules.KeyModule.class,
          ChatViewModel_HiltModules.KeyModule.class,
          ContactsViewModel_HiltModules.KeyModule.class,
          ControlsViewModel_HiltModules.KeyModule.class,
          DeviceEventsViewModel_HiltModules.KeyModule.class,
          DeviceViewModel_HiltModules.KeyModule.class,
          GeofenceViewModel_HiltModules.KeyModule.class,
          GlobalSosViewModel_HiltModules.KeyModule.class,
          HiltWrapper_ActivityRetainedComponentManager_LifecycleModule.class,
          HiltWrapper_SavedStateHandleModule.class,
          HomeViewModel_HiltModules.KeyModule.class,
          InstalledAppsViewModel_HiltModules.KeyModule.class,
          KeywordsViewModel_HiltModules.KeyModule.class,
          LiveViewModel_HiltModules.KeyModule.class,
          LocationHistoryViewModel_HiltModules.KeyModule.class,
          LocationViewModel_HiltModules.KeyModule.class,
          LogViewModel_HiltModules.KeyModule.class,
          MediaViewModel_HiltModules.KeyModule.class,
          MessagesViewModel_HiltModules.KeyModule.class,
          RecordsViewModel_HiltModules.KeyModule.class,
          ReportsViewModel_HiltModules.KeyModule.class,
          RulesViewModel_HiltModules.KeyModule.class,
          ActivityCBuilderModule.class,
          ViewModelCBuilderModule.class,
          ScheduleConfigViewModel_HiltModules.KeyModule.class,
          ScheduleOverviewViewModel_HiltModules.KeyModule.class,
          ScheduledMonitoringViewModel_HiltModules.KeyModule.class,
          SchedulesViewModel_HiltModules.KeyModule.class,
          SearchHistoryViewModel_HiltModules.KeyModule.class,
          SettingsViewModel_HiltModules.KeyModule.class,
          SetupViewModel_HiltModules.KeyModule.class,
          SosCenterViewModel_HiltModules.KeyModule.class,
          WebHistoryViewModel_HiltModules.KeyModule.class
      }
  )
  @ActivityRetainedScoped
  public abstract static class ActivityRetainedC implements ActivityRetainedComponent,
      ActivityComponentManager.ActivityComponentBuilderEntryPoint,
      HiltWrapper_ActivityRetainedComponentManager_ActivityRetainedLifecycleEntryPoint,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ActivityRetainedComponentBuilder {
    }
  }

  @Subcomponent(
      modules = {
          HiltWrapper_ActivityModule.class,
          HiltWrapper_DefaultViewModelFactories_ActivityModule.class,
          FragmentCBuilderModule.class,
          ViewCBuilderModule.class
      }
  )
  @ActivityScoped
  public abstract static class ActivityC implements MainActivity_GeneratedInjector,
      ActivityComponent,
      DefaultViewModelFactories.ActivityEntryPoint,
      HiltWrapper_HiltViewModelFactory_ActivityCreatorEntryPoint,
      FragmentComponentManager.FragmentComponentBuilderEntryPoint,
      ViewComponentManager.ViewComponentBuilderEntryPoint,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ActivityComponentBuilder {
    }
  }

  @Subcomponent(
      modules = {
          ActivityViewModel_HiltModules.BindsModule.class,
          AlertsViewModel_HiltModules.BindsModule.class,
          AppLimitsViewModel_HiltModules.BindsModule.class,
          AuthViewModel_HiltModules.BindsModule.class,
          CallsViewModel_HiltModules.BindsModule.class,
          ChatViewModel_HiltModules.BindsModule.class,
          ContactsViewModel_HiltModules.BindsModule.class,
          ControlsViewModel_HiltModules.BindsModule.class,
          DeviceEventsViewModel_HiltModules.BindsModule.class,
          DeviceViewModel_HiltModules.BindsModule.class,
          GeofenceViewModel_HiltModules.BindsModule.class,
          GlobalSosViewModel_HiltModules.BindsModule.class,
          HiltWrapper_HiltViewModelFactory_ViewModelModule.class,
          HomeViewModel_HiltModules.BindsModule.class,
          InstalledAppsViewModel_HiltModules.BindsModule.class,
          KeywordsViewModel_HiltModules.BindsModule.class,
          LiveViewModel_HiltModules.BindsModule.class,
          LocationHistoryViewModel_HiltModules.BindsModule.class,
          LocationViewModel_HiltModules.BindsModule.class,
          LogViewModel_HiltModules.BindsModule.class,
          MediaViewModel_HiltModules.BindsModule.class,
          MessagesViewModel_HiltModules.BindsModule.class,
          RecordsViewModel_HiltModules.BindsModule.class,
          ReportsViewModel_HiltModules.BindsModule.class,
          RulesViewModel_HiltModules.BindsModule.class,
          ScheduleConfigViewModel_HiltModules.BindsModule.class,
          ScheduleOverviewViewModel_HiltModules.BindsModule.class,
          ScheduledMonitoringViewModel_HiltModules.BindsModule.class,
          SchedulesViewModel_HiltModules.BindsModule.class,
          SearchHistoryViewModel_HiltModules.BindsModule.class,
          SettingsViewModel_HiltModules.BindsModule.class,
          SetupViewModel_HiltModules.BindsModule.class,
          SosCenterViewModel_HiltModules.BindsModule.class,
          WebHistoryViewModel_HiltModules.BindsModule.class
      }
  )
  @ViewModelScoped
  public abstract static class ViewModelC implements ViewModelComponent,
      HiltViewModelFactory.ViewModelFactoriesEntryPoint,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ViewModelComponentBuilder {
    }
  }

  @Subcomponent
  @ViewScoped
  public abstract static class ViewC implements ViewComponent,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ViewComponentBuilder {
    }
  }

  @Subcomponent(
      modules = ViewWithFragmentCBuilderModule.class
  )
  @FragmentScoped
  public abstract static class FragmentC implements FragmentComponent,
      DefaultViewModelFactories.FragmentEntryPoint,
      ViewComponentManager.ViewWithFragmentComponentBuilderEntryPoint,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends FragmentComponentBuilder {
    }
  }

  @Subcomponent
  @ViewScoped
  public abstract static class ViewWithFragmentC implements ViewWithFragmentComponent,
      GeneratedComponent {
    @Subcomponent.Builder
    abstract interface Builder extends ViewWithFragmentComponentBuilder {
    }
  }
}
