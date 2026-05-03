package com.cardgame.uimodel.room

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardgame.domain.auth.TokenStorage
import com.cardgame.domain.room.ClientRoomRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ルーム一覧画面の ViewModel。
 *
 * @param roomRepository ルームリポジトリ
 * @param tokenStorage JWT・ユーザー名の永続化ストレージ
 */
class RoomListViewModel(
    private val roomRepository: ClientRoomRepository,
    private val tokenStorage: TokenStorage,
) : ViewModel(), RoomListViewModelInterface {

    private val _uiState = MutableStateFlow(RoomListUiState())
    override val uiState: StateFlow<RoomListUiState> = _uiState.asStateFlow()

    init {
        _uiState.update { it.copy(currentUsername = tokenStorage.getUsername() ?: "") }
        load()
    }

    override fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val rooms = roomRepository.getRooms()
                _uiState.update { it.copy(rooms = rooms, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "ルームの取得に失敗しました") }
            }
        }
    }

    override fun onRoomNameChange(value: String) {
        _uiState.update { it.copy(newRoomName = value) }
    }

    override fun createRoom() {
        val name = _uiState.value.newRoomName.trim()
        if (name.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                roomRepository.createRoom(name)
                _uiState.update { it.copy(newRoomName = "") }
                val rooms = roomRepository.getRooms()
                _uiState.update { it.copy(rooms = rooms, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "ルームの作成に失敗しました") }
            }
        }
    }

    override fun deleteRoom(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                roomRepository.deleteRoom(id)
                val rooms = roomRepository.getRooms()
                _uiState.update { it.copy(rooms = rooms, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "ルームの削除に失敗しました") }
            }
        }
    }

    override fun joinRoom(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                roomRepository.joinRoom(id)
                _uiState.update { it.copy(isLoading = false, joinedRoomId = id) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "ルームへの参加に失敗しました") }
            }
        }
    }

    override fun onJoinedRoomHandled() {
        _uiState.update { it.copy(joinedRoomId = null) }
    }

    override fun logout() {
        tokenStorage.clear()
        _uiState.update { it.copy(isLoggedOut = true) }
    }
}
