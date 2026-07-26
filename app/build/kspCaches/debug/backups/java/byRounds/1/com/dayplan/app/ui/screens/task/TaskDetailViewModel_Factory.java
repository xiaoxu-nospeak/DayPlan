package com.dayplan.app.ui.screens.task;

import androidx.lifecycle.SavedStateHandle;
import com.dayplan.app.data.repository.AttachmentRepository;
import com.dayplan.app.data.repository.TagRepository;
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
public final class TaskDetailViewModel_Factory implements Factory<TaskDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<TaskRepository> taskRepositoryProvider;

  private final Provider<TagRepository> tagRepositoryProvider;

  private final Provider<AttachmentRepository> attachmentRepositoryProvider;

  public TaskDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TaskRepository> taskRepositoryProvider,
      Provider<TagRepository> tagRepositoryProvider,
      Provider<AttachmentRepository> attachmentRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.taskRepositoryProvider = taskRepositoryProvider;
    this.tagRepositoryProvider = tagRepositoryProvider;
    this.attachmentRepositoryProvider = attachmentRepositoryProvider;
  }

  @Override
  public TaskDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), taskRepositoryProvider.get(), tagRepositoryProvider.get(), attachmentRepositoryProvider.get());
  }

  public static TaskDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TaskRepository> taskRepositoryProvider,
      Provider<TagRepository> tagRepositoryProvider,
      Provider<AttachmentRepository> attachmentRepositoryProvider) {
    return new TaskDetailViewModel_Factory(savedStateHandleProvider, taskRepositoryProvider, tagRepositoryProvider, attachmentRepositoryProvider);
  }

  public static TaskDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      TaskRepository taskRepository, TagRepository tagRepository,
      AttachmentRepository attachmentRepository) {
    return new TaskDetailViewModel(savedStateHandle, taskRepository, tagRepository, attachmentRepository);
  }
}
