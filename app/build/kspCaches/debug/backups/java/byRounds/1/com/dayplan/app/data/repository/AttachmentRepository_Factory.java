package com.dayplan.app.data.repository;

import com.dayplan.app.data.dao.AttachmentDao;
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
public final class AttachmentRepository_Factory implements Factory<AttachmentRepository> {
  private final Provider<AttachmentDao> attachmentDaoProvider;

  public AttachmentRepository_Factory(Provider<AttachmentDao> attachmentDaoProvider) {
    this.attachmentDaoProvider = attachmentDaoProvider;
  }

  @Override
  public AttachmentRepository get() {
    return newInstance(attachmentDaoProvider.get());
  }

  public static AttachmentRepository_Factory create(Provider<AttachmentDao> attachmentDaoProvider) {
    return new AttachmentRepository_Factory(attachmentDaoProvider);
  }

  public static AttachmentRepository newInstance(AttachmentDao attachmentDao) {
    return new AttachmentRepository(attachmentDao);
  }
}
