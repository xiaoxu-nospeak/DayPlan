package com.dayplan.app.service;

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
public final class TaskActionReceiver_MembersInjector implements MembersInjector<TaskActionReceiver> {
  private final Provider<TaskRepository> taskRepositoryProvider;

  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  public TaskActionReceiver_MembersInjector(Provider<TaskRepository> taskRepositoryProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
    this.reminderSchedulerProvider = reminderSchedulerProvider;
  }

  public static MembersInjector<TaskActionReceiver> create(
      Provider<TaskRepository> taskRepositoryProvider,
      Provider<ReminderScheduler> reminderSchedulerProvider) {
    return new TaskActionReceiver_MembersInjector(taskRepositoryProvider, reminderSchedulerProvider);
  }

  @Override
  public void injectMembers(TaskActionReceiver instance) {
    injectTaskRepository(instance, taskRepositoryProvider.get());
    injectReminderScheduler(instance, reminderSchedulerProvider.get());
  }

  @InjectedFieldSignature("com.dayplan.app.service.TaskActionReceiver.taskRepository")
  public static void injectTaskRepository(TaskActionReceiver instance,
      TaskRepository taskRepository) {
    instance.taskRepository = taskRepository;
  }

  @InjectedFieldSignature("com.dayplan.app.service.TaskActionReceiver.reminderScheduler")
  public static void injectReminderScheduler(TaskActionReceiver instance,
      ReminderScheduler reminderScheduler) {
    instance.reminderScheduler = reminderScheduler;
  }
}
