package io.github.mods.areacontrol

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.rwx.mod.api.ModSettingsContext

@Composable
internal fun AreaControlSettings(context: ModSettingsContext, selected: String, onSelect: (String) -> Unit) {
    val locale = context.locale
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            tr("Progress display", "进度显示方式", "Отображение прогресса", locale),
            style = MaterialTheme.typography.titleMedium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DisplayOption("HUD", selected == DISPLAY_HUD) { onSelect(DISPLAY_HUD) }
            DisplayOption(tr("Window", "窗口", "Окно", locale), selected == DISPLAY_WINDOW) { onSelect(DISPLAY_WINDOW) }
        }
        Text(
            tr(
                "HUD keeps a compact bar over the game. Window opens a full progress page from the in-game menu.",
                "HUD 在对局中显示紧凑进度条；窗口模式通过对局内菜单打开完整进度页。",
                "HUD показывает компактную полосу поверх игры. Окно открывает полную страницу прогресса из меню игры.",
                locale,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun DisplayOption(label: String, selected: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        modifier = Modifier.padding(vertical = 4.dp),
    ) { Text(label) }
}

private fun tr(en: String, zh: String, ru: String, locale: String): String =
    areaText(en, zh, ru).resolve(locale)
