package com.dayplan.app.service;

import android.content.Context;
import androidx.work.WorkerParameters;
import com.dayplan.app.data.repository.TaskRepository;
import dagger.internal.DaggerGenerated;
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
public final class PomodoroWorker_Factory {
  private final Provider<TaskRepository> repositoryProvider;

  public PomodoroWorker_Factory(Provider<TaskRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  public PomodoroWorker get(Context appContext, WorkerParameters workerParams) {
    return newInstance(appContext, workerParams, repositoryProvider.get());
  }

  public static PomodoroWorker_Factory create(Provider<TaskRepository> repositoryProvider) {
    return new PomodoroWorker_Factory(repositoryProvider);
  }

  public static PomodoroWorker newInstance(Context appContext, WorkerParameters workerParams,
      TaskRepository repository) {
    return new PomodoroWorker(appContext, workerParams, repository);
  }
}
