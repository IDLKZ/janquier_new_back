package kz.idl.domain.dto.kff_api
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KffSingleNewsResponseDto(
    @SerialName("success") val success: Boolean,
    @SerialName("code")    val code: Int,
    @SerialName("data")    val data: KffSingleNewsDto,
)

@Serializable
data class KffSingleNewsDto(
    @SerialName("id")            val id: Int,
    @SerialName("title")         val title: String,
    @SerialName("teaser")        val teaser: String,
    @SerialName("shown_date")    val shownDate: String,
    @SerialName("type_id")       val typeId: Int,
    @SerialName("views_cnt")     val viewsCount: Int,
    @SerialName("shown_date_ts") val shownDateTs: Long,
    @SerialName("link")          val link: String,
    @SerialName("image")         val image: String,
    @SerialName("body")          val body: String,
)