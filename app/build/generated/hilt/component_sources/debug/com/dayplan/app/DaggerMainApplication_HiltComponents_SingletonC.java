package com.dayplan.app;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.datastore.core.DataStore;
import androidx.datastore.preferences.core.Preferences;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import com.dayplan.app.data.AppDatabase;
import com.dayplan.app.data.dao.AttachmentDao;
import com.dayplan.app.data.dao.HabitDao;
import com.dayplan.app.data.dao.PomodoroDao;
import com.dayplan.app.data.dao.SubTaskDao;
import com.dayplan.app.data.dao.TagDao;
import com.dayplan.app.data.dao.TaskDao;
import com.dayplan.app.data.dao.TaskListDao;
import com.dayplan.app.data.dao.TaskTemplateDao;
import com.dayplan.app.data.di.DatabaseModule_ProvideAppDatabaseFactory;
import com.dayplan.app.data.di.DatabaseModule_ProvideAttachmentDaoFactory;
import com.dayplan.app.data.di.DatabaseModule_ProvideDataStoreFactory;
import com.dayplan.app.data.di.DatabaseModule_ProvideHabitDaoFactory;
import com.dayplan.app.data.di.DatabaseModule_ProvidePomodoroDaoFactory;
import com.dayplan.app.data.di.DatabaseModule_ProvideSubTaskDaoFactory;
import com.dayplan.app.data.di.DatabaseModule_ProvideTagDaoFactory;
import com.dayplan.app.data.di.DatabaseModule_ProvideTaskDaoFactory;
import com.dayplan.app.data.di.DatabaseModule_ProvideTaskListDaoFactory;
import com.dayplan.app.data.di.DatabaseModule_ProvideTaskTemplateDaoFactory;
import com.dayplan.app.data.repository.AttachmentRepository;
import com.dayplan.app.data.repository.HabitRepository;
import com.dayplan.app.data.repository.PomodoroRepository;
import com.dayplan.app.data.repository.TagRepository;
import com.dayplan.app.data.repository.TaskRepository;
import com.dayplan.app.data.repository.TemplateRepository;
import com.dayplan.app.receiver.BootReceiver;
import com.dayplan.app.receiver.BootReceiver_MembersInjector;
import com.dayplan.app.service.DataExporter;
import com.dayplan.app.service.PomodoroService;
import com.dayplan.app.service.PomodoroService_MembersInjector;
import com.dayplan.app.service.ReminderScheduler;
import com.dayplan.app.service.TaskActionReceiver;
import com.dayplan.app.service.TaskActionReceiver_MembersInjector;
import com.dayplan.app.ui.ShareReceiverActivity;
import com.dayplan.app.ui.ShareReceiverActivity_MembersInjector;
import com.dayplan.app.ui.screens.calendar.CalendarViewModel;
import com.dayplan.app.ui.screens.calendar.CalendarViewModel_HiltModules;
import com.dayplan.app.ui.screens.calendar.CalendarViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.calendar.CalendarViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.dayplan.app.ui.screens.habits.HabitsViewModel;
import com.dayplan.app.ui.screens.habits.HabitsViewModel_HiltModules;
import com.dayplan.app.ui.screens.habits.HabitsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.habits.HabitsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.dayplan.app.ui.screens.home.HomeViewModel;
import com.dayplan.app.ui.screens.home.HomeViewModel_HiltModules;
import com.dayplan.app.ui.screens.home.HomeViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.home.HomeViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.dayplan.app.ui.screens.home.ListViewModel;
import com.dayplan.app.ui.screens.home.ListViewModel_HiltModules;
import com.dayplan.app.ui.screens.home.ListViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.home.ListViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.dayplan.app.ui.screens.pomodoro.PomodoroViewModel;
import com.dayplan.app.ui.screens.pomodoro.PomodoroViewModel_HiltModules;
import com.dayplan.app.ui.screens.pomodoro.PomodoroViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.pomodoro.PomodoroViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.dayplan.app.ui.screens.search.SearchViewModel;
import com.dayplan.app.ui.screens.search.SearchViewModel_HiltModules;
import com.dayplan.app.ui.screens.search.SearchViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.search.SearchViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.dayplan.app.ui.screens.settings.SettingsViewModel;
import com.dayplan.app.ui.screens.settings.SettingsViewModel_HiltModules;
import com.dayplan.app.ui.screens.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.dayplan.app.ui.screens.stats.StatsViewModel;
import com.dayplan.app.ui.screens.stats.StatsViewModel_HiltModules;
import com.dayplan.app.ui.screens.stats.StatsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.stats.StatsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.dayplan.app.ui.screens.task.TaskDetailViewModel;
import com.dayplan.app.ui.screens.task.TaskDetailViewModel_HiltModules;
import com.dayplan.app.ui.screens.task.TaskDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.task.TaskDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.dayplan.app.ui.screens.templates.TemplatesViewModel;
import com.dayplan.app.ui.screens.templates.TemplatesViewModel_HiltModules;
import com.dayplan.app.ui.screens.templates.TemplatesViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.dayplan.app.ui.screens.templates.TemplatesViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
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
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideApplicationFactory;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerMainApplication_HiltComponents_SingletonC {
  private DaggerMainApplication_HiltComponents_SingletonC() {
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

    public MainApplication_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements MainApplication_HiltComponents.ActivityRetainedC.Builder {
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
    public MainApplication_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements MainApplication_HiltComponents.ActivityC.Builder {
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
    public MainApplication_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements MainApplication_HiltComponents.FragmentC.Builder {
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
    public MainApplication_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements MainApplication_HiltComponents.ViewWithFragmentC.Builder {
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
    public MainApplication_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements MainApplication_HiltComponents.ViewC.Builder {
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
    public MainApplication_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements MainApplication_HiltComponents.ViewModelC.Builder {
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
    public MainApplication_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements MainApplication_HiltComponents.ServiceC.Builder {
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
    public MainApplication_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends MainApplication_HiltComponents.ViewWithFragmentC {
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

  private static final class FragmentCImpl extends MainApplication_HiltComponents.FragmentC {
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

  private static final class ViewCImpl extends MainApplication_HiltComponents.ViewC {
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

  private static final class ActivityCImpl extends MainApplication_HiltComponents.ActivityC {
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
      injectMainActivity2(mainActivity);
    }

    @Override
    public void injectShareReceiverActivity(ShareReceiverActivity shareReceiverActivity) {
      injectShareReceiverActivity2(shareReceiverActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(10).put(CalendarViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, CalendarViewModel_HiltModules.KeyModule.provide()).put(HabitsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, HabitsViewModel_HiltModules.KeyModule.provide()).put(HomeViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, HomeViewModel_HiltModules.KeyModule.provide()).put(ListViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ListViewModel_HiltModules.KeyModule.provide()).put(PomodoroViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, PomodoroViewModel_HiltModules.KeyModule.provide()).put(SearchViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SearchViewModel_HiltModules.KeyModule.provide()).put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide()).put(StatsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, StatsViewModel_HiltModules.KeyModule.provide()).put(TaskDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, TaskDetailViewModel_HiltModules.KeyModule.provide()).put(TemplatesViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, TemplatesViewModel_HiltModules.KeyModule.provide()).build());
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

    private MainActivity injectMainActivity2(MainActivity instance) {
      MainActivity_MembersInjector.injectDataStore(instance, singletonCImpl.provideDataStoreProvider.get());
      return instance;
    }

    private ShareReceiverActivity injectShareReceiverActivity2(ShareReceiverActivity instance2) {
      ShareReceiverActivity_MembersInjector.injectTaskRepository(instance2, singletonCImpl.taskRepositoryProvider.get());
      ShareReceiverActivity_MembersInjector.injectAttachmentRepository(instance2, singletonCImpl.attachmentRepositoryProvider.get());
      return instance2;
    }
  }

  private static final class ViewModelCImpl extends MainApplication_HiltComponents.ViewModelC {
    private final SavedStateHandle savedStateHandle;

    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<CalendarViewModel> calendarViewModelProvider;

    private Provider<HabitsViewModel> habitsViewModelProvider;

    private Provider<HomeViewModel> homeViewModelProvider;

    private Provider<ListViewModel> listViewModelProvider;

    private Provider<PomodoroViewModel> pomodoroViewModelProvider;

    private Provider<SearchViewModel> searchViewModelProvider;

    private Provider<SettingsViewModel> settingsViewModelProvider;

    private Provider<StatsViewModel> statsViewModelProvider;

    private Provider<TaskDetailViewModel> taskDetailViewModelProvider;

    private Provider<TemplatesViewModel> templatesViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.savedStateHandle = savedStateHandleParam;
      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.calendarViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.habitsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.homeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.listViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.pomodoroViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.searchViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.statsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.taskDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
      this.templatesViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 9);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(10).put(CalendarViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) calendarViewModelProvider)).put(HabitsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) habitsViewModelProvider)).put(HomeViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) homeViewModelProvider)).put(ListViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) listViewModelProvider)).put(PomodoroViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) pomodoroViewModelProvider)).put(SearchViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) searchViewModelProvider)).put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) settingsViewModelProvider)).put(StatsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) statsViewModelProvider)).put(TaskDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) taskDetailViewModelProvider)).put(TemplatesViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) templatesViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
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
          case 0: // com.dayplan.app.ui.screens.calendar.CalendarViewModel 
          return (T) new CalendarViewModel(singletonCImpl.taskRepositoryProvider.get());

          case 1: // com.dayplan.app.ui.screens.habits.HabitsViewModel 
          return (T) new HabitsViewModel(singletonCImpl.habitRepositoryProvider.get());

          case 2: // com.dayplan.app.ui.screens.home.HomeViewModel 
          return (T) new HomeViewModel(singletonCImpl.taskRepositoryProvider.get());

          case 3: // com.dayplan.app.ui.screens.home.ListViewModel 
          return (T) new ListViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.taskRepositoryProvider.get());

          case 4: // com.dayplan.app.ui.screens.pomodoro.PomodoroViewModel 
          return (T) new PomodoroViewModel(ApplicationContextModule_ProvideApplicationFactory.provideApplication(singletonCImpl.applicationContextModule), viewModelCImpl.savedStateHandle, singletonCImpl.taskRepositoryProvider.get(), singletonCImpl.provideDataStoreProvider.get());

          case 5: // com.dayplan.app.ui.screens.search.SearchViewModel 
          return (T) new SearchViewModel(singletonCImpl.taskRepositoryProvider.get());

          case 6: // com.dayplan.app.ui.screens.settings.SettingsViewModel 
          return (T) new SettingsViewModel(singletonCImpl.provideDataStoreProvider.get(), singletonCImpl.dataExporterProvider.get());

          case 7: // com.dayplan.app.ui.screens.stats.StatsViewModel 
          return (T) new StatsViewModel(singletonCImpl.taskRepositoryProvider.get(), singletonCImpl.pomodoroRepositoryProvider.get());

          case 8: // com.dayplan.app.ui.screens.task.TaskDetailViewModel 
          return (T) new TaskDetailViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.taskRepositoryProvider.get(), singletonCImpl.tagRepositoryProvider.get(), singletonCImpl.attachmentRepositoryProvider.get());

          case 9: // com.dayplan.app.ui.screens.templates.TemplatesViewModel 
          return (T) new TemplatesViewModel(singletonCImpl.taskRepositoryProvider.get(), singletonCImpl.templateRepositoryProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends MainApplication_HiltComponents.ActivityRetainedC {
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

  private static final class ServiceCImpl extends MainApplication_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectPomodoroService(PomodoroService pomodoroService) {
      injectPomodoroService2(pomodoroService);
    }

    private PomodoroService injectPomodoroService2(PomodoroService instance) {
      PomodoroService_MembersInjector.injectTaskRepository(instance, singletonCImpl.taskRepositoryProvider.get());
      PomodoroService_MembersInjector.injectPomodoroRepository(instance, singletonCImpl.pomodoroRepositoryProvider.get());
      return instance;
    }
  }

  private static final class SingletonCImpl extends MainApplication_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<ReminderScheduler> reminderSchedulerProvider;

    private Provider<AppDatabase> provideAppDatabaseProvider;

    private Provider<TaskDao> provideTaskDaoProvider;

    private Provider<TaskListDao> provideTaskListDaoProvider;

    private Provider<SubTaskDao> provideSubTaskDaoProvider;

    private Provider<TaskRepository> taskRepositoryProvider;

    private Provider<DataStore<Preferences>> provideDataStoreProvider;

    private Provider<AttachmentDao> provideAttachmentDaoProvider;

    private Provider<AttachmentRepository> attachmentRepositoryProvider;

    private Provider<HabitDao> provideHabitDaoProvider;

    private Provider<HabitRepository> habitRepositoryProvider;

    private Provider<DataExporter> dataExporterProvider;

    private Provider<PomodoroDao> providePomodoroDaoProvider;

    private Provider<PomodoroRepository> pomodoroRepositoryProvider;

    private Provider<TagDao> provideTagDaoProvider;

    private Provider<TagRepository> tagRepositoryProvider;

    private Provider<TaskTemplateDao> provideTaskTemplateDaoProvider;

    private Provider<TemplateRepository> templateRepositoryProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(Collections.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>emptyMap());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.reminderSchedulerProvider = DoubleCheck.provider(new SwitchingProvider<ReminderScheduler>(singletonCImpl, 0));
      this.provideAppDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<AppDatabase>(singletonCImpl, 3));
      this.provideTaskDaoProvider = DoubleCheck.provider(new SwitchingProvider<TaskDao>(singletonCImpl, 2));
      this.provideTaskListDaoProvider = DoubleCheck.provider(new SwitchingProvider<TaskListDao>(singletonCImpl, 4));
      this.provideSubTaskDaoProvider = DoubleCheck.provider(new SwitchingProvider<SubTaskDao>(singletonCImpl, 5));
      this.taskRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<TaskRepository>(singletonCImpl, 1));
      this.provideDataStoreProvider = DoubleCheck.provider(new SwitchingProvider<DataStore<Preferences>>(singletonCImpl, 6));
      this.provideAttachmentDaoProvider = DoubleCheck.provider(new SwitchingProvider<AttachmentDao>(singletonCImpl, 8));
      this.attachmentRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<AttachmentRepository>(singletonCImpl, 7));
      this.provideHabitDaoProvider = DoubleCheck.provider(new SwitchingProvider<HabitDao>(singletonCImpl, 10));
      this.habitRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<HabitRepository>(singletonCImpl, 9));
      this.dataExporterProvider = DoubleCheck.provider(new SwitchingProvider<DataExporter>(singletonCImpl, 11));
      this.providePomodoroDaoProvider = DoubleCheck.provider(new SwitchingProvider<PomodoroDao>(singletonCImpl, 13));
      this.pomodoroRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<PomodoroRepository>(singletonCImpl, 12));
      this.provideTagDaoProvider = DoubleCheck.provider(new SwitchingProvider<TagDao>(singletonCImpl, 15));
      this.tagRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<TagRepository>(singletonCImpl, 14));
      this.provideTaskTemplateDaoProvider = DoubleCheck.provider(new SwitchingProvider<TaskTemplateDao>(singletonCImpl, 17));
      this.templateRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<TemplateRepository>(singletonCImpl, 16));
    }

    @Override
    public void injectMainApplication(MainApplication mainApplication) {
      injectMainApplication2(mainApplication);
    }

    @Override
    public void injectBootReceiver(BootReceiver bootReceiver) {
      injectBootReceiver2(bootReceiver);
    }

    @Override
    public void injectTaskActionReceiver(TaskActionReceiver taskActionReceiver) {
      injectTaskActionReceiver2(taskActionReceiver);
    }

    @Override
    public TaskRepository taskRepository() {
      return taskRepositoryProvider.get();
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private MainApplication injectMainApplication2(MainApplication instance) {
      MainApplication_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      return instance;
    }

    private BootReceiver injectBootReceiver2(BootReceiver instance2) {
      BootReceiver_MembersInjector.injectReminderScheduler(instance2, reminderSchedulerProvider.get());
      BootReceiver_MembersInjector.injectTaskRepository(instance2, taskRepositoryProvider.get());
      return instance2;
    }

    private TaskActionReceiver injectTaskActionReceiver2(TaskActionReceiver instance3) {
      TaskActionReceiver_MembersInjector.injectTaskRepository(instance3, taskRepositoryProvider.get());
      TaskActionReceiver_MembersInjector.injectReminderScheduler(instance3, reminderSchedulerProvider.get());
      return instance3;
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
          case 0: // com.dayplan.app.service.ReminderScheduler 
          return (T) new ReminderScheduler();

          case 1: // com.dayplan.app.data.repository.TaskRepository 
          return (T) new TaskRepository(singletonCImpl.provideTaskDaoProvider.get(), singletonCImpl.provideTaskListDaoProvider.get(), singletonCImpl.provideSubTaskDaoProvider.get());

          case 2: // com.dayplan.app.data.dao.TaskDao 
          return (T) DatabaseModule_ProvideTaskDaoFactory.provideTaskDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 3: // com.dayplan.app.data.AppDatabase 
          return (T) DatabaseModule_ProvideAppDatabaseFactory.provideAppDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 4: // com.dayplan.app.data.dao.TaskListDao 
          return (T) DatabaseModule_ProvideTaskListDaoFactory.provideTaskListDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 5: // com.dayplan.app.data.dao.SubTaskDao 
          return (T) DatabaseModule_ProvideSubTaskDaoFactory.provideSubTaskDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 6: // androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences> 
          return (T) DatabaseModule_ProvideDataStoreFactory.provideDataStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 7: // com.dayplan.app.data.repository.AttachmentRepository 
          return (T) new AttachmentRepository(singletonCImpl.provideAttachmentDaoProvider.get());

          case 8: // com.dayplan.app.data.dao.AttachmentDao 
          return (T) DatabaseModule_ProvideAttachmentDaoFactory.provideAttachmentDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 9: // com.dayplan.app.data.repository.HabitRepository 
          return (T) new HabitRepository(singletonCImpl.provideHabitDaoProvider.get());

          case 10: // com.dayplan.app.data.dao.HabitDao 
          return (T) DatabaseModule_ProvideHabitDaoFactory.provideHabitDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 11: // com.dayplan.app.service.DataExporter 
          return (T) new DataExporter(singletonCImpl.taskRepositoryProvider.get());

          case 12: // com.dayplan.app.data.repository.PomodoroRepository 
          return (T) new PomodoroRepository(singletonCImpl.providePomodoroDaoProvider.get());

          case 13: // com.dayplan.app.data.dao.PomodoroDao 
          return (T) DatabaseModule_ProvidePomodoroDaoFactory.providePomodoroDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 14: // com.dayplan.app.data.repository.TagRepository 
          return (T) new TagRepository(singletonCImpl.provideTagDaoProvider.get());

          case 15: // com.dayplan.app.data.dao.TagDao 
          return (T) DatabaseModule_ProvideTagDaoFactory.provideTagDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 16: // com.dayplan.app.data.repository.TemplateRepository 
          return (T) new TemplateRepository(singletonCImpl.provideTaskTemplateDaoProvider.get());

          case 17: // com.dayplan.app.data.dao.TaskTemplateDao 
          return (T) DatabaseModule_ProvideTaskTemplateDaoFactory.provideTaskTemplateDao(singletonCImpl.provideAppDatabaseProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
