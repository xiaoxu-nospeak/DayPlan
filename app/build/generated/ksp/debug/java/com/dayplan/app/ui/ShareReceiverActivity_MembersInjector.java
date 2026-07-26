package com.dayplan.app.ui;

import com.dayplan.app.data.repository.AttachmentRepository;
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
public final class ShareReceiverActivity_MembersInjector implements MembersInjector<ShareReceiverActivity> {
  private final Provider<TaskRepository> taskRepositoryProvider;

  private final Provider<AttachmentRepository> attachmentRepositoryProvider;

  public ShareReceiverActivity_MembersInjector(Provider<TaskRepository> taskRepositoryProvider,
      Provider<AttachmentRepository> attachmentRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
    this.attachmentRepositoryProvider = attachmentRepositoryProvider;
  }

  public static MembersInjector<ShareReceiverActivity> create(
      Provider<TaskRepository> taskRepositoryProvider,
      Provider<AttachmentRepository> attachmentRepositoryProvider) {
    return new ShareReceiverActivity_MembersInjector(taskRepositoryProvider, attachmentRepositoryProvider);
  }

  @Override
  public void injectMembers(ShareReceiverActivity instance) {
    injectTaskRepository(instance, taskRepositoryProvider.get());
    injectAttachmentRepository(instance, attachmentRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.dayplan.app.ui.ShareReceiverActivity.taskRepository")
  public static void injectTaskRepository(ShareReceiverActivity instance,
      TaskRepository taskRepository) {
    instance.taskRepository = taskRepository;
  }

  @InjectedFieldSignature("com.dayplan.app.ui.ShareReceiverActivity.attachmentRepository")
  public static void injectAttachmentRepository(ShareReceiverActivity instance,
      AttachmentRepository attachmentRepository) {
    instance.attachmentRepository = attachmentRepository;
  }
}
