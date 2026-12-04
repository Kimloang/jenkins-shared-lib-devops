// vars/sendTelegramMessage.groovy

def call(String message) {
    withCredentials([
        string(credentialsId: 'BOT_TOKEN', variable: 'BOT_TOKEN'),
        string(credentialsId: 'CHAT_ID',   variable: 'CHAT_ID')
    ]) {
         sh """
            curl -s -X POST "https://api.telegram.org/bot\${BOT_TOKEN}/sendMessage" \\
                 --data-urlencode "chat_id=\${CHAT_ID}" \\
                 --data-urlencode "text=${message}" \\
                 -d parse_mode=Markdown
        """
    }
}