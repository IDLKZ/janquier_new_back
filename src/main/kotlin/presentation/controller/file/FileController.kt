package kz.idl.presentation.controller.file

import io.github.smiley4.ktoropenapi.delete
import io.github.smiley4.ktoropenapi.post
import io.github.smiley4.ktoropenapi.put
import io.github.smiley4.ktoropenapi.get
import io.ktor.server.request.receiveMultipart
import io.ktor.server.routing.Route
import io.ktor.server.routing.route
import kz.idl.core.db.table.file.FileTable
import kz.idl.core.shared.constrained.ApiRouteConstrained
import kz.idl.core.shared.utils.ApiResponseHelper.created
import kz.idl.core.shared.utils.ApiResponseHelper.success
import kz.idl.domain.dto.file.FileDTO
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getDeleteOldFile
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getFolder
import kz.idl.domain.openapi.ParameterConfiguration.Companion.getId
import kz.idl.domain.openapi.badRequest
import kz.idl.domain.openapi.folderUpload
import kz.idl.domain.openapi.fromFilter
import kz.idl.domain.openapi.internalError
import kz.idl.domain.openapi.okPaginationWrapped
import kz.idl.domain.openapi.okWrapped
import kz.idl.domain.openapi.oneFileUpload
import kz.idl.domain.openapi.onlyDeleteOldFileQueryParameter
import kz.idl.domain.openapi.onlyIdPath
import kz.idl.domain.openapi.withLocaleHeader
import kz.idl.domain.use_case.file.command.FileCreateUseCase
import kz.idl.domain.use_case.file.command.FileDeleteUseCase
import kz.idl.domain.use_case.file.command.FileUpdateUseCase
import kz.idl.domain.use_case.file.query.FileGetByIdUseCase
import kz.idl.domain.use_case.file.query.FilePaginateUseCase
import kz.idl.infrastructure.filter.file.FileFilter
import kz.idl.infrastructure.filter.file.FileQueryParameter
import kz.idl.presentation.controller.BaseController
import org.koin.core.component.inject

class FileController : BaseController() {

    val fileCreateUseCase by inject<FileCreateUseCase>()
    val fileUpdateUseCase by inject<FileUpdateUseCase>()
    val fileDeleteUseCase by inject<FileDeleteUseCase>()
    val filePaginateUseCase by inject<FilePaginateUseCase>()
    val fileGetByIdUseCase by inject<FileGetByIdUseCase>()

    override fun register(route: Route, routeName: String) {
        route.route(routeName){

            //Query
            get(
                path = ApiRouteConstrained.PAGINATE_API,
                builder = {
                    summary = "Получить все файлы"
                    description = "Загрузка файла"
                    tags(ApiRouteConstrained.FILE_TAG)
                    request {
                        withLocaleHeader()
                        fromFilter(FileFilter::class)
                    }
                    response {
                        okPaginationWrapped<FileDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val filter = FileQueryParameter().fromParameter(call.parameters, table = FileTable)
                    val result = filePaginateUseCase(filter)
                    call.success(result)
                }
            )

            get(
                path = ApiRouteConstrained.GET_BY_ID_API,
                builder = {
                    summary = "Получить файлы по id"
                    description = "Получить файлы по идентификаторам"
                    tags(ApiRouteConstrained.FILE_TAG)
                    request {
                        withLocaleHeader()
                        onlyIdPath()
                    }
                    response {
                        okWrapped<FileDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val result = fileGetByIdUseCase(id)
                    call.success(result)
                }
            )

            //Create
            post(
                path = ApiRouteConstrained.CREATE_API,
                builder = {
                    summary = "Загрузка одного файла"
                    description = "Загрузка файла"
                    tags(ApiRouteConstrained.FILE_TAG)
                    request {
                        withLocaleHeader()
                        oneFileUpload()
                        folderUpload()
                    }
                    response {
                        okWrapped<FileDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body={
                    val file = call.receiveMultipart()
                    val folder:String = call.parameters.getFolder()
                    val response = fileCreateUseCase(
                        multiPartData = file,
                        subFolder = folder,
                    )
                    call.created(response)
                }
            )

            put(
                path = ApiRouteConstrained.UPDATE_BY_ID_API,
                builder = {
                    summary="Обновить файл"
                    description = "Обновите файлы с данными с удалением файла (опционально)"
                    tags(ApiRouteConstrained.FILE_TAG)
                    request {
                        withLocaleHeader()
                        onlyIdPath()
                        oneFileUpload()
                        folderUpload()
                        onlyDeleteOldFileQueryParameter()
                    }
                    response {
                        okWrapped<FileDTO>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val file = call.receiveMultipart()
                    val folder:String = call.parameters.getFolder()
                    val deleteOldFile = call.parameters.getDeleteOldFile()
                    val response = fileUpdateUseCase(
                        id = id,
                        multiPartData = file,
                        subFolder = folder,
                        deleteOldFile = deleteOldFile,
                    )
                    call.success(response)
                }
            )

            delete(
                path = ApiRouteConstrained.DELETE_BY_ID_API,
                builder = {
                    summary="Удалить файл"
                    description = "Удалить файлы с данными с удалением файла (опционально)"
                    tags(ApiRouteConstrained.FILE_TAG)
                    request {
                        withLocaleHeader()
                        onlyIdPath()
                        onlyDeleteOldFileQueryParameter()
                    }
                    response {
                        okWrapped<Boolean>()
                        badRequest()
                        internalError()
                    }
                },
                body = {
                    val id = call.parameters.getId()
                    val deleteOldFile = call.parameters.getDeleteOldFile()
                    val response = fileDeleteUseCase(
                        id = id,
                        deleteOldFile = deleteOldFile,
                    )
                    call.success(response)
                }
            )
        }
    }

}