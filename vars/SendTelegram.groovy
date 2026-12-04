def call(Map args = [:]) {
    String msg = args?.message?.toString()?.trim()
    String botCred = normalizeBlankToNull(args?.botTokenCred)
    String chatCred = normalizeBlankToNull(args?.chatIdCred)
    String mode = args?.containsKey('parseMode') ? normalizeBlankToNull(args?.parseMode) : 'HTML'

    call(msg, botCred, chatCred, mode)
}

def call(
    String message,
    String botTokenCred = null,
    String chatIdCred = null,
    String parseMode = 'HTML'
) {
    def steps = this

    String cleanMessage = message?.trim()
    if (!cleanMessage) {
        steps.error("sendTelegramMessage: message cannot be empty")
    }

    String resolvedBotTokenCred = normalizeBlankToNull(botTokenCred) ?: 'TELEGRAM_BOT_TOKEN'
    String resolvedChatIdCred   = normalizeBlankToNull(chatCred ?: chatIdCred) ?: 'TELEGRAM_CHAT_ID'
    String resolvedParseMode    = normalizeBlankToNull(parseMode)

    steps.withCredentials([
        steps.string(credentialsId: resolvedBotTokenCred, variable: 'BOT_TOKEN'),
        steps.string(credentialsId: resolvedChatIdCred, variable: 'CHAT_ID')
    ]) {
        def parseModeArg = resolvedParseMode ? "--data-urlencode \"parse_mode=${resolvedParseMode}\"" : ""

        steps.sh """
            set -euo pipefail
            curl -sS -X POST "https://api.telegram.org/bot\${BOT_TOKEN}/sendMessage" \
                --data-urlencode "chat_id=\${CHAT_ID}" \
                --data-urlencode "text=${escapeForDoubleQuotes(cleanMessage)}" \
                ${parseModeArg} \
                | grep -q '"ok":true'
        """
    }
}

@NonCPS
private String normalizeBlankToNull(Object value) {
    if (value == null) {
        return null
    }
    String trimmed = value.toString().trim()
    return trimmed.isEmpty() ? null : trimmed
}

@NonCPS
private String escapeForDoubleQuotes(String value) {
    return value
        .replace('\\', '\\\\')
        .replace('"', '\\"')
        .replace('$', '\\$')
        .replace('`', '\\`')
}