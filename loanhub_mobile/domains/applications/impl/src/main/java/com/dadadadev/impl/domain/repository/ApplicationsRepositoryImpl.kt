package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.ApplicationsLocalSource
import com.dadadadev.api.data.source.ApplicationsRemoteSource
import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.export.ExportFormat
import com.dadadadev.api.domain.export.ImportFormat
import com.dadadadev.api.domain.export.ImportResult
import com.dadadadev.api.domain.export.ImportWarning
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.Contacts
import com.dadadadev.api.domain.model.common.Documents
import com.dadadadev.api.domain.model.common.Passport
import com.dadadadev.api.domain.model.common.PersonName
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.model.payload.AutoLoanPayload
import com.dadadadev.api.domain.model.payload.auto.VehicleInfo
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.model.payload.CreditCardPayload
import com.dadadadev.api.domain.model.payload.LeasingPayload
import com.dadadadev.api.domain.model.payload.MortgagePayload
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.api.mappers.ApplicationToSummaryMapper
import com.dadadadev.api.ui.ApplicationFilter
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.fold
import com.dadadadev.common.result.map
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.domain.model.Currency
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.math.BigDecimal
import java.util.Base64

class ApplicationsRepositoryImpl(
    private val localSource: ApplicationsLocalSource,
    private val remoteSource: ApplicationsRemoteSource,
    private val approvalCalculator: ApprovalCalculator,
    private val applicationToSummaryMapper: ApplicationToSummaryMapper
) : ApplicationsRepository {

    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }

    override fun observeAll(filter: ApplicationFilter): Flow<List<ApplicationSummary>> =
        localSource.observeAll().map { list ->
            list
                .filter { matchesFilter(it, filter) }
                .map { applicationToSummaryMapper.toSummary(it, approvalCalculator) }
        }

    override suspend fun getById(id: ApplicationId): AppResult<Application, CustomDomainError> =
        localSource.getById(id)

    override suspend fun createDraft(type: ApplicationType): AppResult<ApplicationId, CustomDomainError> {
        val id = ApplicationId.new()
        val draft = Application(
            id = id,
            type = type,
            status = ApplicationStatus.DRAFT,
            createdAt = Instant.now(),
            payload = emptyPayloadForType(type),
        )

        return localSource.save(draft).fold(
            onSuccess = { AppResult.Success(id) },
            onError = { AppResult.Error(it) },
        )
    }

    override suspend fun updateDraftPayload(id: ApplicationId, payload: ApplicationPayload): AppResult<Unit, CustomDomainError> {
        val existing = localSource.getById(id)
        val app = (existing as? AppResult.Success)?.data ?: return existing as AppResult.Error
        if (app.status != ApplicationStatus.DRAFT) {
            return AppResult.Error(CustomDomainError("Only draft can be updated"))
        }
        val updated = app.copy(
            payload = payload,
        )
        return localSource.save(updated).map { }
    }

    override suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError> {
        return when (val remoteDelete = remoteSource.delete(id)) {
            is AppResult.Error -> remoteDelete
            is AppResult.Success -> localSource.delete(id)
        }
    }

    override suspend fun submit(id: ApplicationId): AppResult<Unit, CustomDomainError> {
        val existing = localSource.getById(id)
        val app = (existing as? AppResult.Success)?.data ?: return existing as AppResult.Error
        val submitted = app.copy(
            status = ApplicationStatus.SUBMITTED,
        )
        localSource.save(submitted)
        return AppResult.Success(Unit)
    }

    override suspend fun syncSubmittedApplications(): AppResult<Unit, CustomDomainError> {
        val remoteResult = remoteSource.listSubmittedSync()
        val remoteItems = (remoteResult as? AppResult.Success)?.data
            ?: return remoteResult as AppResult.Error

        val localItems = localSource.observeAll().first()
        val localById = localItems.associateBy { it.id.raw }
        val remoteById = remoteItems.associateBy { it.id.raw }

        remoteItems.forEach { remote ->
            val local = localById[remote.id.raw]
            if (local == null) {
                val fromServer = Application(
                    id = remote.id,
                    type = remote.type,
                    status = remote.status,
                    createdAt = remote.createdAt,
                    payload = remote.payload,
                )
                localSource.save(fromServer)
                return@forEach
            }

            if (local.status !in setOf(ApplicationStatus.SUBMITTED, ApplicationStatus.APPROVED)) {
                return@forEach
            }

            val mergedStatus = when {
                local.status == ApplicationStatus.APPROVED || remote.status == ApplicationStatus.APPROVED -> ApplicationStatus.APPROVED
                else -> ApplicationStatus.SUBMITTED
            }
            val shouldUpdate = local.status != mergedStatus ||
                local.type != remote.type ||
                local.createdAt != remote.createdAt ||
                local.payload != remote.payload
            if (shouldUpdate) {
                localSource.save(
                    local.copy(
                        type = remote.type,
                        status = mergedStatus,
                        createdAt = remote.createdAt,
                        payload = remote.payload,
                    )
                )
            }
        }

        var firstPushError: CustomDomainError? = null
        localItems
            .asSequence()
            .filter { it.status == ApplicationStatus.SUBMITTED }
            .filter { it.id.raw !in remoteById }
            .forEach { localSubmitted ->
                when (val pushResult = remoteSource.upsertSubmitted(localSubmitted)) {
                    is AppResult.Success -> Unit
                    is AppResult.Error -> if (firstPushError == null) firstPushError = pushResult.error
                }
            }

        return firstPushError?.let { AppResult.Error(it) } ?: AppResult.Success(Unit)
    }

    override suspend fun export(id: ApplicationId, format: ExportFormat): AppResult<ByteArray, CustomDomainError> {
        val appResult = localSource.getById(id)
        val app = (appResult as? AppResult.Success)?.data ?: return appResult as AppResult.Error
        return when (format) {
            ExportFormat.JSON -> AppResult.Success(json.encodeToString(app).toByteArray(Charsets.UTF_8))
            ExportFormat.CSV -> AppResult.Success(exportCsv(app))
        }
    }

    override suspend fun import(bytes: ByteArray, format: ImportFormat): AppResult<ImportResult, CustomDomainError> {
        return when (format) {
            ImportFormat.JSON -> importJson(bytes)
            ImportFormat.CSV -> importCsv(bytes)
        }
    }

    private fun matchesFilter(app: Application, filter: ApplicationFilter): Boolean {
        filter.types?.let { if (app.type !in it) return false }
        filter.statuses?.let { if (app.status !in it) return false }
        filter.query?.takeIf { it.isNotBlank() }?.let { q ->
            val lower = q.lowercase()
            val title = applicationToSummaryMapper.toSummary(app, approvalCalculator).title.lowercase()
            if (lower !in title) return false
        }
        return true
    }

    private fun emptyPayloadForType(type: ApplicationType): ApplicationPayload {
        val emptyApplicant = Applicant(
            name = PersonName("", ""),
            birthDate = null,
            contacts = Contacts(
                phone = "+70000000000",
                email = null,
            ),
            documents = Documents(
                passport = Passport(
                    series = "0000",
                    number = "000000",
                    issuedBy = "",
                    issueDate = LocalDate.now().toString(),
                ),
                inn = null,
                snils = null,
            ),
            registrationAddress = null,
            residenceAddress = null,
        )
        val zeroMoney = Money.of(0L, Currency.RUB)
        return when (type) {
            ApplicationType.CONSUMER_CREDIT -> ConsumerCreditPayload(
                applicant = emptyApplicant,
                monthlyIncome = zeroMoney,
                amount = zeroMoney,
                termMonths = 12,
            )
            ApplicationType.MORTGAGE -> MortgagePayload(
                applicant = emptyApplicant,
                monthlyIncome = zeroMoney,
                amount = zeroMoney,
                termMonths = 120,
                propertyPrice = zeroMoney,
                downPayment = zeroMoney,
            )
            ApplicationType.AUTO_LOAN -> AutoLoanPayload(
                applicant = emptyApplicant,
                monthlyIncome = zeroMoney,
                amount = zeroMoney,
                termMonths = 36,
                vehiclePrice = zeroMoney,
                downPayment = zeroMoney,
                vehicle = VehicleInfo("", ""),
            )
            ApplicationType.CREDIT_CARD -> CreditCardPayload(
                applicant = emptyApplicant,
                monthlyIncome = zeroMoney,
                desiredLimit = zeroMoney,
            )
            ApplicationType.LEASING -> LeasingPayload(
                applicant = emptyApplicant,
                monthlyIncome = zeroMoney,
                leasingSubject = "",
                leasingItemPrice = zeroMoney,
                advancePaymentPercent = BigDecimal.ZERO,
                termMonths = 36,
            )
        }
    }

    private fun exportCsv(app: Application): ByteArray {
        val jsonPayload = json.encodeToString(app).toByteArray(Charsets.UTF_8)
        val encoded = Base64.getEncoder().encodeToString(jsonPayload)
        return "application_base64\n$encoded\n".toByteArray(Charsets.UTF_8)
    }

    private suspend fun importJson(bytes: ByteArray): AppResult<ImportResult, CustomDomainError> {
        return try {
            val text = bytes.decodeToString()
            val decoded = runCatching {
                json.decodeFromString(ListSerializer(Application.serializer()), text)
            }.getOrElse {
                listOf(json.decodeFromString(Application.serializer(), text))
            }
            val ids = mutableListOf<ApplicationId>()
            val warnings = mutableListOf<ImportWarning>()
            for (app in decoded) {
                saveImportedApplication(
                    source = app,
                    ids = ids,
                    warnings = warnings,
                )
            }
            AppResult.Success(ImportResult(importedIds = ids, warnings = warnings))
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Invalid JSON", e))
        }
    }

    private suspend fun importCsv(bytes: ByteArray): AppResult<ImportResult, CustomDomainError> {
        return try {
            val text = bytes.decodeToString()
            val rows = text
                .lineSequence()
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .toList()

            if (rows.isEmpty() || rows.first() != "application_base64") {
                return AppResult.Error(CustomDomainError("Неверный CSV формат"))
            }

            val ids = mutableListOf<ApplicationId>()
            val warnings = mutableListOf<ImportWarning>()
            rows.drop(1).forEachIndexed { index, row ->
                val rowNumber = index + 2
                val decodedJson = runCatching {
                    val decodedBytes = Base64.getDecoder().decode(row)
                    decodedBytes.toString(Charsets.UTF_8)
                }.getOrElse {
                    warnings += ImportWarning(
                        message = "Не удалось декодировать строку CSV",
                        rowNumber = rowNumber,
                    )
                    return@forEachIndexed
                }

                val app = runCatching {
                    json.decodeFromString(Application.serializer(), decodedJson)
                }.getOrElse {
                    warnings += ImportWarning(
                        message = "Некорректный JSON в CSV",
                        rowNumber = rowNumber,
                    )
                    return@forEachIndexed
                }

                saveImportedApplication(
                    source = app,
                    ids = ids,
                    warnings = warnings,
                    rowNumber = rowNumber,
                )
            }

            AppResult.Success(ImportResult(importedIds = ids, warnings = warnings))
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Invalid CSV", e))
        }
    }

    private suspend fun saveImportedApplication(
        source: Application,
        ids: MutableList<ApplicationId>,
        warnings: MutableList<ImportWarning>,
        rowNumber: Int? = null,
    ) {
        val imported = source.copy(
            id = ApplicationId.new(),
            status = ApplicationStatus.IMPORTED,
            createdAt = source.createdAt,
        )
        when (val saveResult = localSource.save(imported)) {
            is AppResult.Success -> ids += imported.id
            is AppResult.Error -> warnings += ImportWarning(
                message = "Не удалось сохранить заявку: ${saveResult.error.message}",
                rowNumber = rowNumber,
            )
        }
    }
}
