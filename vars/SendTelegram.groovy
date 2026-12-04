def call(Map args = [:]){
    String msg = args.message?.toString()?.trim()
    String botCred = args.botTokenCred?.toString()?.trim() ?: null
    String chatCred = args.chatIdCred?.toString()?.trim() ?: null
    String mode = args.containsKey('parseMode') ? (args.parseMode?.toString()?.trim() ?: null) : 'HTML'
    if (!msg?.trim()) {
        error("sendTelegramMessage: message cannot be empty")
    }
    withCredentials([
            string(credentialsId: 'BOT_TOKEN', variable: 'BOT_TOKEN'),
            string(credentialsId: 'BAT_GROUP_ID', variable: 'CHAT_ID')
    ]) {
        println ${CHAT_ID}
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