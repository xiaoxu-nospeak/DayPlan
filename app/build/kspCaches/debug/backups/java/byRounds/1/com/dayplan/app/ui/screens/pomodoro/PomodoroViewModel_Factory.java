package com.dayplan.app.ui.screens.pomodoro;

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
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<TaskRepository> taskRepositoryProvider;

  public PomodoroViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TaskRepository> taskRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.taskRepositoryProvider = taskRepositoryProvider;
  }

  @Override
  public PomodoroViewModel get() {
    return newInstance(savedStateHandleProvider.get(), taskRepositoryProvider.get());
  }

  public static PomodoroViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TaskRepository> taskRepositoryProvider) {
    return new PomodoroViewModel_Factory(savedStateHandleProvider, taskRepositoryProvider);
  }

  public static PomodoroViewModel newInstance(SavedStateHandle savedStateHandle,
      TaskRepository taskRepository) {
    return new PomodoroViewModel(savedStateHandle, taskRepository);
  }
}
