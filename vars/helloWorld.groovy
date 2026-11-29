import utils.docker.Constrant;
def call(){
    sh """
    ${Constrant.EMAIL_MESSAGE}
    whoami
    curl ifconfig.me
    echo "welcome to Shared Libary"
    """
}