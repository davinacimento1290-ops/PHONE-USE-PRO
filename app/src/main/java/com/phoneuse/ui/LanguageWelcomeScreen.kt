package com.phoneuse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoneuse.i18n.AppLanguage
import com.phoneuse.ui.theme.KeltaMark

@Composable
fun LanguageWelcomeScreen(onContinue: (AppLanguage) -> Unit) {
    var selected by rememberSaveable { mutableStateOf(AppLanguage.PORTUGUESE_BRAZIL) }
    val background = Color(0xFF09070D)
    val panel = Color(0xFF17111F)
    val purple = Color(0xFF9A4DFA)
    val muted = Color(0xFFB5A9C4)
    val heading = when (selected) {
        AppLanguage.ENGLISH -> "Choose your app language"
        AppLanguage.SPANISH -> "Elige el idioma de la aplicación"
        else -> "Escolha o idioma do aplicativo"
    }
    val subtitle = when (selected) {
        AppLanguage.ENGLISH -> "Choose the language used for menus, buttons and settings."
        AppLanguage.SPANISH -> "Elige el idioma de los menús, botones y ajustes."
        else -> "Selecione o idioma usado nos menus, botões e configurações."
    }
    val continueLabel = if (selected == AppLanguage.ENGLISH) "Continue" else "Continuar"
    val footer = when (selected) {
        AppLanguage.ENGLISH -> "You can change this later in Settings."
        AppLanguage.SPANISH -> "Puedes cambiarlo más tarde en Ajustes."
        else -> "Você poderá alterar essa opção nas configurações."
    }
    val options = listOf(
        Triple(AppLanguage.PORTUGUESE_BRAZIL, "🇧🇷", "Português (Brasil)"),
        Triple(AppLanguage.ENGLISH, "🇺🇸", "English"),
        Triple(AppLanguage.SPANISH, "🇪🇸", "Español"),
    )
    Column(
        Modifier.fillMaxSize().background(background).verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        KeltaMark(size = 76.dp)
        Spacer(Modifier.height(15.dp))
        Text("KELTA", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
        Text("INTELLIGENCE", color = purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        Spacer(Modifier.height(34.dp))
        Text(heading, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(subtitle, color = muted, fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 9.dp, bottom = 24.dp))
        options.forEach { (language, flag, label) ->
            val active = selected == language
            val shape = RoundedCornerShape(18.dp)
            Row(
                Modifier.fillMaxWidth().padding(bottom = 11.dp).clip(shape)
                    .background(if (active) Color(0xFF29183D) else panel)
                    .border(1.dp, if (active) purple else Color(0xFF34283F), shape)
                    .clickable { selected = language }
                    .padding(horizontal = 17.dp, vertical = 17.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(flag, fontSize = 32.sp)
                Column(Modifier.weight(1f).padding(start = 15.dp)) {
                    Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        when (language) {
                            AppLanguage.ENGLISH -> "App language"
                            AppLanguage.SPANISH -> "Idioma de la aplicación"
                            else -> "Idioma do aplicativo"
                        },
                        color = muted, fontSize = 12.sp,
                    )
                }
                if (active) Box(Modifier.size(10.dp).clip(CircleShape).background(purple))
            }
        }
        Spacer(Modifier.height(15.dp))
        Box(
            Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(18.dp))
                .background(purple).clickable { onContinue(selected) },
            contentAlignment = Alignment.Center,
        ) {
            Text(continueLabel, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Text(footer, Modifier.padding(top = 15.dp), color = muted, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}
