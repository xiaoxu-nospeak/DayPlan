package com.dayplan.app.ui.screens.templates;

import com.dayplan.app.data.repository.TaskRepository;
import com.dayplan.app.data.repository.TemplateRepository;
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
public final class TemplatesViewModel_Factory implements Factory<TemplatesViewModel> {
  private final Provider<TaskRepository> taskRepositoryProvider;

  private final Provider<TemplateRepository> templateRepositoryProvider;

  public TemplatesViewModel_Factory(Provider<TaskRepository> taskRepositoryProvider,
      Provider<TemplateRepository> templateRepositoryProvider) {
    this.taskRepositoryProvider = taskRepositoryProvider;
    this.templateRepositoryProvider = templateRepositoryProvider;
  }

  @Override
  public TemplatesViewModel get() {
    return newInstance(taskRepositoryProvider.get(), templateRepositoryProvider.get());
  }

  public static TemplatesViewModel_Factory create(Provider<TaskRepository> taskRepositoryProvider,
      Provider<TemplateRepository> templateRepositoryProvider) {
    return new TemplatesViewModel_Factory(taskRepositoryProvider, templateRepositoryProvider);
  }

  public static TemplatesViewModel newInstance(TaskRepository taskRepository,
      TemplateRepository templateRepository) {
    return new TemplatesViewModel(taskRepository, templateRepository);
  }
}
