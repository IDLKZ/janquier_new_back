# Permission Implementation Command

## ✅ Статус: ЗАВЕРШЕНО

Все файлы созданы, проект успешно собран.

---

## Структура Permission

### Таблица БД (PermissionTable)
```kotlin
object PermissionTable : SoftDeleteAtTable(TableNameSharedConstraints.PERMISSIONS_TABLE_NAME) {
    val titleRu : Column<String> = varchar(t.TITLE_RU, t.VARCHAR_SIZE);
    val titleKk : Column<String?> = varchar(t.TITLE_KK, t.VARCHAR_SIZE).nullable();
    val titleEn : Column<String?> = varchar(t.TITLE_EN, t.VARCHAR_SIZE).nullable();
    val value : Column<String> = varchar(t.VALUE, t.UNIQUE_VALUE_SIZE).uniqueIndex("idx_permissions_value");
}
```

### DTO (уже созданы)
- `PermissionDTO` - основная DTO
- `PermissionWithRoleDTO` - DTO с ролями
- `PermissionCDTO` - DTO для создания/обновления
- `PermissionUDTO` - DTO для обновления по ID

### Маппер (уже создан)
- `PermissionMapper.kt` - содержит функции:
  - `toPermissionDTO()` - маппинг ResultRow в PermissionDTO
  - `toPermissionList()` - маппинг списка
  - `toPermissionWithRelationsDTOList()` - маппинг с ролями

### Фильтры (уже созданы)
- `PermissionFilter.kt` - фильтр с полями:
  - `value` - фильтр по значению
  - `ids` - список ID
  - `values` - список значений
  - наследует BasePaginationFilter
- `PermissionQueryParameter.kt` - парсер параметров запроса

## План реализации

### 1. DbSource (интерфейс)
**Файл:** `src/main/kotlin/domain/source/db/permission/PermissionDbSource.kt`

```kotlin
package kz.idl.domain.source.db.permission

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.domain.source.db.BaseDbDatasource

interface PermissionDbSource : BaseDbDatasource<PermissionTable> {}
```

### 2. DbSourceImpl (реализация)
**Файл:** `src/main/kotlin/infrastructure/source/db/permission/PermissionDbSourceImpl.kt`

```kotlin
package kz.idl.infrastructure.source.db.permission

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.infrastructure.source.db.BaseDbDatasourceImpl
import org.jetbrains.exposed.v1.jdbc.Query
import org.jetbrains.exposed.v1.jdbc.leftJoin
import org.jetbrains.exposed.v1.jdbc.selectAll

class PermissionDbSourceImpl(table: PermissionTable) : BaseDbDatasourceImpl<PermissionTable>(table), PermissionDbSource {

    override fun baseJoinQuery(): Query {
        return table.leftJoin(RolePermissionTable)
            .leftJoin(RoleTable)
            .selectAll()
    }
}
```

### 3. Регистрация в DI Module
**Файл:** `src/main/kotlin/core/di/koin/DbSourceDiModule.kt` (обновить)

Добавить в модуль:
```kotlin
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.infrastructure.source.db.permission.PermissionDbSourceImpl

val dbSourceDiModule = module {
    single<RoleDbSource> { RoleDbSourceImpl(RoleTable) }
    single<PermissionDbSource> { PermissionDbSourceImpl(PermissionTable) }
}
```

### 4. UseCase - Command

#### 4.1 Create
**Файл:** `src/main/kotlin/domain/use_case/permission/command/PermissionCreateUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.applyMap
import kz.idl.domain.dto.permission.PermissionCDTO
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.mapper.permission.toPermissionDTO
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.permission.PermissionFilter

class PermissionCreateUseCase(
    private val permissionDbSource: PermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(dto: PermissionCDTO): PermissionDTO = tx(
        before = {
            dto.value = dto.resolvedValue
            validateDTO(validator, dto)
        }
    ) {
        val existing = permissionDbSource.countWithFilter(
            filter = PermissionFilter.byValue(dto.value!!)
        )
        if (existing > 0) {
            throw ApiBadRequestException(messageKey = SharedLocalizedKeys.ValidationUniqueValueExistMessage)
        }
        permissionDbSource.create(
            insertBlock = dto.createEntity(PermissionTable),
            mapper = { it.toPermissionDTO() }
        ) ?: throw ApiInternalException()
    }
}
```

#### 4.2 Update
**Файл:** `src/main/kotlin/domain/use_case/permission/command/PermissionUpdateUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.applyMap
import kz.idl.domain.dto.permission.PermissionCDTO
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.mapper.permission.toPermissionDTO
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.permission.PermissionFilter

class PermissionUpdateUseCase(
    private val permissionDbSource: PermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(id: Long, dto: PermissionCDTO): PermissionDTO = tx(
        before = {
            dto.value = dto.resolvedValue
            validateDTO(validator, dto)
        }
    ) {
        val existing = permissionDbSource.countWithFilter(
            filter = PermissionFilter.byValueAndExcludeId(dto.value!!, id)
        )
        if (existing > 0) {
            throw ApiBadRequestException(messageKey = SharedLocalizedKeys.ValidationUniqueValueExistMessage)
        }
        permissionDbSource.update(
            id = id,
            updateBlock = { dto.applyUpdate(PermissionTable, it) },
            mapper = { it.toPermissionDTO() }
        ) ?: throw ApiBadRequestException()
    }
}
```

#### 4.3 Delete
**Файл:** `src/main/kotlin/domain/use_case/permission/command/PermissionDeleteByIdUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.command

import kz.idl.core.failures.ApiBadRequestException
import kz.idl.domain.source.db.permission.PermissionDbSource

class PermissionDeleteByIdUseCase(
    private val permissionDbSource: PermissionDbSource
) {
    operator suspend fun invoke(id: Long, hardDelete: Boolean = false): Boolean {
        return permissionDbSource.delete(id, hardDelete)
    }
}
```

#### 4.4 Restore
**Файл:** `src/main/kotlin/domain/use_case/permission/command/PermissionRestoreUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.command

import kz.idl.domain.source.db.permission.PermissionDbSource

class PermissionRestoreUseCase(
    private val permissionDbSource: PermissionDbSource
) {
    operator suspend fun invoke(id: Long): Boolean {
        return permissionDbSource.restore(id)
    }
}
```

#### 4.5 BulkCreate
**Файл:** `src/main/kotlin/domain/use_case/permission/command/PermissionBulkCreateUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.applyMap
import kz.idl.domain.dto.permission.PermissionCDTO
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.mapper.permission.toPermissionDTO
import kz.idl.domain.source.db.eachRow
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.permission.PermissionFilter

class PermissionBulkCreateUseCase(
    private val permissionDbSource: PermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(dtoList: List<PermissionCDTO>): List<PermissionDTO> = tx(
        before = {
            if (dtoList.isEmpty()) {
                throw ApiBadRequestException()
            }
            dtoList.forEach { itemDto ->
                itemDto.value = itemDto.resolvedValue
                validateDTO(validator, itemDto)
            }
        }
    ) {
        val resolvedValues = dtoList.map { it.resolvedValue }

        val existingValues = if (resolvedValues.isNotEmpty()) {
            permissionDbSource.findAllWithFilter(
                filter = PermissionFilter(values = resolvedValues),
                mapper = eachRow { it.toPermissionDTO() }
            ).map { it.value }.toSet()
        } else emptySet()

        val uniqueDtos = dtoList.filterNot { existingValues.contains(it.resolvedValue) }

        if (uniqueDtos.isEmpty()) {
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.ValidationUniqueValueExistMessage
            )
        }
        permissionDbSource.bulkCreate(
            items = uniqueDtos,
            insertBlock = { dto -> applyMap(dto.bindMap(PermissionTable)) },
            mapper = { it.toPermissionDTO() }
        )
    }
}
```

#### 4.6 BulkUpdate
**Файл:** `src/main/kotlin/domain/use_case/permission/command/PermissionBulkUpdateUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.applyMap
import kz.idl.domain.dto.permission.PermissionCDTO
import kz.idl.domain.dto.permission.PermissionDTO
import kz.idl.domain.dto.permission.PermissionUDTO
import kz.idl.domain.mapper.permission.toPermissionDTO
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.permission.PermissionFilter

class PermissionBulkUpdateUseCase(
    private val permissionDbSource: PermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(dtoList: List<PermissionUDTO>): List<PermissionDTO> = tx(
        before = {
            if (dtoList.isEmpty()) {
                throw ApiBadRequestException()
            }
            dtoList.forEach { itemDto ->
                itemDto.data.value = itemDto.data.resolvedValue
                validateDTO(validator, itemDto.data)
            }
        }
    ) {
        val ids = dtoList.map { it.id }

        val updates = dtoList.map { uDto ->
            uDto.id to { stmt: org.jetbrains.exposed.v1.core.statements.UpdateStatement ->
                uDto.data.applyUpdate(PermissionTable, stmt)
            }
        }

        permissionDbSource.bulkUpdate(
            updates = updates,
            mapper = { it.toPermissionDTO() }
        )
    }
}
```

#### 4.7 BulkDelete
**Файл:** `src/main/kotlin/domain/use_case/permission/command/PermissionBulkDeleteUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.command

import kz.idl.domain.source.db.permission.PermissionDbSource

class PermissionBulkDeleteUseCase(
    private val permissionDbSource: PermissionDbSource
) {
    operator suspend fun invoke(ids: List<Long>, hardDelete: Boolean = false): Int {
        return permissionDbSource.bulkDelete(ids, hardDelete)
    }
}
```

#### 4.8 BulkRestore
**Файл:** `src/main/kotlin/domain/use_case/permission/command/PermissionBulkRestoreUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.command

import kz.idl.domain.source.db.permission.PermissionDbSource

class PermissionBulkRestoreUseCase(
    private val permissionDbSource: PermissionDbSource
) {
    operator suspend fun invoke(ids: List<Long>): Int {
        return permissionDbSource.bulkRestore(ids)
    }
}
```

### 5. UseCase - Query

#### 5.1 GetById
**Файл:** `src/main/kotlin/domain/use_case/permission/query/PermissionGetByIdUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.query

import kz.idl.core.failures.ApiNotFoundException
import kz.idl.domain.dto.permission.PermissionWithRoleDTO
import kz.idl.domain.mapper.permission.toPermissionWithRelationsDTOList
import kz.idl.domain.source.db.permission.PermissionDbSource

class PermissionGetByIdUseCase(
    private val permissionDbSource: PermissionDbSource
) {
    operator suspend fun invoke(id: Long, showDeleted: Boolean? = null, includeJoin: Boolean? = false): PermissionWithRoleDTO {
        val result = permissionDbSource.findByLongId(
            id = id,
            includeJoin = includeJoin,
            showDeleted = showDeleted,
            mapper = { it.toPermissionWithRelationsDTOList() }
        ) ?: throw ApiNotFoundException()
        return result
    }
}
```

#### 5.2 GetAll
**Файл:** `src/main/kotlin/domain/use_case/permission/query/PermissionGetAllUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.query

import kz.idl.domain.dto.permission.PermissionWithRoleDTO
import kz.idl.domain.mapper.permission.toPermissionWithRelationsDTOList
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.infrastructure.filter.permission.PermissionFilter

class PermissionGetAllUseCase(
    private val permissionDbSource: PermissionDbSource
) {
    operator suspend fun invoke(filter: PermissionFilter): List<PermissionWithRoleDTO> {
        return permissionDbSource.findAllWithFilter(
            filter = filter,
            mapper = { it.toPermissionWithRelationsDTOList() }
        )
    }
}
```

#### 5.3 Paginate
**Файл:** `src/main/kotlin/domain/use_case/permission/query/PermissionPaginationUseCase.kt`

```kotlin
package kz.idl.domain.use_case.permission.query

import kz.idl.domain.dto.permission.PermissionWithRoleDTO
import kz.idl.domain.dto.PaginationMetaDTO
import kz.idl.domain.mapper.permission.toPermissionWithRelationsDTOList
import kz.idl.domain.source.db.permission.PermissionDbSource
import kz.idl.infrastructure.filter.permission.PermissionFilter

class PermissionPaginationUseCase(
    private val permissionDbSource: PermissionDbSource
) {
    operator suspend fun invoke(filter: PermissionFilter): PaginationMetaDTO<PermissionWithRoleDTO> {
        return permissionDbSource.paginate(
            filter = filter,
            mapper = { it.toPermissionWithRelationsDTOList() }
        )
    }
}
```

### 6. Регистрация UseCase в DI
**Файл:** `src/main/kotlin/core/di/koin/usecase/permission/PermissionDiModule.kt`

```kotlin
package kz.idl.core.di.koin.usecase.permission

import kz.idl.domain.use_case.permission.command.PermissionBulkCreateUseCase
import kz.idl.domain.use_case.permission.command.PermissionBulkDeleteUseCase
import kz.idl.domain.use_case.permission.command.PermissionBulkRestoreUseCase
import kz.idl.domain.use_case.permission.command.PermissionBulkUpdateUseCase
import kz.idl.domain.use_case.permission.command.PermissionCreateUseCase
import kz.idl.domain.use_case.permission.command.PermissionDeleteByIdUseCase
import kz.idl.domain.use_case.permission.command.PermissionRestoreUseCase
import kz.idl.domain.use_case.permission.command.PermissionUpdateUseCase
import kz.idl.domain.use_case.permission.query.PermissionGetAllUseCase
import kz.idl.domain.use_case.permission.query.PermissionGetByIdUseCase
import kz.idl.domain.use_case.permission.query.PermissionPaginationUseCase
import org.koin.core.module.Module

fun Module.permissionUseCaseDiModule() {
    factory { PermissionCreateUseCase(get(), get()) }
    factory { PermissionUpdateUseCase(get(), get()) }
    factory { PermissionDeleteByIdUseCase(get()) }
    factory { PermissionRestoreUseCase(get()) }
    factory { PermissionPaginationUseCase(get()) }
    factory { PermissionGetByIdUseCase(get()) }
    factory { PermissionGetAllUseCase(get()) }
    factory { PermissionBulkCreateUseCase(get(), get()) }
    factory { PermissionBulkUpdateUseCase(get(), get()) }
    factory { PermissionBulkRestoreUseCase(get()) }
    factory { PermissionBulkDeleteUseCase(get()) }
}
```

Обновить `src/main/kotlin/core/di/koin/KoinModule.kt`:
```kotlin
import kz.idl.core.di.koin.usecase.permission.permissionUseCaseDiModule

fun Application.appKoinModule(environment: ApplicationEnvironment) {
    install(Koin) {
        slf4jLogger()
        modules(
            configModule(environment),
            databaseModule,
            validationModule,
            dbSourceDiModule,
            commonUseCaseDiModule,
            roleUseCaseDiModule, // Добавить если нет
            permissionUseCaseDiModule,
        )
    }
}
```

### 7. Контроллер
**Файл:** `src/main/kotlin/presentation/controller/permission/PermissionController.kt`

Аналогично RoleController с заменой:
- Role → Permission
- RoleDTO → PermissionDTO
- RoleWithPermissionsDTO → PermissionWithRoleDTO
- RoleCDTO → PermissionCDTO
- RoleUDTO → PermissionUDTO
- RoleFilter → PermissionFilter
- RoleQueryParameter → PermissionQueryParameter
- UseCase → соответствующие Permission UseCase
- API_ROLES → API_PERMISSIONS
- ROLE_TAG → PERMISSION_TAG

### 8. Регистрация в Routing
**Файл:** `src/main/kotlin/Routing.kt` (обновить)

```kotlin
import kz.idl.presentation.controller.permission.PermissionController

fun Application.configureRouting() {
    routing {
        SwaggerController().register(this, "swagger")
        RoleController().register(this, ApiRouteConstrained.API_ROLES)
        PermissionController().register(this, ApiRouteConstrained.API_PERMISSIONS) // Добавить
        HomeController().register(this, "")
    }
}
```

## Дополнительные требования

### Обновить PermissionFilter
Добавить вспомогательные методы:
```kotlin
companion object {
    fun byValue(value: String): PermissionFilter =
        PermissionFilter(value = value)

    fun byValueAndExcludeId(value: String, excludeId: Long): PermissionFilter =
        PermissionFilter(value = value, ids = listOf(excludeId))
}
```

### Обновить PermissionQueryParameter
Проверить наследование от BaseQueryParameter<PermissionTable, PermissionFilter>

---

# RolePermission Implementation Command

## Структура RolePermission

### Таблица БД (RolePermissionTable)
```kotlin
object RolePermissionTable : BasicLongTable(TableNameSharedConstraints.ROLE_PERMISSIONS_TABLE_NAME) {
    val roleId = reference("role_id", RoleTable, onDelete = ReferenceOption.CASCADE, onUpdate = ReferenceOption.CASCADE)
    val permissionId = reference("permission_id", PermissionTable, onDelete = ReferenceOption.CASCADE, onUpdate = ReferenceOption.CASCADE)
    init {
        index(false,roleId)
        index(false,permissionId)
        uniqueIndex(permissionId,roleId)  // Уникальная пара!
    }
}
```

### Особенности RolePermission:
- **Связующая таблица** между Role и Permission
- **Без Soft Delete** (наследует BasicLongTable, не SoftDeleteAtTable)
- **Уникальная пара** (permissionId, roleId) — нельзя дублировать связь
- **CASCADE удаление** — при удалении роли/разрешения связи удаляются автоматически
- **Не нужны**: Update, Restore (только Create, Delete, BulkCreate, BulkDelete)

### DTO (уже созданы)
- `RolePermissionDTO` - базовый DTO (id, roleId, permissionId)
- `RolePermissionWithRelationDTO` - DTO с вложенными Role и Permission
- `RolePermissionCDTO` - DTO для создания (roleId, permissionId)

### Маппер (уже создан)
- `RolePermissionMapper.kt` - содержит функции:
  - `toRolePermissionDTO()` - маппинг ResultRow в RolePermissionDTO
  - `toRolePermissionWithRelation()` - маппинг с вложенными сущностями

### Фильтры (нужно создать)
- `RolePermissionFilter.kt` - фильтр с полями:
  - `roleId` - фильтр по ID роли
  - `permissionId` - фильтр по ID разрешения
  - `roleIds` - список ID ролей
  - `permissionIds` - список ID разрешений
  - наследует BasePaginationFilter
- `RolePermissionQueryParameter.kt` - парсер параметров запроса

## План реализации

### 1. DbSource (интерфейс)
**Файл:** `src/main/kotlin/domain/source/db/role_permission/RolePermissionDbSource.kt`

```kotlin
package kz.idl.domain.source.db.role_permission

import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.source.db.BaseDbDatasource

interface RolePermissionDbSource : BaseDbDatasource<RolePermissionTable> {}
```

### 2. DbSourceImpl (реализация)
**Файл:** `src/main/kotlin/infrastructure/source/db/role_permission/RolePermissionDbSourceImpl.kt`

```kotlin
package kz.idl.infrastructure.source.db.role_permission

import kz.idl.core.db.table.permission.PermissionTable
import kz.idl.core.db.table.role.RoleTable
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.infrastructure.source.db.BaseDbDatasourceImpl
import org.jetbrains.exposed.v1.jdbc.Query
import org.jetbrains.exposed.v1.jdbc.leftJoin
import org.jetbrains.exposed.v1.jdbc.selectAll

class RolePermissionDbSourceImpl(table: RolePermissionTable) : BaseDbDatasourceImpl<RolePermissionTable>(table), RolePermissionDbSource {

    override fun baseJoinQuery(): Query {
        return table.leftJoin(RoleTable)
            .leftJoin(PermissionTable)
            .selectAll()
    }
}
```

### 3. Фильтры
**Файл:** `src/main/kotlin/infrastructure/filter/role_permission/RolePermissionFilter.kt`

```kotlin
package kz.idl.infrastructure.filter.role_permission

import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.filter.BasePaginationFilter
import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList

open class RolePermissionFilter(
    table: RolePermissionTable = RolePermissionTable,
    override val orderBy: String = "id",
    override val orderDirection: String = "desc",
    override val includeJoin: Boolean = false,
    override val showDeleted: Boolean? = null,
    override val useCached: Boolean = false,
    override val search: String? = null,
    // Pagination
    override val perPage: Int = 20,
    override val page: Int = 1,
    // Role & Permission filters
    val roleId: Long? = null,
    val permissionId: Long? = null,
    val roleIds: List<Long>? = null,
    val permissionIds: List<Long>? = null,
) : BasePaginationFilter<RolePermissionTable>(table) {

    override fun getSearchColumns(): List<Column<*>> = emptyList()

    override fun applyFilters(): Op<Boolean>? {
        val conditions = mutableListOf<Op<Boolean>>()

        roleId?.let { conditions.add(table.roleId eq it) }
        permissionId?.let { conditions.add(table.permissionId eq it) }
        roleIds?.let { conditions.add(table.roleId.inList(it)) }
        permissionIds?.let { conditions.add(table.permissionId.inList(it)) }

        return conditions.reduceOrNull { acc, op -> acc and op }
    }

    companion object {
        fun byRole(roleId: Long): RolePermissionFilter =
            RolePermissionFilter(roleId = roleId)

        fun byPermission(permissionId: Long): RolePermissionFilter =
            RolePermissionFilter(permissionId = permissionId)

        fun byRoleAndPermission(roleId: Long, permissionId: Long): RolePermissionFilter =
            RolePermissionFilter(roleId = roleId, permissionId = permissionId)
    }
}
```

**Файл:** `src/main/kotlin/infrastructure/filter/role_permission/RolePermissionQueryParameter.kt`

```kotlin
package kz.idl.infrastructure.filter.role_permission

import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.filter.BaseQueryParameter
import kotlin.reflect.KClass

class RolePermissionQueryParameter(filter: KClass<RolePermissionFilter> = RolePermissionFilter::class) :
    BaseQueryParameter<RolePermissionTable, RolePermissionFilter>(filter) {
}
```

### 4. Регистрация в DI Module
**Файл:** `src/main/kotlin/core/di/koin/DbSourceDiModule.kt` (обновить)

Добавить в модуль:
```kotlin
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.infrastructure.source.db.role_permission.RolePermissionDbSourceImpl

val dbSourceDiModule = module {
    single<RoleDbSource> { RoleDbSourceImpl(RoleTable) }
    single<PermissionDbSource> { PermissionDbSourceImpl(PermissionTable) }
    single<RolePermissionDbSource> { RolePermissionDbSourceImpl(RolePermissionTable) }
}
```

### 5. UseCase - Command

#### 5.1 Create
**Файл:** `src/main/kotlin/domain/use_case/role_permission/command/RolePermissionCreateUseCase.kt`

```kotlin
package kz.idl.domain.use_case.role_permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.failures.ApiInternalException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.role_permission.RolePermissionCDTO
import kz.idl.domain.dto.role_permission.RolePermissionDTO
import kz.idl.domain.mapper.role_permission.toRolePermissionDTO
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role_permission.RolePermissionFilter

class RolePermissionCreateUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(dto: RolePermissionCDTO): RolePermissionDTO = tx(
        before = {
            validateDTO(validator, dto)
        }
    ) {
        // Проверка на дубликат (уже существует связь)
        val existing = rolePermissionDbSource.countWithFilter(
            filter = RolePermissionFilter.byRoleAndPermission(dto.roleId, dto.permissionId)
        )
        if (existing > 0) {
            throw ApiBadRequestException(messageKey = SharedLocalizedKeys.ValidationValueExistMessage)
        }

        rolePermissionDbSource.create(
            insertBlock = dto.createEntity(RolePermissionTable),
            mapper = { it.toRolePermissionDTO() }
        ) ?: throw ApiInternalException()
    }
}
```

#### 5.2 Delete
**Файл:** `src/main/kotlin/domain/use_case/role_permission/command/RolePermissionDeleteByIdUseCase.kt`

```kotlin
package kz.idl.domain.use_case.role_permission.command

import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class RolePermissionDeleteByIdUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(id: Long): Boolean = tx {
        rolePermissionDbSource.delete(id, hardDelete = true)  // Всегда hardDelete
    }
}
```

#### 5.3 BulkCreate
**Файл:** `src/main/kotlin/domain/use_case/role_permission/command/RolePermissionBulkCreateUseCase.kt`

```kotlin
package kz.idl.domain.use_case.role_permission.command

import jakarta.validation.Validator
import kz.idl.core.db.table.role_permission.RolePermissionTable
import kz.idl.core.failures.ApiBadRequestException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.applyMap
import kz.idl.domain.dto.role_permission.RolePermissionCDTO
import kz.idl.domain.dto.role_permission.RolePermissionDTO
import kz.idl.domain.mapper.role_permission.toRolePermissionDTO
import kz.idl.domain.source.db.eachRow
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role_permission.RolePermissionFilter

class RolePermissionBulkCreateUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource,
    private val validator: Validator
) : UseCaseTransaction() {
    operator suspend fun invoke(dtoList: List<RolePermissionCDTO>): List<RolePermissionDTO> = tx(
        before = {
            if (dtoList.isEmpty()) {
                throw ApiBadRequestException()
            }
            dtoList.forEach { validateDTO(validator, it) }
        }
    ) {
        // Проверка на дубликаты
        val existing = rolePermissionDbSource.findAllWithFilter(
            filter = RolePermissionFilter(
                roleIds = dtoList.map { it.roleId },
                permissionIds = dtoList.map { it.permissionId }
            ),
            mapper = eachRow { it.toRolePermissionDTO() }
        )

        val existingPairs = existing.map { it.roleId to it.permissionId }.toSet()

        // Фильтруем дубликаты
        val uniqueDtos = dtoList.filterNot { dto ->
            dto.roleId to dto.permissionId in existingPairs
        }

        // Проверяем на дубликаты внутри входного списка
        val inputPairs = mutableSetOf<Pair<Long, Long>>()
        val finalDtos = uniqueDtos.filter { dto ->
            val pair = dto.roleId to dto.permissionId
            if (pair in inputPairs) {
                false
            } else {
                inputPairs.add(pair)
                true
            }
        }

        if (finalDtos.isEmpty) {
            throw ApiBadRequestException(
                messageKey = SharedLocalizedKeys.ValidationValueExistMessage
            )
        }

        rolePermissionDbSource.bulkCreate(
            items = finalDtos,
            insertBlock = { dto -> applyMap(dto.bindMap(RolePermissionTable)) },
            mapper = { it.toRolePermissionDTO() }
        )
    }
}
```

#### 5.4 BulkDelete
**Файл:** `src/main/kotlin/domain/use_case/role_permission/command/RolePermissionBulkDeleteUseCase.kt`

```kotlin
package kz.idl.domain.use_case.role_permission.command

import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class RolePermissionBulkDeleteUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(ids: List<Long>): Int = tx {
        rolePermissionDbSource.bulkDelete(ids, hardDelete = true)  // Всегда hardDelete
    }
}
```

### 6. UseCase - Query

#### 6.1 GetById
**Файл:** `src/main/kotlin/domain/use_case/role_permission/query/RolePermissionGetByIdUseCase.kt`

```kotlin
package kz.idl.domain.use_case.role_permission.query

import kz.idl.core.failures.ApiNotFoundException
import kz.idl.core.shared.constrained.SharedLocalizedKeys
import kz.idl.domain.dto.role_permission.RolePermissionWithRelationDTO
import kz.idl.domain.mapper.role_permission.toRolePermissionWithRelation
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction

class RolePermissionGetByIdUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(id: Long, includeJoin: Boolean? = false): RolePermissionWithRelationDTO = tx {
        rolePermissionDbSource.findByLongId(
            id = id,
            includeJoin = includeJoin,
            showDeleted = null,
            mapper = { it.firstOrNull()?.let { row -> listOf(row.toRolePermissionWithRelation()) } ?: emptyList() }
        ) ?: throw ApiNotFoundException(SharedLocalizedKeys.ErrorNotFoundMessage)
    }
}
```

#### 6.2 GetAll
**Файл:** `src/main/kotlin/domain/use_case/role_permission/query/RolePermissionGetAllUseCase.kt`

```kotlin
package kz.idl.domain.use_case.role_permission.query

import kz.idl.domain.dto.role_permission.RolePermissionWithRelationDTO
import kz.idl.domain.mapper.role_permission.toRolePermissionWithRelation
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role_permission.RolePermissionFilter

class RolePermissionGetAllUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(filter: RolePermissionFilter): List<RolePermissionWithRelationDTO> = tx {
        rolePermissionDbSource.findAllWithFilter(
            filter = filter,
            mapper = { it.map { row -> row.toRolePermissionWithRelation() } }
        )
    }
}
```

#### 6.3 Paginate
**Файл:** `src/main/kotlin/domain/use_case/role_permission/query/RolePermissionPaginationUseCase.kt`

```kotlin
package kz.idl.domain.use_case.role_permission.query

import kz.idl.domain.dto.PaginationMetaDTO
import kz.idl.domain.dto.role_permission.RolePermissionWithRelationDTO
import kz.idl.domain.mapper.role_permission.toRolePermissionWithRelation
import kz.idl.domain.source.db.role_permission.RolePermissionDbSource
import kz.idl.domain.use_case.base.UseCaseTransaction
import kz.idl.infrastructure.filter.role_permission.RolePermissionFilter

class RolePermissionPaginationUseCase(
    private val rolePermissionDbSource: RolePermissionDbSource
) : UseCaseTransaction() {
    operator suspend fun invoke(filter: RolePermissionFilter): PaginationMetaDTO<RolePermissionWithRelationDTO> = tx {
        rolePermissionDbSource.paginate(
            filter = filter,
            mapper = { it.map { row -> row.toRolePermissionWithRelation() } }
        )
    }
}
```

### 7. Регистрация UseCase в DI
**Файл:** `src/main/kotlin/core/di/koin/usecase/role_permission/RolePermissionDiModule.kt`

```kotlin
package kz.idl.core.di.koin.usecase.role_permission

import kz.idl.domain.use_case.role_permission.command.RoleBulkCreateUseCase
import kz.idl.domain.use_case.role_permission.command.RoleBulkDeleteUseCase
import kz.idl.domain.use_case.role_permission.command.RoleCreateUseCase
import kz.idl.domain.use_case.role_permission.command.RoleDeleteByIdUseCase
import kz.idl.domain.use_case.role_permission.query.RoleGetAllUseCase
import kz.idl.domain.use_case.role_permission.query.RoleGetByIdUseCase
import kz.idl.domain.use_case.role_permission.query.RolePaginationUseCase
import org.koin.core.module.Module

fun Module.rolePermissionUseCaseDiModule() {
    factory { RolePermissionCreateUseCase(get(), get()) }
    factory { RolePermissionDeleteByIdUseCase(get()) }
    factory { RolePermissionPaginationUseCase(get()) }
    factory { RolePermissionGetByIdUseCase(get()) }
    factory { RolePermissionGetAllUseCase(get()) }
    factory { RolePermissionBulkCreateUseCase(get(), get()) }
    factory { RolePermissionBulkDeleteUseCase(get()) }
}
```

Обновить `src/main/kotlin/core/di/koin/KoinModule.kt`:
```kotlin
import kz.idl.core.di.koin.usecase.role_permission.rolePermissionUseCaseDiModule

fun Application.appKoinModule(environment: ApplicationEnvironment) {
    install(Koin) {
        slf4jLogger()
        modules(
            configModule(environment),
            databaseModule,
            validationModule,
            dbSourceDiModule,
            commonUseCaseDiModule,
        ) {
            roleUseCaseDiModule()
            permissionUseCaseDiModule()
            rolePermissionUseCaseDiModule()
        }
    }
}
```

### 8. Контроллер
**Файл:** `src/main/kotlin/presentation/controller/role_permission/RolePermissionController.kt`

Аналогично RoleController/PermissionController с заменой:
- Role → RolePermission
- RoleDTO → RolePermissionDTO
- RoleWithPermissionsDTO → RolePermissionWithRelationDTO
- RoleCDTO → RolePermissionCDTO
- RoleFilter → RolePermissionFilter
- RoleQueryParameter → RolePermissionQueryParameter
- UseCase → соответствующие RolePermission UseCase
- API_ROLES → API_ROLE_PERMISSIONS
- ROLE_TAG → ROLE_PERMISSION_TAG

**Эндпоинты:**
- `GET /api/role-permissions/paginate` — пагинация
- `GET /api/role-permissions/get/{id}` — получить по ID
- `GET /api/role-permissions/all` — получить все
- `POST /api/role-permissions/create` — создать связь
- `DELETE /api/role-permissions/delete/{id}` — удалить связь
- `POST /api/role-permissions/bulk/create` — массовое создание связей
- `DELETE /api/role-permissions/bulk/delete` — массовое удаление связей

**Отсутствуют:** Update, Restore (для связующей таблицы не нужны)

### 9. Регистрация в Routing
**Файл:** `src/main/kotlin/Routing.kt` (обновить)

```kotlin
import kz.idl.presentation.controller.role_permission.RolePermissionController

fun Application.configureRouting() {
    routing {
        SwaggerController().register(this, "swagger")
        RoleController().register(this, ApiRouteConstrained.API_ROLES)
        PermissionController().register(this, ApiRouteConstrained.API_PERMISSIONS)
        RolePermissionController().register(this, ApiRouteConstrained.API_ROLE_PERMISSIONS)
        HomeController().register(this, "")
    }
}
```

## Дополнительные требования

### Добавить в SharedLocalizedKeys
```kotlin
const val ValidationValueExistMessage: String = "validation.value_exist"
```

### RolePermissionCDTO не нужен resolvedValue
Поскольку value генерируется из titleRu, здесь мы просто связываем roleId и permissionId.

---

## ✅ Статус RolePermission: ЗАВЕРШЕНО

Все файлы созданы, проект успешно собран.

### Созданные файлы:

**DbSource:**
- `src/main/kotlin/domain/source/db/role_permission/RolePermissionDbSource.kt` — интерфейс
- `src/main/kotlin/infrastructure/source/db/role_permission/RolePermissionDbSourceImpl.kt` — реализация с JOIN

**Фильтры:**
- `src/main/kotlin/infrastructure/filter/role_permission/RolePermissionFilter.kt` — фильтр с полями roleId, permissionId, roleIds, permissionIds
- `src/main/kotlin/infrastructure/filter/role_permission/RolePermissionQueryParameter.kt` — парсер параметров

**UseCase - Command:**
- `RolePermissionCreateUseCase.kt` — создание с проверкой на дубликаты
- `RolePermissionDeleteByIdUseCase.kt` — удаление (всегда hardDelete)
- `RolePermissionBulkCreateUseCase.kt` — массовое создание с проверкой на дубликаты
- `RolePermissionBulkDeleteUseCase.kt` — массовое удаление

**UseCase - Query:**
- `RolePermissionGetByIdUseCase.kt` — получение по ID
- `RolePermissionGetAllUseCase.kt` — получение всех
- `RolePermissionPaginationUseCase.kt` — пагинация

**DI:**
- `src/main/kotlin/core/di/koin/usecase/role_permission/RolePermissionDiModule.kt` — модуль DI
- `DbSourceDiModule.kt` — обновлен (добавлен RolePermissionDbSource)
- `KoinModule.kt` — обновлен (добавлен rolePermissionUseCaseDiModule)
- `RequestConfiguration.kt` — добавлена функция `toMassDeleteQuery()`

**Контроллер:**
- `src/main/kotlin/presentation/controller/role_permission/RolePermissionController.kt` — полный REST API
- `Routing.kt` — обновлен (добавлен RolePermissionController)

### API Эндпоинты:
- `GET /api/role-permissions/paginate` — пагинация
- `GET /api/role-permissions/get/{id}` — получить по ID
- `GET /api/role-permissions/all` — получить все
- `POST /api/role-permissions/create` — создать связь
- `DELETE /api/role-permissions/delete/{id}` — удалить связь
- `POST /api/role-permissions/bulk/create` — массовое создание связей
- `DELETE /api/role-permissions/bulk/delete` — массовое удаление связей

**Отсутствуют:** Update, Restore (для связующей таблицы не нужны)
