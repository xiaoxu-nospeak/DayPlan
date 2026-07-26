package com.dayplan.app.data.repository;

import com.dayplan.app.data.dao.PomodoroDao;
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
public final class PomodoroRepository_Factory implements Factory<PomodoroRepository> {
  private final Provider<PomodoroDao> pomodoroDaoProvider;

  public PomodoroRepository_Factory(Provider<PomodoroDao> pomodoroDaoProvider) {
    this.pomodoroDaoProvider = pomodoroDaoProvider;
  }

  @Override
  public PomodoroRepository get() {
    return newInstance(pomodoroDaoProvider.get());
  }

  public static PomodoroRepository_Factory create(Provider<PomodoroDao> pomodoroDaoProvider) {
    return new PomodoroRepository_Factory(pomodoroDaoProvider);
  }

  public static PomodoroRepository newInstance(PomodoroDao pomodoroDao) {
    return new PomodoroRepository(pomodoroDao);
  }
}
