package com.dayplan.app.ui.screens.settings;

import androidx.datastore.core.DataStore;
import androidx.datastore.preferences.core.Preferences;
import com.dayplan.app.service.DataExporter;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<DataStore<Preferences>> dataStoreProvider;

  private final Provider<DataExporter> dataExporterProvider;

  public SettingsViewModel_Factory(Provider<DataStore<Preferences>> dataStoreProvider,
      Provider<DataExporter> dataExporterProvider) {
    this.dataStoreProvider = dataStoreProvider;
    this.dataExporterProvider = dataExporterProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(dataStoreProvider.get(), dataExporterProvider.get());
  }

  public static SettingsViewModel_Factory create(Provider<DataStore<Preferences>> dataStoreProvider,
      Provider<DataExporter> dataExporterProvider) {
    return new SettingsViewModel_Factory(dataStoreProvider, dataExporterProvider);
  }

  public static SettingsViewModel newInstance(DataStore<Preferences> dataStore,
      DataExporter dataExporter) {
    return new SettingsViewModel(dataStore, dataExporter);
  }
}
