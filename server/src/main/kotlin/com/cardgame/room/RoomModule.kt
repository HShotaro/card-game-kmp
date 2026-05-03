package com.cardgame.room

import com.cardgame.domain.room.ServerRoomRepository
import org.koin.dsl.module

/** ルーム管理モジュールの Koin 定義。 */
val roomModule = module {
    single<ServerRoomRepository> { RoomRepositoryImpl() }
    single { RoomService(get()) }
}
