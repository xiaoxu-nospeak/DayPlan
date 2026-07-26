package com.dayplan.app.data.repository;

import com.dayplan.app.data.dao.TaskTemplateDao;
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
public final class TemplateRepository_Factory implements Factory<TemplateRepository> {
  private final Provider<TaskTemplateDao> taskTemplateDaoProvider;

  public TemplateRepository_Factory(Provider<TaskTemplateDao> taskTemplateDaoProvider) {
    this.taskTemplateDaoProvider = taskTemplateDaoProvider;
  }

  @Override
  public TemplateRepository get() {
    return newInstance(taskTemplateDaoProvider.get());
  }

  public static TemplateRepository_Factory create(
      Provider<TaskTemplateDao> taskTemplateDaoProvider) {
    return new TemplateRepository_Factory(taskTemplateDaoProvider);
  }

  public static TemplateRepository newInstance(TaskTemplateDao taskTemplateDao) {
    return new TemplateRepository(taskTemplateDao);
  }
}
