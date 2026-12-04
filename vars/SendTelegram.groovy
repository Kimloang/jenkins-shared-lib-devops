// vars/sendTelegramMessage.groovy

def call(String message) {
    withCredentials([
        string(credentialsId: 'telegram-bot-token', variable: 'BOT_TOKEN'),
        string(credentialsId: 'telegram-chat-id',   variable: 'CHAT_ID')
    ]) {
        def url = new URL("https://api.telegram.org/bot${env.BOT_TOKEN}/sendMessage")
        def conn = url.openConnection()
        conn.setRequestMethod("POST")
        conn.setDoOutput(true)
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

        def body = "chat_id=${URLEncoder.encode(env.CHAT_ID, 'UTF-8')}" +
                   "&text=${URLEncoder.encode(message, 'UTF-8')}" +
                   "&parse_mode=Markdown"

        conn.outputStream.withWriter("UTF-8") { it << body }

        def code = conn.responseCode
        def resp = code < 400 ? conn.inputStream.text : conn.errorStream.text
        echo "Telegram [${code}]: ${resp}"
    }
}