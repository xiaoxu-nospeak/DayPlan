package com.dayplan.app.ui.screens.home;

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
public final class ListViewModel_Factory implements Factory<ListViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<TaskRepository> taskRepositoryProvider;

  public ListViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TaskRepository> taskRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.taskRepositoryProvider = taskRepositoryProvider;
  }

  @Override
  public ListViewModel get() {
    return newInstance(savedStateHandleProvider.get(), taskRepositoryProvider.get());
  }

  public static ListViewModel_Factory create(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<TaskRepository> taskRepositoryProvider) {
    return new ListViewModel_Factory(savedStateHandleProvider, taskRepositoryProvider);
  }

  public static ListViewModel newInstance(SavedStateHandle savedStateHandle,
      TaskRepository taskRepository) {
    return new ListViewModel(savedStateHandle, taskRepository);
  }
}
