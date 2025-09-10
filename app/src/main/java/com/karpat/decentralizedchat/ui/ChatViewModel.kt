package com.karpat.decentralizedchat.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.karpat.decentralizedchat.data.MessageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repo: MessageRepository
) : ViewModel() {

    val messages: StateFlow<List<Any>> = repo.observeMessages()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun sendMessage(text: String, recipientId: String?) {
        viewModelScope.launch {
            // TODO: encrypt via CryptoManager -> send via ConnectionService -> save via repo
        }
    }
}
