def call(){
    sh """
    whoami
    curl ifconfig.me
    echo "welcome to Shared Libary"
    """
}