def call(String message,
         String botTokenCred = null,
         String chatIdCred = null){
    println "test"
    if (!message?.trim()) {
        error("sendTelegramMessage: message cannot be empty")
    }
    String resolvedBotTokenCred = botTokenCred?.trim() ?: 'TELEGRAM_BOT_TOKEN'
    String resolvedChatIdCred   = chatIdCred?.trim()   ?: 'TELEGRAM_CHAT_ID'
    withCredentials([
            string(credentialsId: resolvedBotTokenCred, variable: 'BOT_TOKEN'),
            string(credentialsId: resolvedChatIdCred, variable: 'CHAT_ID')
    ]) {
        def parseModeArg = "--data-urlencode \"parse_mode=HTML\""
        sh """
            set -euo pipefail
            curl -sS -X POST "https://api.telegram.org/bot\${BOT_TOKEN}/sendMessage" \
                --data-urlencode "chat_id=\${CHAT_ID}" \
                --data-urlencode "text=${message}" \
                ${parseModeArg} \
                | grep -q '"ok":true'
        """
    }
}