package com.dadadadev.baselineprofile

import android.os.SystemClock
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiObject2
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * This test class generates a basic startup baseline profile for the target package.
 *
 * We recommend you start with this but add important user flows to the profile to improve their performance.
 * Refer to the [baseline profile documentation](https://d.android.com/topic/performance/baselineprofiles)
 * for more information.
 *
 * You can run the generator with the "Generate Baseline Profile" run configuration in Android Studio or
 * the equivalent `generateBaselineProfile` gradle task:
 * ```
 * ./gradlew :app:generateReleaseBaselineProfile
 * ```
 * The run configuration runs the Gradle task and applies filtering to run only the generators.
 *
 * Check [documentation](https://d.android.com/topic/performance/benchmarking/macrobenchmark-instrumentation-args)
 * for more information about available instrumentation arguments.
 *
 * After you run the generator, you can verify the improvements running the [StartupBenchmarks] benchmark.
 *
 * When using this class to generate a baseline profile, only API 33+ or rooted API 28+ are supported.
 *
 * The minimum required version of androidx.benchmark to generate a baseline profile is 1.2.0.
 **/
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() {
        val targetAppId = InstrumentationRegistry.getArguments().getString("targetAppId")
            ?: throw Exception("targetAppId not passed as instrumentation runner arg")

        rule.collect(
            packageName = targetAppId,
            maxIterations = 1,
            stableIterations = 1,
            includeInStartupProfile = true
        ) {
            pressHome()
            startActivityAndWait()
            dismissPermissionDialogIfPresent()

            openCreateCreditScreen()
            selectConsumerCreditProduct()

            fillField(label = "ФИО", value = "Иванов Иван Иванович")
            fillField(label = "ИНН", value = "1234567890")
            fillField(label = "СНИЛС", value = "12345678900")
            clickByText("Далее")

            waitForText("Паспорт")
            fillField(label = "Серия и номер паспорта", value = "1234567890")
            fillField(label = "Кем выдан", value = "ОВД Центрального района")
            fillField(label = "Дата выдачи", value = "01012020")
            fillField(label = "Код подразделения", value = "770001")
            clickByText("Далее")

            waitForText("Контакты")
            fillField(label = "Email", value = "user@example.com")
            fillField(label = "Номер мобильного телефона", value = "79991234567")
            clickByText("Далее")

            waitForText("Адрес")
            fillField(
                label = "Адрес постоянной регистрации",
                value = "г Москва, ул Тверская, д 1"
            )
            clickByText("Далее")

            waitForText("Работа и доход")
            fillField(label = "Название организации", value = "ООО Ромашка")
            fillField(label = "ИНН работодателя", value = "1234567890")
            fillField(label = "Ежемесячный доход", value = "120000")
            clickByText("Далее")

            waitForAny(
                selectors = listOf(
                    By.text("Параметры кредита"),
                    By.textContains("Параметры"),
                    By.textContains("Сумма кредита"),
                    By.text("Желаемая сумма кредита")
                ),
                timeoutMs = 12_000
            )
            fillField(label = "Желаемая сумма кредита", value = "500000")
            fillField(label = "Срок (мес.)", value = "24")
            clickByText("Далее")

            waitForText("Предпросмотр")
            clickByText("Отправить")
            waitForAny(
                selectors = listOf(
                    By.text("Просмотр заявки"),
                    By.textContains("Не удалось отправить заявку"),
                    By.text("Отправить")
                ),
                timeoutMs = 12_000
            )
        }
    }

    private fun MacrobenchmarkScope.dismissPermissionDialogIfPresent() {
        waitForAny(
            selectors = listOf(
                By.text("Разрешить"),
                By.text("Разрешить только при использовании приложения"),
                By.text("Не разрешать"),
                By.text("Allow"),
                By.text("Don't allow")
            ),
            timeoutMs = 2_000
        )?.click()
    }

    private fun MacrobenchmarkScope.clickByText(text: String) {
        clickFirst(
            selectors = listOf(By.text(text), By.textContains(text)),
            label = text
        )
    }

    private fun MacrobenchmarkScope.fillField(label: String, value: String) {
        val labelNode = waitForVisibleWithScroll(label)
            ?: error("Field '$label' not found")
        labelNode.click()
        device.waitForIdle()

        val input = waitForAny(
            selectors = listOf(
                By.focused(true),
                By.clazz("android.widget.EditText")
            ),
            timeoutMs = 2_500
        ) ?: error("Input for '$label' not found")

        input.text = value
        device.waitForIdle()
        stabilizeAfterInput()
    }

    private fun MacrobenchmarkScope.waitForText(text: String): UiObject2 {
        return waitForAny(
            selectors = listOf(By.text(text), By.textContains(text)),
            timeoutMs = 10_000
        ) ?: error("Text '$text' not found")
    }

    private fun MacrobenchmarkScope.openCreateCreditScreen() {
        if (isCreateCreditScreenVisible()) return

        repeat(6) { attempt ->
            if (tryOpenCreateCreditEntry() && waitForCreateCreditScreen()) return

            device.swipe(
                device.displayWidth / 2,
                (device.displayHeight * 0.30f).toInt(),
                device.displayWidth / 2,
                (device.displayHeight * 0.82f).toInt(),
                18
            )
            device.waitForIdle()
            if (tryOpenCreateCreditEntry() && waitForCreateCreditScreen()) return

            // Return to app root and retry.
            if (attempt < 5) {
                tryClickFirst(selectors = listOf(By.desc("Назад"), By.text("Назад")), timeoutMs = 900)
                device.pressBack()
                device.waitForIdle()
                SystemClock.sleep(180)
                startActivityAndWait()
                dismissPermissionDialogIfPresent()
            }
        }

        error("Unable to open 'Создать кредит' screen")
    }

    private fun MacrobenchmarkScope.tryOpenCreateCreditEntry(): Boolean {
        // Prefer stable tags first, then fallback to visible CTA text.
        return tryClickFirst(
            selectors = listOf(
                By.descContains("bp_add_credit_hero"),
                By.descContains("bp_add_credit_compact"),
                By.text("Добавить кредит"),
                By.textContains("Добавить кредит"),
                By.text("Создать кредит"),
                By.textContains("Создать кредит"),
                By.text("Оформить кредит"),
                By.textContains("Оформить кредит"),
                By.text("Новая заявка"),
                By.textContains("Новая заявка"),
                By.text("Кредит"),
            ),
            timeoutMs = 2_000
        )
    }

    private fun MacrobenchmarkScope.isCreateCreditScreenVisible(): Boolean =
        waitForAny(
            selectors = listOf(
                By.text("Создать кредит"),
                By.textContains("Выберите кредитный продукт"),
                By.text("Доступные продукты"),
            ),
            timeoutMs = 1_200
        ) != null

    private fun MacrobenchmarkScope.waitForCreateCreditScreen(): Boolean =
        waitForAny(
            selectors = listOf(
                By.text("Создать кредит"),
                By.textContains("Выберите кредитный продукт"),
                By.text("Доступные продукты"),
            ),
            timeoutMs = 8_000
        ) != null

    private fun MacrobenchmarkScope.selectConsumerCreditProduct() {
        waitForText("Создать кредит")
        waitForAny(
            selectors = listOf(By.text("Доступные продукты"), By.textContains("Выберите кредитный продукт")),
            timeoutMs = 10_000
        )
        device.waitForIdle()
        SystemClock.sleep(900)

        val clicked = waitAndClickProduct(
            selectors = listOf(
                By.descContains("bp_product_consumer_credit"),
                By.text("Потребительский кредит"),
                By.textContains("Потребительский"),
            ),
            timeoutMs = 30_000,
            postClickCheck = { ensureConsumerCreditFormOpened() }
        )

        if (!clicked) {
            error("Consumer credit product not found on 'Создать кредит' screen")
        }

        waitForAny(
            selectors = listOf(By.text("Личные данные"), By.text("Далее")),
            timeoutMs = 10_000
        ) ?: error("Consumer credit form did not open")
    }

    private fun MacrobenchmarkScope.clickFirst(selectors: List<BySelector>, label: String) {
        tapSafeArea()
        val node = waitForAny(selectors, timeoutMs = 10_000)
            ?: error("Element '$label' not found")
        node.click()
        device.waitForIdle()
    }

    private fun MacrobenchmarkScope.tryClickFirst(
        selectors: List<BySelector>,
        timeoutMs: Long = 2_000,
    ): Boolean {
        tapSafeArea()
        val node = waitForAny(selectors, timeoutMs = timeoutMs) ?: return false
        node.click()
        device.waitForIdle()
        return true
    }

    private fun MacrobenchmarkScope.stabilizeAfterInput() {
        SystemClock.sleep(350)
        tapSafeArea()
        device.waitForIdle()
        SystemClock.sleep(120)
    }

    private fun MacrobenchmarkScope.tapSafeArea() {
        val x = device.displayWidth / 2
        val y = (device.displayHeight * 0.12f).toInt().coerceAtLeast(1)
        device.click(x, y)
    }

    private fun MacrobenchmarkScope.waitAndClickProduct(
        selectors: List<BySelector>,
        timeoutMs: Long,
        postClickCheck: (MacrobenchmarkScope.() -> Boolean)? = null,
    ): Boolean {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        var attempt = 0

        while (SystemClock.uptimeMillis() < deadline) {
            tapSafeArea()

            waitForAny(selectors = selectors, timeoutMs = 700)?.let { found ->
                clickNodeCenter(found)
                device.waitForIdle()
                val isAccepted = postClickCheck?.invoke(this) ?: true
                if (isAccepted) return true
                SystemClock.sleep(250)
                continue
            }

            waitForAny(
                selectors = listOf(By.text("Обновить"), By.textContains("Обновить")),
                timeoutMs = 250
            )?.let { reload ->
                reload.click()
                device.waitForIdle()
                SystemClock.sleep(450)
                continue
            }

            val startY = (device.displayHeight * 0.76f).toInt()
            val endY = (device.displayHeight * 0.34f).toInt()
            val startX = device.displayWidth / 2

            if (attempt % 4 == 3) {
                device.swipe(startX, endY, startX, startY, 18)
            } else {
                device.swipe(startX, startY, startX, endY, 18)
            }
            device.waitForIdle()
            SystemClock.sleep(220)
            attempt++
        }

        return false
    }

    private fun MacrobenchmarkScope.clickNodeCenter(node: UiObject2) {
        val bounds = node.visibleBounds
        if (bounds.width() > 0 && bounds.height() > 0) {
            device.click(bounds.centerX(), bounds.centerY())
        } else {
            node.click()
        }
    }

    private fun MacrobenchmarkScope.ensureConsumerCreditFormOpened(): Boolean {
        val leftProductsScreen = waitForAny(
            selectors = listOf(By.text("Создать кредит")),
            timeoutMs = 2_500
        ) == null
        if (!leftProductsScreen) return false

        val isConsumer = waitForAny(selectors = listOf(By.text("Потребительский кредит")), timeoutMs = 2_500) != null
        if (isConsumer) return true

        if (tryClickFirst(selectors = listOf(By.desc("Назад"), By.text("Назад")), timeoutMs = 1_500) || device.pressBack()) {
            waitForCreateCreditScreen()
            SystemClock.sleep(350)
        }
        return false
    }

    private fun MacrobenchmarkScope.waitForVisibleWithScroll(label: String): UiObject2? {
        val selectors = listOf(By.text(label), By.textContains(label))
        repeat(6) {
            val node = waitForAny(selectors, timeoutMs = 1_200)
            if (node != null) return node
            device.swipe(
                device.displayWidth / 2,
                (device.displayHeight * 0.78f).toInt(),
                device.displayWidth / 2,
                (device.displayHeight * 0.32f).toInt(),
                20
            )
            device.waitForIdle()
        }
        return null
    }

    private fun MacrobenchmarkScope.waitForAny(
        selectors: List<BySelector>,
        timeoutMs: Long
    ): UiObject2? {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            selectors.forEach { selector ->
                device.findObject(selector)?.let { return it }
            }
            device.waitForIdle()
            SystemClock.sleep(120)
        }
        return null
    }
}
