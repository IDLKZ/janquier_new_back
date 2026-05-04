package kz.idl.domain.dto.kff_api
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class KffNationalNewsResponseDTO(
    @SerialName("success") val success: Boolean,
    @SerialName("code")    val code: Int,
    @SerialName("data")    val data: List<KffNationalNewsItemDTO>,
    @SerialName("meta")    val meta: KffNationalNewsMetaDTO,
)

@Serializable
data class KffNationalNewsItemDTO(
    @SerialName("id")           val id: Int,
    @SerialName("title")        val title: String,
    @SerialName("teaser")       val teaser: String,
    @SerialName("shown_date")   val shownDate: String,
    @SerialName("type_id")      val typeId: Int,
    @SerialName("views_cnt")    val viewsCount: Int,
    @SerialName("shown_date_ts") val shownDateTs: Long,
    @SerialName("link")         val link: String,
    @SerialName("image")        val image: KffNationalNewsImageDTO? = null,
)

@Serializable
data class KffNationalNewsImageDTO(
    @SerialName("original") val original: String?= null,
    @SerialName("square")   val square: String?= null,
    @SerialName("thumb")    val thumb: String?= null,
    @SerialName("avatar")   val avatar: String?= null,
    @SerialName("content")  val content: String?= null,
)

@Serializable
data class KffNationalNewsMetaDTO(
    @SerialName("page")          val page: Int,
    @SerialName("per_page")      val perPage: Int,
    @SerialName("total")         val total: Int,
    @SerialName("last_page")     val lastPage: Int,
    @SerialName("has_next")      val hasNext: Boolean,
    @SerialName("has_prev")      val hasPrev: Boolean,
    @SerialName("next_page")     val nextPage: Int?,
    @SerialName("prev_page")     val prevPage: Int?,
    @SerialName("next_page_url") val nextPageUrl: String?,
    @SerialName("prev_page_url") val prevPageUrl: String?,
)