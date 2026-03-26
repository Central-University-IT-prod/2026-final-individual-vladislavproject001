package com.dadadadev.impl.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.identity.UserProfilePreset
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.domain.model.Currency
import com.dadadadev.api.domain.model.suggestion.Suggestion
import com.dadadadev.api.domain.usecase.SuggestUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.impl.domain.draft.ApplicationFormDraftInteractor
import com.dadadadev.impl.domain.profile.ApplicationFormProfilePresetInteractor
import com.dadadadev.impl.domain.profile.ProfilePresetSupport
import com.dadadadev.impl.domain.preview.ApplicationFormPreviewInteractor
import com.dadadadev.impl.domain.validation.ApplicationFormValidationInteractor
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.FormDefinition
import com.dadadadev.impl.presentation.form.FormPage
import com.dadadadev.impl.presentation.form.SuggestFieldSpec
import com.dadadadev.impl.presentation.viewmodel.mappers.ApplicationFormPayloadMapper
import com.dadadadev.impl.presentation.viewmodel.mappers.ApplicationFormSuggestionMapper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container
import kotlin.collections.flatMap

class ApplicationFormViewModel(
    private val draftInteractor: ApplicationFormDraftInteractor,
    private val previewInteractor: ApplicationFormPreviewInteractor,
    private val profilePresetInteractor: ApplicationFormProfilePresetInteractor,
    private val validationInteractor: ApplicationFormValidationInteractor,
    private val suggestUseCase: SuggestUseCase,
) : ViewModel(), ContainerHost<ApplicationFormState, ApplicationFormSideEffect> {
    override val container = container<ApplicationFormState, ApplicationFormSideEffect>(ApplicationFormState())

    private var initialized = false
    private var suggestSpecs: Map<FieldKey, SuggestFieldSpec> = emptyMap()
    private val suggestionJobs = mutableMapOf<FieldKey, Job>()
    private var previewRatesToRub: Map<Currency, Double> = emptyMap()

    fun init(
        applicationType: ApplicationType,
        rawDraftId: String? = null,
        prefillConsumerAmountRub: Long? = null,
    ) = intent {
        if (initialized) return@intent
        initialized = true

        val draftLoad = draftInteractor.loadEditableDraft(rawDraftId)
        draftLoad.errorMessage?.let {
            postSideEffect(ApplicationFormSideEffect.ShowSnackbar(it))
        }
        val draft = draftLoad.application
        val effectiveType = draft?.type ?: applicationType
        val pages = FormDefinition.pages(effectiveType)

        suggestSpecs = pages
            .flatMap { it.fields }
            .filterIsInstance<SuggestFieldSpec>()
            .associateBy { it.key }

        val prefill = draft?.let { ApplicationFormPayloadMapper.payloadToFormData(it.payload) }
        val values = prefill?.values.orEmpty().toMutableMap()
        val moneyCurrencies = prefill?.moneyCurrencies.orEmpty().toMutableMap()

        if (
            draft == null &&
            effectiveType == ApplicationType.CONSUMER_CREDIT &&
            (prefillConsumerAmountRub ?: 0L) > 0L
        ) {
            values[FieldKey.CONSUMER_AMOUNT] = prefillConsumerAmountRub.toString()
            if (FieldKey.CONSUMER_AMOUNT !in moneyCurrencies) {
                moneyCurrencies[FieldKey.CONSUMER_AMOUNT] = Currency.RUB
            }
        }

        val base = state.copy(
            applicationType = effectiveType,
            pages = pages,
            values = values,
            moneyCurrencies = moneyCurrencies,
            draftId = draft?.id?.raw,
        )

        val validated = applyValidation(base, showAllVisible = false)
        val savedProfilePresets = profilePresetInteractor.loadSavedPresetsOrDefault()
        val selectedProfilePresetSignature = profilePresetInteractor.resolveSelectedSignature(
            values = validated.values,
            moneyCurrencies = validated.moneyCurrencies,
            presets = savedProfilePresets,
        )
        reduce {
            validated.copy(
                savedProfilePresets = savedProfilePresets,
                selectedProfilePresetSignature = selectedProfilePresetSignature,
            )
        }
    }

    fun onValueChange(key: FieldKey, value: String) = intent {
        val nextTouched = state.touched + key
        val nextValues = state.values + (key to value)
        val selectedProfilePresetSignature = if (key in ProfilePresetSupport.profilePresetFieldKeys) {
            profilePresetInteractor.resolveSelectedSignature(
                values = nextValues,
                moneyCurrencies = state.moneyCurrencies,
                presets = state.savedProfilePresets,
            )
        } else {
            state.selectedProfilePresetSignature
        }
        val nextState = state.copy(
            values = nextValues,
            touched = nextTouched,
            selectedProfilePresetSignature = selectedProfilePresetSignature,
        )
        val validated = applyValidation(nextState, showAllVisible = false)
        reduce { validated }
        requestSuggestionsIfNeeded(key, value)
    }

    fun onProfilePresetSelected(preset: UserProfilePreset) = intent {
        val appliedPreset = profilePresetInteractor.applyPresetToForm(preset)
        val nextValues = state.values + appliedPreset.updates
        val nextState = state.copy(
            values = nextValues,
            touched = state.touched + appliedPreset.updates.keys,
            moneyCurrencies = state.moneyCurrencies + (FieldKey.MONTHLY_INCOME to appliedPreset.monthlyIncomeCurrency),
            selectedProfilePresetSignature = appliedPreset.signature,
        )
        val validated = applyValidation(nextState, showAllVisible = false)
        reduce { validated }
    }

    fun onMoneyCurrencyChange(key: FieldKey, currency: Currency) = intent {
        val nextMoneyCurrencies = state.moneyCurrencies + (key to currency)
        val selectedProfilePresetSignature = if (key == FieldKey.MONTHLY_INCOME) {
            profilePresetInteractor.resolveSelectedSignature(
                values = state.values,
                moneyCurrencies = nextMoneyCurrencies,
                presets = state.savedProfilePresets,
            )
        } else {
            state.selectedProfilePresetSignature
        }
        val nextState = state.copy(
            moneyCurrencies = nextMoneyCurrencies,
            touched = state.touched + key,
            selectedProfilePresetSignature = selectedProfilePresetSignature,
        )
        val validated = applyValidation(nextState, showAllVisible = false)
        reduce { validated }
    }

    fun onSuggestionSelected(key: FieldKey, suggestion: Suggestion) = intent {
        val updates = ApplicationFormSuggestionMapper.buildSuggestionUpdates(key, suggestion)
        val nextTouched = state.touched + updates.keys
        val nextValues = state.values + updates
        val nextState = state.copy(
            values = nextValues,
            touched = nextTouched,
            suggestions = state.suggestions - updates.keys,
        )
        val validated = applyValidation(nextState, showAllVisible = false)
        reduce { validated }
    }

    fun onTogglePreviewConversion() = intent {
        if (!state.isPreviewPage || !state.hasConvertibleCurrency) return@intent
        if (state.isConversionLoading) return@intent

        val nextConvertToRub = !state.convertToRub
        if (nextConvertToRub) {
            val app = buildApplicationForPreview(state)
            if (previewRatesToRub.isEmpty()) {
                val pages = previewInteractor.buildPreviewPages(
                    app = app,
                    ratesToRub = previewRatesToRub,
                    convertToRub = false,
                    showConversionLoading = true,
                )
                reduce {
                    state.copy(
                        convertToRub = true,
                        isConversionLoading = true,
                        previewPages = pages,
                    )
                }
                launchPreviewConversion(app)
                return@intent
            }

            val pages = previewInteractor.buildPreviewPages(
                app = app,
                ratesToRub = previewRatesToRub,
                convertToRub = true,
                showConversionLoading = false,
            )
            reduce { state.copy(convertToRub = true, previewPages = pages) }
            return@intent
        }

        val app = buildApplicationForPreview(state)
        val pages = previewInteractor.buildPreviewPages(
            app = app,
            ratesToRub = previewRatesToRub,
            convertToRub = false,
            showConversionLoading = false,
        )
        reduce { state.copy(convertToRub = false, previewPages = pages) }
    }

    fun onNext() = intent {
        val page = currentPage(state) ?: return@intent
        val nextTouched = state.touched + page.fields.map { it.key }
        val validated = applyValidation(state.copy(touched = nextTouched), showAllVisible = true)

        if (!validated.canGoNext) {
            reduce { validated }
            return@intent
        }

        val withDraft = ensureDraftCreatedIfStarted(validated)
        if (withDraft.draftId == null) {
            reduce { withDraft }
            return@intent
        }

        if (state.pageIndex == state.pages.lastIndex) {
            reduce { withDraft.copy(isLoading = true) }
            val app = buildApplicationForPreview(withDraft)
            val hasConvertibleCurrency = previewInteractor.hasConvertibleCurrency(app.payload)
            val previewPages = previewInteractor.buildPreviewPages(
                app = app,
                ratesToRub = previewRatesToRub,
                convertToRub = false,
                showConversionLoading = hasConvertibleCurrency,
            )
            reduce {
                withDraft.copy(
                    isLoading = false,
                    isPreviewPage = true,
                    previewPages = previewPages,
                    hasConvertibleCurrency = hasConvertibleCurrency,
                    convertToRub = false,
                    isConversionLoading = hasConvertibleCurrency,
                )
            }
            if (hasConvertibleCurrency) {
                launchPreviewConversion(app)
            }
            saveDraftIfPossible(withDraft)
            return@intent
        }

        saveDraftIfPossible(withDraft)

        val nextIndex = withDraft.pageIndex + 1
        val moved = withDraft.copy(pageIndex = nextIndex)
        val movedValidated = applyValidation(moved, showAllVisible = false)
        reduce { movedValidated }
    }

    fun onBack() = intent {
        when {
            state.isPreviewPage -> {
                previewRatesToRub = emptyMap()
                reduce {
                    state.copy(
                        isPreviewPage = false,
                        previewPages = emptyList(),
                        hasConvertibleCurrency = false,
                        convertToRub = false,
                        isConversionLoading = false,
                    )
                }
            }
            state.pageIndex > 0 -> {
                val moved = state.copy(pageIndex = state.pageIndex - 1)
                val validated = applyValidation(moved, showAllVisible = false)
                reduce { validated }
            }
            else -> postSideEffect(ApplicationFormSideEffect.NavigateBack)
        }
    }

    private fun buildApplicationForPreview(snapshot: ApplicationFormState): Application {
        return previewInteractor.buildDraftApplication(
            draftId = snapshot.draftId,
            applicationType = snapshot.applicationType,
            payload = ApplicationFormPayloadMapper.buildPayload(snapshot),
        )
    }

    fun onSubmit() = intent {
        val page = currentPage(state) ?: return@intent
        val nextTouched = state.touched + page.fields.map { it.key }
        val validated = applyValidation(state.copy(touched = nextTouched), showAllVisible = true)
        if (!validated.canGoNext) {
            reduce { validated }
            return@intent
        }

        val payload = ApplicationFormPayloadMapper.buildPayload(validated)
        val errorMap = validationInteractor.validateEntirePayload(
            payload = payload,
            pages = validated.pages,
        )
        if (errorMap.isNotEmpty()) {
            val targetIndex = validationInteractor.resolveTargetPageIndex(
                errors = errorMap,
                pages = validated.pages,
                fallbackIndex = validated.pageIndex,
            )
            if (targetIndex != null) {
                val targetTouched = validated.touched + validated.pages[targetIndex].fields.map { it.key }
                val targetState = validated.copy(pageIndex = targetIndex, touched = targetTouched)
                val targetValidated = applyValidation(targetState, showAllVisible = false)
                reduce { targetValidated }
                return@intent
            }
        }

        val draftId = validated.draftId ?: run {
            postSideEffect(ApplicationFormSideEffect.ShowSnackbar("Не найден черновик"))
            return@intent
        }

        reduce { state.copy(isLoading = true) }
        val updateResult = draftInteractor.saveDraft(draftId, payload)
        if (updateResult is AppResult.Error) {
            reduce { state.copy(isLoading = false) }
            postSideEffect(ApplicationFormSideEffect.ShowSnackbar("Не удалось сохранить черновик"))
            return@intent
        }

        val submitResult = draftInteractor.submitDraft(draftId)
        reduce { state.copy(isLoading = false) }
        if (submitResult is AppResult.Error) {
            postSideEffect(ApplicationFormSideEffect.ShowSnackbar("Не удалось отправить заявку"))
        } else {
            saveProfilePresetIfNeeded(validated)
            postSideEffect(ApplicationFormSideEffect.NavigateSuccess(draftId))
        }
    }

    private fun saveDraftIfPossible(snapshot: ApplicationFormState) {
        val draftId = snapshot.draftId ?: return
        viewModelScope.launch {
            val payload = ApplicationFormPayloadMapper.buildPayload(snapshot)
            val result = draftInteractor.saveDraft(draftId, payload)
            if (result is AppResult.Error) {
                intent { postSideEffect(ApplicationFormSideEffect.ShowSnackbar("Не удалось сохранить черновик")) }
            }
        }
    }

    private suspend fun ensureDraftCreatedIfStarted(snapshot: ApplicationFormState): ApplicationFormState {
        val creation = draftInteractor.ensureDraftId(
            currentDraftId = snapshot.draftId,
            hasAnyInput = snapshot.values.values.any { it.isNotBlank() },
            applicationType = snapshot.applicationType,
        )
        creation.errorMessage?.let { message ->
            intent { postSideEffect(ApplicationFormSideEffect.ShowSnackbar(message)) }
        }
        return if (creation.draftId == null) snapshot else snapshot.copy(draftId = creation.draftId)
    }

    private fun requestSuggestionsIfNeeded(key: FieldKey, rawQuery: String) {
        val spec = suggestSpecs[key] ?: return
        val query = rawQuery.trim()

        if (query.length < spec.minQuery) {
            intent { reduce { state.copy(suggestions = state.suggestions - key) } }
            return
        }

        suggestionJobs[key]?.cancel()
        suggestionJobs[key] = viewModelScope.launch {
            delay(SUGGESTION_DEBOUNCE_MS)
            val result = suggestUseCase(spec.suggestField, query)
            intent {
                when (result) {
                    is AppResult.Success -> reduce {
                        state.copy(suggestions = state.suggestions + (key to result.data))
                    }
                    is AppResult.Error -> {
                        reduce { state.copy(suggestions = state.suggestions - key) }
                        postSideEffect(ApplicationFormSideEffect.ShowSnackbar("Не удалось получить подсказки"))
                    }
                }
            }
        }
    }

    private suspend fun applyValidation(snapshot: ApplicationFormState, showAllVisible: Boolean): ApplicationFormState {
        val validation = validationInteractor.validateCurrentStep(
            payload = ApplicationFormPayloadMapper.buildPayload(snapshot),
            pages = snapshot.pages,
            pageIndex = snapshot.pageIndex,
            touched = snapshot.touched,
            showAllVisible = showAllVisible,
        )
        return snapshot.copy(
            errors = validation.visibleErrors,
            canGoNext = validation.canGoNext,
            canSubmit = validation.canSubmit,
        )
    }

    private fun currentPage(applicationFormState: ApplicationFormState): FormPage? =
        applicationFormState.pages.getOrNull(applicationFormState.pageIndex)

    private fun launchPreviewConversion(app: Application) {
        viewModelScope.launch {
            val rates = previewInteractor.loadRatesToRub(app.payload)
            intent {
                if (!state.isPreviewPage) return@intent

                if (rates.isEmpty()) {
                    reduce { state.copy(isConversionLoading = false, convertToRub = false) }
                    postSideEffect(ApplicationFormSideEffect.ShowSnackbar("Не удалось загрузить курсы валют"))
                    return@intent
                }

                previewRatesToRub = rates
                val pages = previewInteractor.buildPreviewPages(
                    app = app,
                    ratesToRub = rates,
                    convertToRub = true,
                    showConversionLoading = false,
                )
                reduce {
                    state.copy(
                        previewPages = pages,
                        convertToRub = true,
                        isConversionLoading = false,
                    )
                }
            }
        }
    }

    private suspend fun saveProfilePresetIfNeeded(snapshot: ApplicationFormState) {
        val saveResult = profilePresetInteractor.saveProfilePresetIfNeeded(
            selectedSignature = snapshot.selectedProfilePresetSignature,
            values = snapshot.values,
            moneyCurrencies = snapshot.moneyCurrencies,
            currentPresets = snapshot.savedProfilePresets,
        )
        saveResult.refreshedPresets?.let { refreshed ->
            intent { reduce { state.copy(savedProfilePresets = refreshed) } }
        }
        saveResult.errorMessage?.let { message ->
            intent { postSideEffect(ApplicationFormSideEffect.ShowSnackbar(message)) }
        }
    }

    private companion object {
        const val SUGGESTION_DEBOUNCE_MS = 350L
    }
}
