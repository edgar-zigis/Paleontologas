package com.zigis.paleontologas.features.library.stories.geologicalperiod

import com.zigis.paleontologas.core.architecture.BaseViewModel
import androidx.lifecycle.viewModelScope
import com.zigis.paleontologas.features.library.repositories.PeriodRepository
import com.zigis.paleontologas.features.library.routing.LibraryRouter
import com.zigis.paleontologas.features.library.factories.GeologicalPeriodListItemFactory
import com.zigis.paleontologas.features.library.managers.VideoCacheManager
import com.zigis.paleontologas.features.library.stories.geologicalperiod.GeologicalPeriodScreenIntent.*
import com.zigis.paleontologas.features.quiz.managers.PaywallManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class GeologicalPeriodViewModel(
    private val libraryRouter: LibraryRouter,
    private val periodRepository: PeriodRepository,
    private val geologicalPeriodListItemFactory: GeologicalPeriodListItemFactory,
    private val paywallManager: PaywallManager,
    private val videoCacheManager: VideoCacheManager,
) : BaseViewModel<GeologicalPeriodScreenState, GeologicalPeriodScreenIntent>() {

    init {
        viewModelScope.launch {
            videoCacheManager.videoStates.collectLatest { videoStates ->
                val artworkId = state.value.artwork
                videoStates[artworkId]?.let { videoState ->
                    updateState {
                        it.copy(
                            videoUri = videoState.localUri,
                            isVideoDownloading = videoState.isDownloading,
                        )
                    }
                }
            }
        }
    }

    override fun getInitialData() = GeologicalPeriodScreenState()

    override suspend fun handleIntent(intent: GeologicalPeriodScreenIntent) {
        when (intent) {
            is Initialize -> initialize(periodId = intent.periodId)
            is OpenLifeForm -> libraryRouter.openLifeForm(intent.lifeFormId)
            RequestVideo -> requestVideo()
            VideoDownloadNoticeDisplayed -> updateState { it.copy(videoDownloadNotice = 0) }
            DismissVideo -> updateState { it.copy(displayVideo = false) }
            is DismissPaywall -> dismissPaywall(intent.attemptPurchase)
            InvokeBack -> libraryRouter.popCurrentScreen()
        }
    }

    private suspend fun requestVideo() {
        if (!paywallManager.isPremiumUser()) {
            updateState { it.copy(displayPaywallSheet = true) }
            return
        }

        if (state.value.videoUri != null) {
            updateState { it.copy(displayVideo = true) }
            return
        }

        updateState {
            it.copy(
                isVideoDownloading = true,
                videoDownloadNotice = it.videoDownloadNotice + 1,
            )
        }
        val artworkId = state.value.artwork
        runCatching { videoCacheManager.ensureVideo(artworkId) }
            .onSuccess { uri -> updateState { it.copy(videoUri = uri, isVideoDownloading = false) } }
            .onFailure { updateState { it.copy(isVideoDownloading = false) } }
    }

    private suspend fun dismissPaywall(attemptPurchase: Boolean) {
        updateState { it.copy(displayPaywallSheet = false) }
        if (attemptPurchase && paywallManager.launchPurchaseFlow()) {
            videoCacheManager.cacheAllVideos()
        }
    }

    private suspend fun initialize(periodId: Int) {
        val fetchedPeriod = periodRepository.findOne(periodId)
        updateState {
            it.copy(
                periodId = fetchedPeriod.id,
                title = fetchedPeriod.title,
                artwork = fetchedPeriod.artwork,
                artworkAuthor = fetchedPeriod.artworkAuthor,
                timeScale = fetchedPeriod.timeScale,
                environmentDescription = fetchedPeriod.environmentDescription,
                earlyPartCharacteristics = fetchedPeriod.earlyPartCharacteristics,
                midPartCharacteristics = fetchedPeriod.midPartCharacteristics,
                latePartCharacteristics = fetchedPeriod.latePartCharacteristics,
                description = fetchedPeriod.description,
                map = fetchedPeriod.map,
                mapAuthor = fetchedPeriod.mapAuthor,
                additionalTitle = fetchedPeriod.additionalTitle,
                additionalDescription = fetchedPeriod.additionalDescription,
                lifeFormDescription = fetchedPeriod.lifeFormDescription
            )
        }
        videoCacheManager.cachedVideoUri(fetchedPeriod.artwork)?.let { uri ->
            updateState { it.copy(videoUri = uri) }
        }
        delay(350)
        updateState {
            it.copy(
                lifeFormItems = geologicalPeriodListItemFactory.getItems(periodId = periodId)
            )
        }
    }
}