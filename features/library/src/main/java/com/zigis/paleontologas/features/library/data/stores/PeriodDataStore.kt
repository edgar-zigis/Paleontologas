package com.zigis.paleontologas.features.library.data.stores

import com.zigis.paleontologas.features.library.data.PeriodCharacteristics

interface PeriodDataStoreProtocol {
    suspend fun getPeriods(): List<PeriodDataStore.DTO>
}

class PeriodDataStore : PeriodDataStoreProtocol {

    data class DTO(
        val id: Int,
        val thumbnailId: String,
        val artworkId: String,
        val artworkAuthor: String?,
        val mapId: String?,
        val mapAuthor: String?,
        val titleSlug: String,
        val shortDescriptionSlug: String,
        val descriptionSlug: String,
        val timeScale: String,
        val environmentSlug: String,
        val additionalTitleSlug: String,
        val additionalDescriptionSlug: String,
        val lifeFormDescriptionSlug: String,
        val earlyPartCharacteristics: PeriodCharacteristics,
        val midPartCharacteristics: PeriodCharacteristics,
        val latePartCharacteristics: PeriodCharacteristics
    )

    override suspend fun getPeriods(): List<DTO> = listOf(
        DTO(
            id = 1,
            thumbnailId = "period_hadean",
            artworkId = "item_hadean",
            artworkAuthor = "Tom Beterlink",
            mapId = null,
            mapAuthor = null,
            titleSlug = "hadean",
            shortDescriptionSlug = "hadean_short_description",
            descriptionSlug = "hadean_description",
            timeScale = "4560-4003",
            environmentSlug = "hadean_physics",
            additionalTitleSlug = "hadean_additional_title",
            additionalDescriptionSlug = "hadean_additional",
            lifeFormDescriptionSlug = "hadean_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 4567.0, endInMillionYears = 4450.0,
                tropicalSeaSurfaceTemperature = emptyList(),
                globalMeanTemperature = listOf(2000.0, 1100.0, 600.0, 450.0, 374.0),
                atmosphericOxygen = listOf(0.0, 0.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 4450.0, endInMillionYears = 4200.0,
                tropicalSeaSurfaceTemperature = listOf(230.0, 200.0, 100.0, 70.0),
                globalMeanTemperature = listOf(230.0, 85.0, 70.0, 50.0),
                atmosphericOxygen = listOf(0.0, 0.0005)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 4200.0, endInMillionYears = 4003.0,
                tropicalSeaSurfaceTemperature = listOf(70.0, 40.0),
                globalMeanTemperature = listOf(50.0, 30.0, 20.0),
                atmosphericOxygen = listOf(0.0005, 0.001)
            )
        ),
        DTO(
            id = 2,
            thumbnailId = "period_archean",
            artworkId = "item_archean",
            artworkAuthor = "Walter Myers",
            mapId = null,
            mapAuthor = null,
            titleSlug = "archean",
            shortDescriptionSlug = "archean_short_description",
            descriptionSlug = "archean_description",
            timeScale = "4003-2500",
            environmentSlug = "archean_physics",
            additionalTitleSlug = "archean_additional_title",
            additionalDescriptionSlug = "archean_additional",
            lifeFormDescriptionSlug = "archean_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 4003.0, endInMillionYears = 3600.0,
                tropicalSeaSurfaceTemperature = listOf(42.0, 37.0), globalMeanTemperature = listOf(32.0, 28.0),
                atmosphericOxygen = listOf(0.0, 0.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 3600.0, endInMillionYears = 2800.0,
                tropicalSeaSurfaceTemperature = listOf(37.0, 33.0), globalMeanTemperature = listOf(28.0, 24.0),
                atmosphericOxygen = listOf(0.0, 0.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 2800.0, endInMillionYears = 2500.0,
                tropicalSeaSurfaceTemperature = listOf(33.0, 25.0), globalMeanTemperature = listOf(24.0, 15.0, 10.0),
                atmosphericOxygen = listOf(0.0, 0.01)
            )
        ),
        DTO(
            id = 3,
            thumbnailId = "period_proterozoic",
            artworkId = "item_proterozoic",
            artworkAuthor = null,
            mapId = "item_proterozoic_ice_planet",
            mapAuthor = "Masato Hattori",
            titleSlug = "proterozoic",
            shortDescriptionSlug = "proterozoic_short_description",
            descriptionSlug = "proterozoic_description",
            timeScale = "2500-538.8",
            environmentSlug = "proterozoic_physics",
            additionalTitleSlug = "proterozoic_additional_title",
            additionalDescriptionSlug = "proterozoic_additional",
            lifeFormDescriptionSlug = "proterozoic_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 2500.0, endInMillionYears = 1600.0,
                tropicalSeaSurfaceTemperature = listOf(25.0, 0.0, 29.0, 33.0, 35.0, 34.0),
                globalMeanTemperature = listOf(10.0, -15.0, 21.0, 25.0, 27.0, 26.0),
                atmosphericOxygen = listOf(0.01, 2.0, 10.0, 1.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 1600.0, endInMillionYears = 1000.0,
                tropicalSeaSurfaceTemperature = listOf(34.0, 33.0, 32.0), globalMeanTemperature = listOf(26.0, 25.0, 24.0),
                atmosphericOxygen = listOf(1.0, 2.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 1000.0, endInMillionYears = 538.8,
                tropicalSeaSurfaceTemperature = listOf(32.0, 33.0, 32.0, 30.0, -2.0, 38.0, 30.0),
                globalMeanTemperature = listOf(24.0, 25.0, 24.0, 22.0, -30.0, 30.0, 20.0),
                atmosphericOxygen = listOf(2.0, 5.0, 12.0, 10.0)
            )
        ),
        DTO(
            id = 4,
            thumbnailId = "period_cambrian",
            artworkId = "item_cambrian",
            artworkAuthor = "Masato Hattori",
            mapId = "item_cambrian_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "cambrian",
            shortDescriptionSlug = "cambrian_short_description",
            descriptionSlug = "cambrian_description",
            timeScale = "538.8-486.85",
            environmentSlug = "cambrian_physics",
            additionalTitleSlug = "cambrian_additional_title",
            additionalDescriptionSlug = "cambrian_additional",
            lifeFormDescriptionSlug = "cambrian_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 538.8, endInMillionYears = 509.0,
                tropicalSeaSurfaceTemperature = listOf(30.0, 35.0), globalMeanTemperature = listOf(20.0, 25.0),
                atmosphericOxygen = listOf(10.0, 8.0, 12.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 509.0, endInMillionYears = 497.0,
                tropicalSeaSurfaceTemperature = listOf(35.0, 38.0), globalMeanTemperature = listOf(25.0, 28.0),
                atmosphericOxygen = listOf(12.0, 17.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 497.0, endInMillionYears = 486.8,
                tropicalSeaSurfaceTemperature = listOf(38.0, 42.0), globalMeanTemperature = listOf(28.0, 32.0),
                atmosphericOxygen = listOf(17.0, 25.0, 14.0, 12.0)
            )
        ),
        DTO(
            id = 5,
            thumbnailId = "period_ordovician",
            artworkId = "item_ordovician",
            artworkAuthor = "Masato Hattori",
            mapId = "item_ordovician_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "ordovician",
            shortDescriptionSlug = "ordovician_short_description",
            descriptionSlug = "ordovician_description",
            timeScale = "486.85-443.1",
            environmentSlug = "ordovician_physics",
            additionalTitleSlug = "ordovician_additional_title",
            additionalDescriptionSlug = "ordovician_additional",
            lifeFormDescriptionSlug = "ordovician_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 486.8, endInMillionYears = 470.0,
                tropicalSeaSurfaceTemperature = listOf(42.0, 35.0), globalMeanTemperature = listOf(32.0, 28.0),
                atmosphericOxygen = listOf(12.0, 13.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 470.0, endInMillionYears = 458.4,
                tropicalSeaSurfaceTemperature = listOf(35.0, 28.0), globalMeanTemperature = listOf(28.0, 21.0),
                atmosphericOxygen = listOf(13.0, 16.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 458.4, endInMillionYears = 443.1,
                tropicalSeaSurfaceTemperature = listOf(28.0, 26.0, 18.0, 25.0),
                globalMeanTemperature = listOf(21.0, 19.0, 11.0, 18.0), atmosphericOxygen = listOf(16.0, 16.5, 25.0, 15.0)
            )
        ),
        DTO(
            id = 6,
            thumbnailId = "period_silurian",
            artworkId = "item_silurian",
            artworkAuthor = "Masato Hattori",
            mapId = "item_silurian_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "silurian",
            shortDescriptionSlug = "silurian_short_description",
            descriptionSlug = "silurian_description",
            timeScale = "443.1-419.62",
            environmentSlug = "silurian_physics",
            additionalTitleSlug = "silurian_additional_title",
            additionalDescriptionSlug = "silurian_additional",
            lifeFormDescriptionSlug = "silurian_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 443.1, endInMillionYears = 433.4,
                tropicalSeaSurfaceTemperature = listOf(25.0, 29.0, 30.0), globalMeanTemperature = listOf(14.0, 20.5, 22.5),
                atmosphericOxygen = listOf(15.0, 17.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 433.4, endInMillionYears = 427.4,
                tropicalSeaSurfaceTemperature = listOf(30.0, 33.5), globalMeanTemperature = listOf(22.5, 25.0),
                atmosphericOxygen = listOf(17.0, 19.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 427.4, endInMillionYears = 419.6,
                tropicalSeaSurfaceTemperature = listOf(33.5, 35.0), globalMeanTemperature = listOf(25.0, 26.0),
                atmosphericOxygen = listOf(19.0, 21.0)
            )
        ),
        DTO(
            id = 7,
            thumbnailId = "period_devonian",
            artworkId = "item_devonian",
            artworkAuthor = "Masato Hattori",
            mapId = "item_devonian_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "devonian",
            shortDescriptionSlug = "devonian_short_description",
            descriptionSlug = "devonian_description",
            timeScale = "419.62-358.86",
            environmentSlug = "devonian_physics",
            additionalTitleSlug = "devonian_additional_title",
            additionalDescriptionSlug = "devonian_additional",
            lifeFormDescriptionSlug = "devonian_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 419.6, endInMillionYears = 393.3,
                tropicalSeaSurfaceTemperature = listOf(35.0, 36.0, 34.0), globalMeanTemperature = listOf(26.0, 28.0, 25.0),
                atmosphericOxygen = listOf(21.0, 17.0, 13.0, 18.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 393.3, endInMillionYears = 382.7,
                tropicalSeaSurfaceTemperature = listOf(34.0, 30.0), globalMeanTemperature = listOf(25.0, 20.0),
                atmosphericOxygen = listOf(18.0, 22.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 382.7, endInMillionYears = 358.9,
                tropicalSeaSurfaceTemperature = listOf(30.0, 26.0, 22.0), globalMeanTemperature = listOf(20.0, 14.0, 12.0),
                atmosphericOxygen = listOf(22.0, 26.0)
            )
        ),
        DTO(
            id = 8,
            thumbnailId = "period_carboniferous",
            artworkId = "item_carboniferous",
            artworkAuthor = "Masato Hattori",
            mapId = "item_carboniferous_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "carboniferous",
            shortDescriptionSlug = "carboniferous_short_description",
            descriptionSlug = "carboniferous_description",
            timeScale = "358.86-298.9",
            environmentSlug = "carboniferous_physics",
            additionalTitleSlug = "carboniferous_additional_title",
            additionalDescriptionSlug = "carboniferous_additional",
            lifeFormDescriptionSlug = "carboniferous_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 358.9, endInMillionYears = 323.2,
                tropicalSeaSurfaceTemperature = listOf(22.0, 26.0, 24.0), globalMeanTemperature = listOf(15.0, 18.0, 16.0),
                atmosphericOxygen = listOf(24.0, 32.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 323.2, endInMillionYears = 307.0,
                tropicalSeaSurfaceTemperature = listOf(24.0, 21.0), globalMeanTemperature = listOf(16.0, 12.0),
                atmosphericOxygen = listOf(32.0, 33.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 307.0, endInMillionYears = 298.9,
                tropicalSeaSurfaceTemperature = listOf(21.0, 23.0), globalMeanTemperature = listOf(12.0, 14.0),
                atmosphericOxygen = listOf(33.0, 35.0, 30.0)
            )
        ),
        DTO(
            id = 9,
            thumbnailId = "period_permian",
            artworkId = "item_permian",
            artworkAuthor = "Julius Csotonyi",
            mapId = "item_permian_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "permian",
            shortDescriptionSlug = "permian_short_description",
            descriptionSlug = "permian_description",
            timeScale = "298.9-251.902",
            environmentSlug = "permian_physics",
            additionalTitleSlug = "permian_additional_title",
            additionalDescriptionSlug = "permian_additional",
            lifeFormDescriptionSlug = "permian_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 298.9, endInMillionYears = 273.0,
                tropicalSeaSurfaceTemperature = listOf(23.0, 27.0, 29.0), globalMeanTemperature = listOf(14.0, 19.0, 21.0),
                atmosphericOxygen = listOf(30.0, 26.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 273.0, endInMillionYears = 259.5,
                tropicalSeaSurfaceTemperature = listOf(29.0, 32.5), globalMeanTemperature = listOf(21.0, 24.5),
                atmosphericOxygen = listOf(26.0, 21.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 259.5, endInMillionYears = 251.9,
                tropicalSeaSurfaceTemperature = listOf(32.5, 34.5, 40.0), globalMeanTemperature = listOf(24.5, 26.5, 32.0),
                atmosphericOxygen = listOf(21.0, 19.0, 13.0)
            )
        ),
        DTO(
            id = 10,
            thumbnailId = "period_triassic",
            artworkId = "item_triassic",
            artworkAuthor = null,
            mapId = "item_triassic_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "triassic",
            shortDescriptionSlug = "triassic_short_description",
            descriptionSlug = "triassic_description",
            timeScale = "251.902-201.4",
            environmentSlug = "triassic_physics",
            additionalTitleSlug = "triassic_additional_title",
            additionalDescriptionSlug = "triassic_additional",
            lifeFormDescriptionSlug = "triassic_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 251.9, endInMillionYears = 247.2,
                tropicalSeaSurfaceTemperature = listOf(40.0, 36.0), globalMeanTemperature = listOf(32.0, 28.0),
                atmosphericOxygen = listOf(13.0, 12.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 247.2, endInMillionYears = 237.0,
                tropicalSeaSurfaceTemperature = listOf(36.0, 31.0), globalMeanTemperature = listOf(28.0, 24.0),
                atmosphericOxygen = listOf(12.0, 15.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 237.0, endInMillionYears = 201.4,
                tropicalSeaSurfaceTemperature = listOf(31.0, 29.0, 35.0), globalMeanTemperature = listOf(24.0, 22.0, 28.0),
                atmosphericOxygen = listOf(15.0, 17.0, 15.0)
            )
        ),
        DTO(
            id = 11,
            thumbnailId = "period_jurassic",
            artworkId = "item_jurassic",
            artworkAuthor = "Masato Hattori",
            mapId = "item_jurassic_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "jurassic",
            shortDescriptionSlug = "jurassic_short_description",
            descriptionSlug = "jurassic_description",
            timeScale = "201.4-143.1",
            environmentSlug = "jurassic_physics",
            additionalTitleSlug = "jurassic_additional_title",
            additionalDescriptionSlug = "jurassic_additional",
            lifeFormDescriptionSlug = "jurassic_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 201.4, endInMillionYears = 174.1,
                tropicalSeaSurfaceTemperature = listOf(35.0, 30.0, 34.0, 30.0), globalMeanTemperature = listOf(28.0, 23.0, 27.0, 23.0),
                atmosphericOxygen = listOf(15.0, 17.0, 15.0, 19.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 174.1, endInMillionYears = 163.5,
                tropicalSeaSurfaceTemperature = listOf(30.0, 27.0), globalMeanTemperature = listOf(23.0, 20.0),
                atmosphericOxygen = listOf(19.0, 21.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 163.5, endInMillionYears = 143.1,
                tropicalSeaSurfaceTemperature = listOf(27.0, 31.0, 29.0), globalMeanTemperature = listOf(20.0, 24.0, 22.0),
                atmosphericOxygen = listOf(21.0, 24.0)
            )
        ),
        DTO(
            id = 12,
            thumbnailId = "period_cretaceous",
            artworkId = "item_cretaceous",
            artworkAuthor = "Masato Hattori",
            mapId = "item_cretaceous_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "cretaceous",
            shortDescriptionSlug = "cretaceous_short_description",
            descriptionSlug = "cretaceous_description",
            timeScale = "143.1-66",
            environmentSlug = "cretaceous_physics",
            additionalTitleSlug = "cretaceous_additional_title",
            additionalDescriptionSlug = "cretaceous_additional",
            lifeFormDescriptionSlug = "cretaceous_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 143.1, endInMillionYears = 113.0,
                tropicalSeaSurfaceTemperature = listOf(29.0, 27.0, 32.0, 33.0), globalMeanTemperature = listOf(22.0, 20.0, 24.0, 25.0),
                atmosphericOxygen = listOf(24.0, 25.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 113.0, endInMillionYears = 89.8,
                tropicalSeaSurfaceTemperature = listOf(33.0, 37.0, 34.5), globalMeanTemperature = listOf(25.0, 30.0, 27.0),
                atmosphericOxygen = listOf(25.0, 27.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 89.8, endInMillionYears = 66.0,
                tropicalSeaSurfaceTemperature = listOf(34.5, 28.0, 30.0, 26.0), globalMeanTemperature = listOf(27.0, 22.0, 23.0, 19.0),
                atmosphericOxygen = listOf(27.0, 28.0, 25.0)
            )
        ),
        DTO(
            id = 13,
            thumbnailId = "period_paleogene",
            artworkId = "item_paleogene",
            artworkAuthor = "Emilio Rolandi",
            mapId = "item_paleogene_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "paleogene",
            shortDescriptionSlug = "paleogene_short_description",
            descriptionSlug = "paleogene_description",
            timeScale = "66-23.04",
            environmentSlug = "paleogene_physics",
            additionalTitleSlug = "paleogene_additional_title",
            additionalDescriptionSlug = "paleogene_additional",
            lifeFormDescriptionSlug = "paleogene_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 66.0, endInMillionYears = 56.0,
                tropicalSeaSurfaceTemperature = listOf(26.0, 30.0, 34.0), globalMeanTemperature = listOf(19.0, 22.0, 27.0),
                atmosphericOxygen = listOf(25.0, 24.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 56.0, endInMillionYears = 33.9,
                tropicalSeaSurfaceTemperature = listOf(34.0, 35.5, 32.0, 29.0), globalMeanTemperature = listOf(27.0, 28.5, 23.0, 17.5),
                atmosphericOxygen = listOf(24.0, 23.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 33.9, endInMillionYears = 23.04,
                tropicalSeaSurfaceTemperature = listOf(29.0, 27.0, 28.0), globalMeanTemperature = listOf(17.5, 15.5, 16.5),
                atmosphericOxygen = listOf(23.0, 21.5)
            )
        ),
        DTO(
            id = 14,
            thumbnailId = "period_neogene",
            artworkId = "item_neogene",
            artworkAuthor = "Mauricio Antón",
            mapId = "item_neogene_map",
            mapAuthor = "C. R. Scotese",
            titleSlug = "neogene",
            shortDescriptionSlug = "neogene_short_description",
            descriptionSlug = "neogene_description",
            timeScale = "23.04-2.58",
            environmentSlug = "neogene_physics",
            additionalTitleSlug = "neogene_additional_title",
            additionalDescriptionSlug = "neogene_additional",
            lifeFormDescriptionSlug = "neogene_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 23.04, endInMillionYears = 15.97,
                tropicalSeaSurfaceTemperature = listOf(28.0, 28.5), globalMeanTemperature = listOf(16.0, 18.0),
                atmosphericOxygen = listOf(21.5, 21.2)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 15.97, endInMillionYears = 5.33,
                tropicalSeaSurfaceTemperature = listOf(28.5, 30.0, 27.0), globalMeanTemperature = listOf(18.0, 19.5, 15.5),
                atmosphericOxygen = listOf(21.2, 21.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 5.33, endInMillionYears = 2.58,
                tropicalSeaSurfaceTemperature = listOf(27.0, 28.0, 26.5), globalMeanTemperature = listOf(15.5, 17.0, 14.5),
                atmosphericOxygen = listOf(21.0, 20.9)
            )
        ),
        DTO(
            id = 15,
            thumbnailId = "period_quaternary",
            artworkId = "item_quaternary",
            artworkAuthor = "Mauricio Antón",
            mapId = "item_quaternary_map_1",
            mapAuthor = "C. R. Scotese",
            titleSlug = "quaternary",
            shortDescriptionSlug = "quaternary_short_description",
            descriptionSlug = "quaternary_description",
            timeScale = "2.58-0",
            environmentSlug = "quaternary_physics",
            additionalTitleSlug = "quaternary_additional_title",
            additionalDescriptionSlug = "quaternary_additional",
            lifeFormDescriptionSlug = "quaternary_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 2.58, endInMillionYears = 0.77,
                tropicalSeaSurfaceTemperature = listOf(26.5, 26.0, 27.5), globalMeanTemperature = listOf(14.5, 11.0, 14.0),
                atmosphericOxygen = listOf(20.95, 20.95)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 0.77, endInMillionYears = 0.0117,
                tropicalSeaSurfaceTemperature = listOf(27.5, 25.2, 28.0, 25.0), globalMeanTemperature = listOf(14.0, 9.0, 15.0, 9.0),
                atmosphericOxygen = listOf(20.95, 20.95)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 0.0117, endInMillionYears = 0.0,
                tropicalSeaSurfaceTemperature = listOf(25.0, 27.5, 28.0), globalMeanTemperature = listOf(9.0, 14.0, 15.0),
                atmosphericOxygen = listOf(20.95, 20.95)
            )
        ),
        DTO(
            id = 16,
            thumbnailId = "period_future",
            artworkId = "item_future",
            artworkAuthor = null,
            mapId = "item_quaternary_map_3",
            mapAuthor = "C. R. Scotese",
            titleSlug = "future",
            shortDescriptionSlug = "future_short_description",
            descriptionSlug = "future_description",
            timeScale = "0-3230",
            environmentSlug = "future_physics",
            additionalTitleSlug = "future_additional_title",
            additionalDescriptionSlug = "future_additional",
            lifeFormDescriptionSlug = "future_life_forms",
            earlyPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 0.0, endInMillionYears = 650.0,
                tropicalSeaSurfaceTemperature = listOf(27.5, 32.0, 42.0, 55.0), globalMeanTemperature = listOf(15.0, 20.0, 30.0, 42.0),
                atmosphericOxygen = listOf(20.95, 23.0, 15.0, 1.0)
            ),
            midPartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 650.0, endInMillionYears = 1300.0,
                tropicalSeaSurfaceTemperature = listOf(55.0, 80.0, 110.0), globalMeanTemperature = listOf(42.0, 70.0, 120.0, 160.0),
                atmosphericOxygen = listOf(1.0, 5.0, 0.0)
            ),
            latePartCharacteristics = PeriodCharacteristics(
                startInMillionYears = 1300.0, endInMillionYears = 3230.0,
                tropicalSeaSurfaceTemperature = emptyList(), globalMeanTemperature = listOf(160.0, 400.0, 900.0, 1400.0),
                atmosphericOxygen = listOf(0.0, 0.0)
            )
        )
    )
}
