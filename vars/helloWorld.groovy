import utils.docker.Constrant;
def call(){
    sh """
    whoami ${Constrant.EMAIL_MESSAGE}
    curl ifconfig.me
    echo "welcome to Shared Libary"
    """
}