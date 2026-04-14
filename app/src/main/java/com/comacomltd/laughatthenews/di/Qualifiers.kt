package com.comacomltd.laughatthenews.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RemoteNewsRepo

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class LocalSocialRepo