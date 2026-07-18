package com.dayplan.app.service;

import com.dayplan.app.data.repository.TaskRepository;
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
public final class DataExporter_Factory implements Factory<DataExporter> {
  private final Provider<TaskRepository> repositoryProvider;

  public DataExporter_Factory(Provider<TaskRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public DataExporter get() {
    return newInstance(repositoryProvider.get());
  }

  public static DataExporter_Factory create(Provider<TaskRepository> repositoryProvider) {
    return new DataExporter_Factory(repositoryProvider);
  }

  public static DataExporter newInstance(TaskRepository repository) {
    return new DataExporter(repository);
  }
}
