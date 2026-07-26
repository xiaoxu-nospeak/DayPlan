package com.dayplan.app.receiver;

import com.dayplan.app.data.repository.TaskRepository;
import com.dayplan.app.service.ReminderScheduler;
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
public final class BootReceiver_MembersInjector implements MembersInjector<BootReceiver> {
  private final Provider<ReminderScheduler> reminderSchedulerProvider;

  private final Provider<TaskRepository> taskRepositoryProvider;

  public BootReceiver_MembersInjector(Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<TaskRepository> taskRepositoryProvider) {
    this.reminderSchedulerProvider = reminderSchedulerProvider;
    this.taskRepositoryProvider = taskRepositoryProvider;
  }

  public static MembersInjector<BootReceiver> create(
      Provider<ReminderScheduler> reminderSchedulerProvider,
      Provider<TaskRepository> taskRepositoryProvider) {
    return new BootReceiver_MembersInjector(reminderSchedulerProvider, taskRepositoryProvider);
  }

  @Override
  public void injectMembers(BootReceiver instance) {
    injectReminderScheduler(instance, reminderSchedulerProvider.get());
    injectTaskRepository(instance, taskRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.dayplan.app.receiver.BootReceiver.reminderScheduler")
  public static void injectReminderScheduler(BootReceiver instance,
      ReminderScheduler reminderScheduler) {
    instance.reminderScheduler = reminderScheduler;
  }

  @InjectedFieldSignature("com.dayplan.app.receiver.BootReceiver.taskRepository")
  public static void injectTaskRepository(BootReceiver instance, TaskRepository taskRepository) {
    instance.taskRepository = taskRepository;
  }
}
