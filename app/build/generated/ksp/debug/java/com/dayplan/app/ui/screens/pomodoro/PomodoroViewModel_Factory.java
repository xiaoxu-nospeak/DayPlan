package com.dayplan.app.ui.screens.pomodoro;

import android.app.Application;
import androidx.datastore.core.DataStore;
import androidx.datastore.preferences.core.Preferences;
import androidx.lifecycle.SavedStateHandle;
import com.dayplan.app.data.repository.TaskRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class PomodoroViewModel_Factory implements Factory<PomodoroViewModel> {
  private final Provider<Application> applicationProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<TaskRepository> taskRepositoryProvider;

  private final Provider<DataStore<Preferences>> dataStoreProvider;

  public PomodoroViewModel_Factory(Provider<Application> applicationProvider,
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TaskRepository> taskRepositoryProvider,
      Provider<DataStore<Preferences>> dataStoreProvider) {
    this.applicationProvider = applicationProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.taskRepositoryProvider = taskRepositoryProvider;
    this.dataStoreProvider = dataStoreProvider;
  }

  @Override
  public PomodoroViewModel get() {
    return newInstance(applicationProvider.get(), savedStateHandleProvider.get(), taskRepositoryProvider.get(), dataStoreProvider.get());
  }

  public static PomodoroViewModel_Factory create(Provider<Application> applicationProvider,
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TaskRepository> taskRepositoryProvider,
      Provider<DataStore<Preferences>> dataStoreProvider) {
    return new PomodoroViewModel_Factory(applicationProvider, savedStateHandleProvider, taskRepositoryProvider, dataStoreProvider);
  }

  public static PomodoroViewModel newInstance(Application application,
      SavedStateHandle savedStateHandle, TaskRepository taskRepository,
      DataStore<Preferences> dataStore) {
    return new PomodoroViewModel(application, savedStateHandle, taskRepository, dataStore);
  }
}
