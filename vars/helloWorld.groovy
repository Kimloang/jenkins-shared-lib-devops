import utils.docker.Constrant;
def call(){
    scritpt{
    ${Constrant.EMAIL_MESSAGE}
    sh """
    whoami
    curl ifconfig.me
    echo "welcome to Shared Libary"
    """
    }
}