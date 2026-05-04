package kz.idl.domain.dto.sota

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class SotaMatchLineupResponseDTO(
    val date: String,
    val referees: SotaRefereesDTO,
    @SerialName("home_team")
    val homeTeam: SotaTeamLineupDTO,
    @SerialName("away_team")
    val awayTeam: SotaTeamLineupDTO,
    @SerialName("is_planned_live")
    val isPlannedLive: Boolean
)

@Serializable
data class SotaRefereesDTO(
    val main: String,
    @SerialName("1st_assistant")
    val firstAssistant: String,
    @SerialName("2nd_assistant")
    val secondAssistant: String,
    @SerialName("4th_referee")
    val fourthReferee: String,
    @SerialName("video_assistant_1")
    val varAssistant: String,
    @SerialName("video_assistant_main")
    val varMain: String,
    @SerialName("match_inspector")
    val matchInspector: String
)

@Serializable
data class SotaTeamLineupDTO(
    val id: String,
    val name: String,
    @SerialName("short_name")
    val shortName: String,
    @SerialName("brand_color")
    val brandColor: String,
    @SerialName("bas_logo_path")
    val logoPath: String,
    val coach: SotaMatchLineUpStaffDTO,
    @SerialName("first_assistant")
    val firstAssistant: SotaMatchLineUpStaffDTO,
    @SerialName("second_assistant")
    val secondAssistant: SotaMatchLineUpStaffDTO,
    val lineup: List<SotaMatchLineUpPlayerDTO>
)

@Serializable
data class SotaMatchLineUpStaffDTO(
    @SerialName("first_name")
    val firstName: String,
    @SerialName("last_name")
    val lastName: List<String>
)

@Serializable
data class SotaMatchLineUpPlayerDTO(
    val id: String,
    val number: Int,
    @SerialName("full_name")
    val firstName: String,
    @SerialName("last_name")
    val lastName: String,
    @SerialName("is_gk")
    val isGoalkeeper: Boolean,
    @SerialName("is_captain")
    val isCaptain: Boolean,
    @SerialName("bas_image_path")
    val imagePath: String?
)