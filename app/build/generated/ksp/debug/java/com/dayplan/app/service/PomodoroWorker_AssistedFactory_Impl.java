package com.dayplan.app.service;

import android.content.Context;
import androidx.work.WorkerParameters;
import dagger.internal.DaggerGenerated;
import dagger.internal.InstanceFactory;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class PomodoroWorker_AssistedFactory_Impl implements PomodoroWorker_AssistedFactory {
  private final PomodoroWorker_Factory delegateFactory;

  PomodoroWorker_AssistedFactory_Impl(PomodoroWorker_Factory delegateFactory) {
    this.delegateFactory = delegateFactory;
  }

  @Override
  public PomodoroWorker create(Context p0, WorkerParameters p1) {
    return delegateFactory.get(p0, p1);
  }

  public static Provider<PomodoroWorker_AssistedFactory> create(
      PomodoroWorker_Factory delegateFactory) {
    return InstanceFactory.create(new PomodoroWorker_AssistedFactory_Impl(delegateFactory));
  }

  public static dagger.internal.Provider<PomodoroWorker_AssistedFactory> createFactoryProvider(
      PomodoroWorker_Factory delegateFactory) {
    return InstanceFactory.create(new PomodoroWorker_AssistedFactory_Impl(delegateFactory));
  }
}
