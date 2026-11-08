package com.ella.music.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ella.music.data.SettingsManager
import kotlinx.coroutines.flow.first

object LibrarySortUiState {
    var librarySongSortIndex by mutableIntStateOf(0)
    var albumListSortIndex by mutableIntStateOf(0)
    var albumListFirstVisibleItemIndex by mutableIntStateOf(0)
    var albumListFirstVisibleItemScrollOffset by mutableIntStateOf(0)
    val albumListScrollPositions = mutableMapOf<String, Pair<Int, Int>>()
    var artistListSortIndex by mutableIntStateOf(0)
    var artistListFirstVisibleItemIndex by mutableIntStateOf(0)
    var artistListFirstVisibleItemScrollOffset by mutableIntStateOf(0)
    val artistListScrollPositions = mutableMapOf<String, Pair<Int, Int>>()
    var albumDetailSongSortIndex by mutableIntStateOf(0)
    var artistDetailSongSortIndex by mutableIntStateOf(0)
    var artistDetailAlbumSortIndex by mutableIntStateOf(0)
    var folderListSortIndex by mutableIntStateOf(0)
    var folderListFirstVisibleItemIndex by mutableIntStateOf(0)
    var folderListFirstVisibleItemScrollOffset by mutableIntStateOf(0)
    val folderListScrollPositions = mutableMapOf<String, Pair<Int, Int>>()
    var folderDetailSongSortIndex by mutableIntStateOf(0)
    var pendingFolderDetailSongSortIndex by mutableStateOf<Int?>(null)
    var folderPlaylistListSortIndex by mutableIntStateOf(2)
    var pendingFolderPlaylistListSortIndex by mutableStateOf<Int?>(null)
    var playlistListSortIndex by mutableIntStateOf(2)
    var playlistCustomOrderIds by mutableStateOf<List<String>>(emptyList())
    var pendingPlaylistListSortIndex by mutableStateOf<Int?>(null)

    var randomSortSeed by mutableIntStateOf(SettingsManager.DEFAULT_RANDOM_SORT_SEED)
        private set

    /**
     * 生成一个新的随机排序种子，写入进程级单例并返回。
     *
     * 注意：本函数会改变所有"随机"排序列表的显示顺序，只能由用户显式的
     * "重新随机"操作调用（排序菜单中的随机条目 / 重新随机按钮），不能在
     * "随机播放全部"等播放操作中调用——否则播放会连带重排正在显示的列表（#815）。
     */
    fun reshuffleRandomSort(): Int {
        val seed = kotlin.random.Random.nextInt()
        randomSortSeed = seed
        return seed
    }

    /**
     * 为"随机播放全部"生成一份独立的播放顺序，不触碰 [randomSortSeed]，
     * 因此不会影响任何列表当前的显示顺序（#815）。
     */
    fun songsInRandomPlayOrder(songs: List<com.ella.music.data.model.Song>): List<com.ella.music.data.model.Song> =
        songs.shuffled(kotlin.random.Random(kotlin.random.Random.nextInt()))

    fun randomizedSongs(
        songs: List<com.ella.music.data.model.Song>,
        seed: Int = randomSortSeed
    ): List<com.ella.music.data.model.Song> = songs.shuffled(kotlin.random.Random(seed))

    val metadataCategoryScrollPositions = mutableMapOf<String, Pair<Int, Int>>()
    val metadataCategoryDetailScrollPositions = mutableMapOf<String, Pair<Int, Int>>()
    private val metadataCategorySortIndices = mutableStateMapOf<String, Int>()
    private val metadataCategoryDetailSongSortIndices = mutableStateMapOf<String, Int>()
    private val metadataCategoryDetailAlbumSortIndices = mutableStateMapOf<String, Int>()

    /**
     * 从 DataStore 预热所有排序索引到进程级单例。
     *
     * 进程被系统杀掉重启后，单例会重置为默认值（如 folderListSortIndex=0、
     * playlistListSortIndex=2）。各页面的 `collectAsState(initial = LibrarySortUiState.xxx)`
     * 会先用这个默认值渲染，DataStore 异步 emit 存储值后再重排，表现为"排序乱跳"
     * （#126）或"不记忆上次排序"（#210）。#133 的"设置恢复默认"同理——OOM 触发进程
     * 重启后，所有设置单例回到默认值。
     *
     * 在 EllaApp.onCreate 异步调用本函数后，单例在首个 Composable 重组前就已是
     * 存储值，`collectAsState(initial = ...)` 的 initial 正确，不再闪默认值。
     */
    suspend fun warmUp(settingsManager: SettingsManager) {
        librarySongSortIndex = settingsManager.librarySongSortIndex.first()
        albumListSortIndex = settingsManager.albumListSortIndex.first()
        artistListSortIndex = settingsManager.artistListSortIndex.first()
        albumDetailSongSortIndex = settingsManager.albumDetailSongSortIndex.first()
        artistDetailSongSortIndex = settingsManager.artistDetailSongSortIndex.first()
        artistDetailAlbumSortIndex = settingsManager.artistDetailAlbumSortIndex.first()
        folderListSortIndex = settingsManager.folderListSortIndex.first()
        folderDetailSongSortIndex = settingsManager.folderDetailSongSortIndex.first()
        pendingFolderDetailSongSortIndex = null
        folderPlaylistListSortIndex = settingsManager.folderPlaylistListSortIndex.first()
        pendingFolderPlaylistListSortIndex = null
        playlistListSortIndex = settingsManager.playlistListSortIndex.first()
        playlistCustomOrderIds = settingsManager.playlistCustomOrder.first()
        pendingPlaylistListSortIndex = null
        // #815: 随机排序的种子持久化在 DataStore 中，进程重启后若直接沿用，列表会一直
        // 保留上次的随机顺序。这里先读出存储值让单例与持久层一致，再为本次进程生成新种子
        // 并写回：每次冷启动都得到一份新的随机顺序，而同一次进程内导航切页不会重排
        // （种子只在 warmUp 和用户显式"重新随机"时变化）。
        randomSortSeed = settingsManager.randomSortSeed.first()
        runCatching { reshuffleRandomSort().let { settingsManager.setRandomSortSeed(it) } }
        metadataCategoryTypes.forEach { type ->
            metadataCategorySortIndices[type] = settingsManager.metadataCategorySortIndex(type).first()
            metadataCategoryDetailSongSortIndices[type] = settingsManager.metadataCategoryDetailSongSortIndex(type).first()
            metadataCategoryDetailAlbumSortIndices[type] = settingsManager.metadataCategoryDetailAlbumSortIndex(type).first()
        }
    }

    fun metadataCategorySortIndex(type: String): Int = metadataCategorySortIndices[type] ?: 0

    fun updateMetadataCategorySortIndex(type: String, index: Int) {
        metadataCategorySortIndices[type] = index.coerceAtLeast(0)
    }

    fun metadataCategoryDetailSongSortIndex(type: String): Int = metadataCategoryDetailSongSortIndices[type] ?: 0

    fun updateMetadataCategoryDetailSongSortIndex(type: String, index: Int) {
        metadataCategoryDetailSongSortIndices[type] = index.coerceAtLeast(0)
    }

    fun metadataCategoryDetailAlbumSortIndex(type: String): Int = metadataCategoryDetailAlbumSortIndices[type] ?: 0

    fun updateMetadataCategoryDetailAlbumSortIndex(type: String, index: Int) {
        metadataCategoryDetailAlbumSortIndices[type] = index.coerceAtLeast(0)
    }

    private val metadataCategoryTypes = listOf("folder", "genre", "year", "composer", "arranger", "lyricist", "producer")
}
