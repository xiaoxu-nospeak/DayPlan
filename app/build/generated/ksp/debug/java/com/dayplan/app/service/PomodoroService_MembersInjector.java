package com.dayplan.app.service;

import com.dayplan.app.data.repository.PomodoroRepository;
import com.dayplan.app.data.repository.TaskRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class PomodoroService_MembersInjector implements MembersInjector<PomodoroService> {
  private final Provider<TaskRepository> taskRepositoryProvider;

  private final Provider<PomodoroRepository> pomodoroRepositoryProvider;

  public PomodoroService_MembersInjector(Provider<TaskRepository> taskRepositoryProvider,
      Provider<PomodoroRepository> pomodoroRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
    this.pomodoroRepositoryProvider = pomodoroRepositoryProvider;
  }

  public static MembersInjector<PomodoroService> create(
      Provider<TaskRepository> taskRepositoryProvider,
      Provider<PomodoroRepository> pomodoroRepositoryProvider) {
    return new PomodoroService_MembersInjector(taskRepositoryProvider, pomodoroRepositoryProvider);
  }

  @Override
  public void injectMembers(PomodoroService instance) {
    injectTaskRepository(instance, taskRepositoryProvider.get());
    injectPomodoroRepository(instance, pomodoroRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.dayplan.app.service.PomodoroService.taskRepository")
  public static void injectTaskRepository(PomodoroService instance, TaskRepository taskRepository) {
    instance.taskRepository = taskRepository;
  }

  @InjectedFieldSignature("com.dayplan.app.service.PomodoroService.pomodoroRepository")
  public static void injectPomodoroRepository(PomodoroService instance,
      PomodoroRepository pomodoroRepository) {
    instance.pomodoroRepository = pomodoroRepository;
  }
}
