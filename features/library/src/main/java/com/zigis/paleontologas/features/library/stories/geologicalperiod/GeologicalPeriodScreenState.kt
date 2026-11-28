package com.zigis.paleontologas.features.library.stories.geologicalperiod

import android.net.Uri
import com.zigis.paleontologas.core.architecture.interfaces.IState
import com.zigis.paleontologas.features.library.data.PeriodCharacteristics
import com.zigis.paleontologas.features.library.stories.geologicalperiod.list.GeologicalPeriodListItem

private val EmptyPeriodCharacteristics = PeriodCharacteristics(0.0, 0.0, emptyList(), emptyList(), emptyList())

data class GeologicalPeriodScreenState(
    val periodId: Int = 0,
    val title: String = "",
    val artwork: String = "",
    val artworkAuthor: String = "",
    val timeScale: String = "",
    val environmentDescription: String = "",
    val earlyPartCharacteristics: PeriodCharacteristics = EmptyPeriodCharacteristics,
    val midPartCharacteristics: PeriodCharacteristics = EmptyPeriodCharacteristics,
    val latePartCharacteristics: PeriodCharacteristics = EmptyPeriodCharacteristics,
    val description: String = "",
    val map: String = "",
    val mapAuthor: String = "",
    val additionalTitle: String = "",
    val additionalDescription: String = "",
    val lifeFormDescription: String = "",
    val lifeFormItems: List<GeologicalPeriodListItem> = emptyList(),
    val videoUri: Uri? = null,
    val isVideoDownloading: Boolean = false,
    val videoDownloadNotice: Int = 0,
    val displayPaywallSheet: Boolean = false,
    val displayVideo: Boolean = false,
) : IState