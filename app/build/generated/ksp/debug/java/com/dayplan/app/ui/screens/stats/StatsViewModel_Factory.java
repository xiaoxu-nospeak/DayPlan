package com.dayplan.app.ui.screens.stats;

import com.dayplan.app.data.repository.PomodoroRepository;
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
public final class StatsViewModel_Factory implements Factory<StatsViewModel> {
  private final Provider<TaskRepository> taskRepositoryProvider;

  private final Provider<PomodoroRepository> pomodoroRepositoryProvider;

  public StatsViewModel_Factory(Provider<TaskRepository> taskRepositoryProvider,
      Provider<PomodoroRepository> pomodoroRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
    this.pomodoroRepositoryProvider = pomodoroRepositoryProvider;
  }

  @Override
  public StatsViewModel get() {
    return newInstance(taskRepositoryProvider.get(), pomodoroRepositoryProvider.get());
  }

  public static StatsViewModel_Factory create(Provider<TaskRepository> taskRepositoryProvider,
      Provider<PomodoroRepository> pomodoroRepositoryProvider) {
    return new StatsViewModel_Factory(taskRepositoryProvider, pomodoroRepositoryProvider);
  }

  public static StatsViewModel newInstance(TaskRepository taskRepository,
      PomodoroRepository pomodoroRepository) {
    return new StatsViewModel(taskRepository, pomodoroRepository);
  }
}
