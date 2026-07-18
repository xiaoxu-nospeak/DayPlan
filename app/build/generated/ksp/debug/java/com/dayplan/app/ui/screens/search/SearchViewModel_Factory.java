package com.dayplan.app.ui.screens.search;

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
public final class SearchViewModel_Factory implements Factory<SearchViewModel> {
  private final Provider<TaskRepository> taskRepositoryProvider;

  public SearchViewModel_Factory(Provider<TaskRepository> taskRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
  }

  @Override
  public SearchViewModel get() {
    return newInstance(taskRepositoryProvider.get());
  }

  public static SearchViewModel_Factory create(Provider<TaskRepository> taskRepositoryProvider) {
    return new SearchViewModel_Factory(taskRepositoryProvider);
  }

  public static SearchViewModel newInstance(TaskRepository taskRepository) {
    return new SearchViewModel(taskRepository);
  }
}
