package com.phoneuse.i18n

import android.os.LocaleList
import java.util.Locale

enum class AppLanguage(val label: String) {
    SYSTEM("System default"),
    PORTUGUESE_BRAZIL("Português (Brasil)"),
    ENGLISH("English"),
    SPANISH("Español"),
}

object Lang {
    @Volatile private var selected: AppLanguage = AppLanguage.SYSTEM
    @Volatile private var systemLocale: Locale = Locale.getDefault()
    @Volatile var korean: Boolean = isKorean(Locale.getDefault())

    fun setLanguage(language: AppLanguage, locales: LocaleList) {
        selected = language
        update(locales)
    }

    /** Called on startup/configuration changes. System mode follows Android's first preferred locale. */
    fun update(locales: LocaleList) {
        systemLocale = locales.takeIf { !it.isEmpty }?.get(0) ?: Locale.getDefault()
        refresh()
    }

    private fun refresh() {
        val effective = effectiveLanguage()
        korean = effective == null && isKorean(systemLocale)
    }

    private fun effectiveLanguage(): AppLanguage? = when (selected) {
        AppLanguage.SYSTEM -> when (systemLocale.language.lowercase(Locale.ROOT)) {
            "pt" -> AppLanguage.PORTUGUESE_BRAZIL
            "es" -> AppLanguage.SPANISH
            "ko" -> null
            else -> AppLanguage.ENGLISH
        }
        else -> selected
    }

    val name: String get() = when {
        korean -> "Korean"
        effectiveLanguage() == AppLanguage.PORTUGUESE_BRAZIL -> "Brazilian Portuguese"
        effectiveLanguage() == AppLanguage.SPANISH -> "Spanish"
        else -> "English"
    }

    val tag: String get() = when {
        korean -> "ko"
        effectiveLanguage() == AppLanguage.PORTUGUESE_BRAZIL -> "pt-BR"
        effectiveLanguage() == AppLanguage.SPANISH -> "es"
        else -> "en"
    }

    fun translate(en: String, ko: String): String {
        if (korean) return ko
        return when (effectiveLanguage()) {
            AppLanguage.PORTUGUESE_BRAZIL -> portuguese[en] ?: en
            AppLanguage.SPANISH -> spanish[en] ?: en
            else -> en
        }
    }

    fun isKorean(locale: Locale): Boolean = locale.language == "ko"

    // Core navigation, settings, and floating-panel strings. Unmapped legacy strings stay in English.
    private val portuguese = mapOf(
        "Back" to "Voltar", "Settings" to "Configurações", "Multitasking" to "Multitarefas",
        "How can I help?" to "Como posso ajudar?", "Your phone, in command" to "Seu celular, no seu comando",
        "App window mode" to "Modo de janela dos aplicativos", "Normal" to "Normal",
        "Split screen" to "Tela dividida", "Floating window" to "Janela flutuante",
        "Open an installed app" to "Abrir um aplicativo instalado",
        "Launch an app using the selected window mode" to "Abrir um aplicativo usando o modo de janela selecionado",
        "Normal, split screen or a floating window when the phone supports it" to "Normal, tela dividida ou janela flutuante, se o celular oferecer suporte",
        "Display and voice" to "Tela e voz", "Theme" to "Tema", "Text size" to "Tamanho do texto",
        "Speak by voice" to "Falar por voz", "Dictation wait time" to "Tempo de espera da ditado",
        "Read answers aloud" to "Ler respostas em voz alta", "Reads the answer when a task finishes" to "Lê a resposta quando uma tarefa termina",
        "Privacy" to "Privacidade", "About" to "Sobre", "Version" to "Versão",
        "Open-source licenses" to "Licenças de código aberto", "Libraries bundled in this app" to "Bibliotecas incluídas neste aplicativo",
        "Close" to "Fechar", "Follow system" to "Seguir o sistema", "Light" to "Claro", "Dark" to "Escuro",
        "Device language" to "Idioma do dispositivo", "System default" to "Padrão do sistema",
        "App language" to "Idioma do aplicativo", "Português (Brasil)" to "Português (Brasil)",
        "English" to "English", "Español" to "Español",
        "Add instruction…" to "Adicionar instrução…", "Screen touch is locked while I work" to "O toque na tela fica bloqueado enquanto trabalho",
        "Thinking" to "Pensando", "Operating the phone" to "Controlando o celular",
        "Waiting for your answer" to "Aguardando sua resposta", "Wrapping up" to "Finalizando",
        "Stop" to "Parar", "Still here. Send again when the task finishes" to "O texto continua aqui. Envie novamente quando a tarefa terminar",
        "You enter passwords yourself" to "Você digita suas senhas", "Confirm before deleting" to "Confirmar antes de excluir",
        "Export chats" to "Exportar conversas", "Delete all chats and memory" to "Excluir todas as conversas e memórias",
        "Notification summary" to "Resumo de notificações", "Proactive help" to "Ajuda proativa",
        "Daily summary" to "Resumo diário", "Quiet hours" to "Horário silencioso",
        "Screen content sent to the model" to "Conteúdo da tela enviado ao modelo",
        "Keep chat history" to "Manter histórico de conversas", "Forever" to "Para sempre",
        "Choose" to "Escolher", "Everything" to "Tudo", "Text only" to "Somente texto",
        "Chat + result side by side" to "Conversa + resultado lado a lado", "Chat only" to "Somente conversa",
        "Ideas for this screen" to "Ideias para esta tela", "Talk right away" to "Falar agora",
        "Fast" to "Rápido", "Slow" to "Lento", "Default" to "Padrão", "Large" to "Grande", "Largest" to "Maior",
        "You can type another answer" to "Você pode digitar outra resposta",
        "Tell me if you want it different" to "Diga se quiser de outro jeito",

        "Already running" to "Já existe uma tarefa em execução",
        "Cancel" to "Cancelar", "Save" to "Salvar", "Done" to "Concluído",
        "Continue" to "Continuar", "Next" to "Próximo", "Previous" to "Anterior",
        "Search" to "Pesquisar", "New chat" to "Nova conversa", "Chats" to "Conversas",
        "Chat history" to "Histórico de conversas", "Delete" to "Excluir",
        "Rename" to "Renomear", "Copy" to "Copiar", "Share" to "Compartilhar",
        "Loading" to "Carregando", "Error" to "Erro", "Retry" to "Tentar novamente",
        "Something went wrong" to "Algo deu errado", "No results" to "Nenhum resultado",
        "Permissions" to "Permissões", "Accessibility" to "Acessibilidade",
        "Enable accessibility" to "Ativar acessibilidade", "Allow" to "Permitir",
        "Microphone" to "Microfone", "Camera" to "Câmera", "Files" to "Arquivos",
        "Notifications" to "Notificações", "Battery" to "Bateria",
        "Connected" to "Conectado", "Disconnected" to "Desconectado",
        "Voice" to "Voz", "Language" to "Idioma", "General" to "Geral",
        "Appearance" to "Aparência", "Behavior" to "Comportamento",
        "Personalization" to "Personalização", "About you" to "Sobre você",
        "Answer length" to "Tamanho das respostas", "Short" to "Curta",
        "Detailed" to "Detalhada", "Tone" to "Tom", "Polite" to "Formal",
        "Casual" to "Informal", "Ask me anything" to "Pergunte qualquer coisa",
        "Task completed" to "Tarefa concluída", "Waiting" to "Aguardando",
        "Working" to "Trabalhando", "Preparing" to "Preparando",
        "Searching" to "Pesquisando", "Reading screen" to "Lendo a tela",
        "Taking action" to "Executando ação", "Checking result" to "Verificando o resultado",
        "Open app" to "Abrir aplicativo", "Choose app" to "Escolher aplicativo",
        "Installed apps" to "Aplicativos instalados", "Floating panel" to "Painel flutuante",
        "Run" to "Executar", "Stop task" to "Parar tarefa",
        "Task failed" to "Falha na tarefa", "Task stopped" to "Tarefa interrompida",
        "No internet connection" to "Sem conexão com a internet",
        "API key" to "Chave da API", "Model" to "Modelo", "Provider" to "Provedor",
        "Connect" to "Conectar", "Disconnect" to "Desconectar",
        "Test connection" to "Testar conexão", "Code" to "Código",
        "Preview" to "Prévia", "Run code" to "Executar código", "Output" to "Saída",
        "Clear" to "Limpar", "Select all" to "Selecionar tudo"
\n        "Normal opens apps full screen. Split screen asks Android to place the app beside Phone Use. Floating window requests a smaller freeform window; Android may ignore it on devices without freeform support." to "Normal abre aplicativos em tela cheia. Tela dividida pede ao Android para colocar o aplicativo ao lado do Phone Use. Janela flutuante solicita uma janela menor; o Android pode ignorar o pedido em aparelhos sem suporte a janelas livres."
    )
    private val spanish = mapOf(
        "Back" to "Volver", "Settings" to "Ajustes", "Multitasking" to "Multitarea",
        "How can I help?" to "¿Cómo puedo ayudarte?", "Your phone, in command" to "Tu teléfono, bajo tu control",
        "App window mode" to "Modo de ventana de aplicaciones", "Normal" to "Normal",
        "Split screen" to "Pantalla dividida", "Floating window" to "Ventana flotante",
        "Open an installed app" to "Abrir una aplicación instalada",
        "Launch an app using the selected window mode" to "Abrir una aplicación con el modo de ventana seleccionado",
        "Normal, split screen or a floating window when the phone supports it" to "Normal, pantalla dividida o ventana flotante si el teléfono lo admite",
        "Display and voice" to "Pantalla y voz", "Theme" to "Tema", "Text size" to "Tamaño del texto",
        "Speak by voice" to "Hablar por voz", "Dictation wait time" to "Tiempo de espera del dictado",
        "Read answers aloud" to "Leer respuestas en voz alta", "Reads the answer when a task finishes" to "Lee la respuesta cuando termina una tarea",
        "Privacy" to "Privacidad", "About" to "Acerca de", "Version" to "Versión",
        "Open-source licenses" to "Licencias de código abierto", "Libraries bundled in this app" to "Bibliotecas incluidas en esta aplicación",
        "Close" to "Cerrar", "Follow system" to "Seguir el sistema", "Light" to "Claro", "Dark" to "Oscuro",
        "Device language" to "Idioma del dispositivo", "System default" to "Predeterminado del sistema",
        "App language" to "Idioma de la aplicación", "Português (Brasil)" to "Português (Brasil)",
        "English" to "English", "Español" to "Español",
        "Add instruction…" to "Añadir instrucción…", "Screen touch is locked while I work" to "La pantalla queda bloqueada mientras trabajo",
        "Thinking" to "Pensando", "Operating the phone" to "Controlando el teléfono",
        "Waiting for your answer" to "Esperando tu respuesta", "Wrapping up" to "Finalizando",
        "Stop" to "Detener", "Still here. Send again when the task finishes" to "El texto sigue aquí. Vuelve a enviarlo cuando termine la tarea",
        "You enter passwords yourself" to "Tú introduces las contraseñas", "Confirm before deleting" to "Confirmar antes de eliminar",
        "Export chats" to "Exportar conversaciones", "Delete all chats and memory" to "Eliminar todas las conversaciones y recuerdos",
        "Notification summary" to "Resumen de notificaciones", "Proactive help" to "Ayuda proactiva",
        "Daily summary" to "Resumen diario", "Quiet hours" to "Horario silencioso",
        "Screen content sent to the model" to "Contenido de pantalla enviado al modelo",
        "Keep chat history" to "Conservar historial de chats", "Forever" to "Para siempre",
        "Choose" to "Elegir", "Everything" to "Todo", "Text only" to "Solo texto",
        "Chat + result side by side" to "Chat + resultado lado a lado", "Chat only" to "Solo chat",
        "Ideas for this screen" to "Ideas para esta pantalla", "Talk right away" to "Hablar ahora",
        "Fast" to "Rápido", "Slow" to "Lento", "Default" to "Predeterminado", "Large" to "Grande", "Largest" to "Más grande",
        "You can type another answer" to "Puedes escribir otra respuesta",
        "Tell me if you want it different" to "Dime si quieres que sea diferente",
        "Normal opens apps full screen. Split screen asks Android to place the app beside Phone Use. Floating window requests a smaller freeform window; Android may ignore it on devices without freeform support." to "Normal abre aplicaciones a pantalla completa. Pantalla dividida pide a Android colocar la aplicación junto a Phone Use. Ventana flotante solicita una ventana más pequeña; Android puede ignorarlo en dispositivos sin soporte para ventanas libres."
    )
}

fun tr(en: String, ko: String): String = Lang.translate(en, ko)
