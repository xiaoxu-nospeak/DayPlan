package com.dayplan.app.data.di;

import com.dayplan.app.data.AppDatabase;
import com.dayplan.app.data.dao.SubTaskDao;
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
public final class DatabaseModule_ProvideSubTaskDaoFactory implements Factory<SubTaskDao> {
  private final Provider<AppDatabase> databaseProvider;

  public DatabaseModule_ProvideSubTaskDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public SubTaskDao get() {
    return provideSubTaskDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideSubTaskDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new DatabaseModule_ProvideSubTaskDaoFactory(databaseProvider);
  }

  public static SubTaskDao provideSubTaskDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideSubTaskDao(database));
  }
}
