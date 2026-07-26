package com.dayplan.app.data.di;

import com.dayplan.app.data.AppDatabase;
import com.dayplan.app.data.dao.TaskTemplateDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideTaskTemplateDaoFactory implements Factory<TaskTemplateDao> {
  private final Provider<AppDatabase> databaseProvider;

  public DatabaseModule_ProvideTaskTemplateDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public TaskTemplateDao get() {
    return provideTaskTemplateDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideTaskTemplateDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new DatabaseModule_ProvideTaskTemplateDaoFactory(databaseProvider);
  }

  public static TaskTemplateDao provideTaskTemplateDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideTaskTemplateDao(database));
  }
}
