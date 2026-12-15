package ru.ewik100.everfallbot.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Сервис пока работает в режиме наблюдения: получает события интерфейса,
 * но не нажимает кнопки и не перемещает персонажа автоматически.
 * Управляющие действия будут добавляться отдельно после проверки экранов игры.
 */
class EverfallAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Безопасная основа для последующего распознавания доступных UI-элементов.
    }

    override fun onInterrupt() = Unit
}
