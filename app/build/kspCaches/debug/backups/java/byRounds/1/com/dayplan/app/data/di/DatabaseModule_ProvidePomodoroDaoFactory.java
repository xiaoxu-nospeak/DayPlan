package com.dayplan.app.data.di;

import com.dayplan.app.data.AppDatabase;
import com.dayplan.app.data.dao.PomodoroDao;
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
public final class DatabaseModule_ProvidePomodoroDaoFactory implements Factory<PomodoroDao> {
  private final Provider<AppDatabase> databaseProvider;

  public DatabaseModule_ProvidePomodoroDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public PomodoroDao get() {
    return providePomodoroDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvidePomodoroDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new DatabaseModule_ProvidePomodoroDaoFactory(databaseProvider);
  }

  public static PomodoroDao providePomodoroDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.providePomodoroDao(database));
  }
}
