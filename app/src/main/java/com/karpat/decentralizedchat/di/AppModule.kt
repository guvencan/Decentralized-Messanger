package com.karpat.decentralizedchat.di

import android.content.Context
import androidx.room.Room
import com.karpat.decentralizedchat.data.MessageDatabase
import com.karpat.decentralizedchat.data.MessageRepository
import com.karpat.decentralizedchat.network.ConnectionService
import com.karpat.decentralizedchat.network.DiscoveryService
import com.karpat.decentralizedchat.crypto.CryptoManager
import com.karpat.decentralizedchat.crypto.CryptoManagerImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideCryptoManager(): CryptoManager = CryptoManagerImpl()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): MessageDatabase =
        Room.databaseBuilder(appContext, MessageDatabase::class.java, "messages-db").build()

    @Provides
    @Singleton
    fun provideMessageRepository(db: MessageDatabase): MessageRepository = MessageRepository(db.messageDao())


    // TODO: provide DiscoveryService and ConnectionService implementations
}
