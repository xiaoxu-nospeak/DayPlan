package com.dayplan.app.data.repository;

import com.dayplan.app.data.dao.PomodoroDao;
import com.dayplan.app.data.dao.SubTaskDao;
import com.dayplan.app.data.dao.TaskDao;
import com.dayplan.app.data.dao.TaskListDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class TaskRepository_Factory implements Factory<TaskRepository> {
  private final Provider<TaskDao> taskDaoProvider;

  private final Provider<TaskListDao> taskListDaoProvider;

  private final Provider<SubTaskDao> subTaskDaoProvider;

  private final Provider<PomodoroDao> pomodoroDaoProvider;

  public TaskRepository_Factory(Provider<TaskDao> taskDaoProvider,
      Provider<TaskListDao> taskListDaoProvider, Provider<SubTaskDao> subTaskDaoProvider,
      Provider<PomodoroDao> pomodoroDaoProvider) {
    this.taskDaoProvider = taskDaoProvider;
    this.taskListDaoProvider = taskListDaoProvider;
    this.subTaskDaoProvider = subTaskDaoProvider;
    this.pomodoroDaoProvider = pomodoroDaoProvider;
  }

  @Override
  public TaskRepository get() {
    return newInstance(taskDaoProvider.get(), taskListDaoProvider.get(), subTaskDaoProvider.get(), pomodoroDaoProvider.get());
  }

  public static TaskRepository_Factory create(Provider<TaskDao> taskDaoProvider,
      Provider<TaskListDao> taskListDaoProvider, Provider<SubTaskDao> subTaskDaoProvider,
      Provider<PomodoroDao> pomodoroDaoProvider) {
    return new TaskRepository_Factory(taskDaoProvider, taskListDaoProvider, subTaskDaoProvider, pomodoroDaoProvider);
  }

  public static TaskRepository newInstance(TaskDao taskDao, TaskListDao taskListDao,
      SubTaskDao subTaskDao, PomodoroDao pomodoroDao) {
    return new TaskRepository(taskDao, taskListDao, subTaskDao, pomodoroDao);
  }
}
