package kz.idl.domain.dto.kff_api

import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KffNationalPlayerResponseDTO(
    val success: Boolean,
    val code: Int,
    val data: List<KffNationalPlayerDTO>
)

@Serializable
data class KffNationalPlayerDTO(
    @SerialName("id")
    val id: Int,
    @SerialName("first_name")
    val firstName: String?,
    @SerialName("last_name")
    val lastName: String?,
    @SerialName("middle_name")
    val middleName: String?,
    @SerialName("birthday")
    val birthday: LocalDate?,
    @SerialName("citizenship_id")
    val citizenshipId: Int?,
    @SerialName("nationality")
    val nationality: String,
    @SerialName("height")
    val height: Int?,
    @SerialName("weight")
    val weight: Int?,
    @SerialName("no")
    val no: Int?,
    @SerialName("description")
    val description: String,
    @SerialName("club")
    val club: String,
    @SerialName("games")
    val games: Int,
    @SerialName("goals")
    val goals: Int,
    @SerialName("missed_goals")
    val missedGoals: Int,
    @SerialName("birthday_ts")
    val birthdayTs: Long?,
    @SerialName("image")
    val image: NationalPlayerImageDTO?,
    @SerialName("line")
    val line: NationalPlayerLineDTO?,
)

@Serializable
data class NationalPlayerImageDTO(
    @SerialName("original")
    val original: String?,
    @SerialName("square")
    val square: String?,
    @SerialName("thumb")
    val thumb: String?,
    @SerialName("avatar")
    val avatar: String?,
    @SerialName("content")
    val content: String?,
)

@Serializable
data class NationalPlayerLineDTO(
    @SerialName("id")
    val id: Int,
    @SerialName("title")
    val title: String,
)