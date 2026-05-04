package kz.idl.domain.dto.sota

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class SotaTeamStatsResponseDTO(
    val result: String,
    val data: SotaTeamDataDTO
)

@Serializable
data class SotaTeamDataDTO(
    @SerialName("latest_update_date_time")
    val latestUpdate: String?,
    val teams: List<SotaTeamDTO>
)

@Serializable
data class SotaTeamDTO(
    val id: Int,
    val name: String,
    val stats: SotaTeamPerformanceDTO
)

@Serializable
data class SotaTeamPerformanceDTO(
    val minutes: Int,
    val possession: Double,
    @SerialName("possession_percent")
    val possessionPercent: Int,
    val foul: Int,
    val offside: Int,
    val goal: Int,
    val xg: Double,
    val shot: Int,
    @SerialName("shots_on_goal")
    val shotsOnGoal: Int,
    @SerialName("shot_ratio")
    val shotRatio: Double,
    @SerialName("shots_off_goal")
    val shotsOffGoal: Int,
    val corner: Int,
    @SerialName("corner_ratio")
    val cornerRatio: Double,
    val freekick: Int,
    @SerialName("freekick_shot")
    val freekickShot: Int,
    @SerialName("freekick_shot_ratio")
    val freekickShotRatio: Double,
    @SerialName("freekick_pass")
    val freekickPass: Int,
    @SerialName("freekick_pass_ratio")
    val freekickPassRatio: Double,
    val out: Int,
    @SerialName("out_ratio")
    val outRatio: Double,
    @SerialName("goal_kick")
    val goalKick: Int,
    @SerialName("goal_kick_ratio")
    val goalKickRatio: Double,
    val penalty: Int,
    @SerialName("penalty_ratio")
    val penaltyRatio: Double,
    @SerialName("goal_pass")
    val goalPass: Int,
    val pass: Int,
    @SerialName("pass_ratio")
    val passRatio: Double,
    @SerialName("pass_forward")
    val passForward: Int,
    @SerialName("pass_forward_ratio")
    val passForwardRatio: Double,
    @SerialName("pass_progressive")
    val passProgressive: Int,
    @SerialName("pass_progressive_ratio")
    val passProgressiveRatio: Double,
    @SerialName("key_pass")
    val keyPass: Int,
    @SerialName("key_pass_ratio")
    val keyPassRatio: Double,
    @SerialName("pass_to_3rd")
    val passTo3rd: Int,
    @SerialName("pass_to_3rd_ratio")
    val passTo3rdRatio: Double,
    @SerialName("pass_to_box")
    val passToBox: Int,
    @SerialName("pass_to_box_ratio")
    val passToBoxRatio: Double,
    @SerialName("pass_cross")
    val passCross: Int,
    @SerialName("pass_cross_ratio")
    val passCrossRatio: Double,
    @SerialName("pass_long")
    val passLong: Int,
    @SerialName("pass_long_ratio_ratio") // Сохранено оригинальное имя из JSON
    val passLongRatio: Double,
    val dribble: Int,
    @SerialName("dribble_ratio")
    val dribbleRatio: Double,
    val tackle: Int,
    @SerialName("tackle1-1")
    val tackleOneOnOne: Int,
    @SerialName("tackle1-1_ratio")
    val tackleOneOnOneRatio: Double,
    val interception: Int,
    val recovery: Int,
    val duel: Int,
    @SerialName("duel_ratio")
    val duelRatio: Double,
    // Единоборства в защите
    @SerialName("ground_duel_defence")
    val groundDuelDefence: Int,
    @SerialName("ground_duel_defence_ratio")
    val groundDuelDefenceRatio: Double,
    @SerialName("aerial_duel_defence")
    val aerialDuelDefence: Int,
    @SerialName("aerial_duel_defence_ratio")
    val aerialDuelDefenceRatio: Double,
    // Единоборства в атаке
    @SerialName("ground_duel_offence")
    val groundDuelOffence: Int,
    @SerialName("ground_duel_offence_ratio")
    val groundDuelOffenceRatio: Double,
    @SerialName("aerial_duel_offence")
    val aerialDuelOffence: Int,
    @SerialName("aerial_duel_offence_ratio")
    val aerialDuelOffenceRatio: Double,
    // Карточки
    @SerialName("yellow_cards")
    val yellowCards: Int,
    @SerialName("second_yellow_cards")
    val secondYellowCards: Int,
    @SerialName("red_cards")
    val redCards: Int
)