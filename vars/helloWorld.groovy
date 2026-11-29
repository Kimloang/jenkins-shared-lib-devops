import utils.docker.Constrant;
def call(){
    sh """
    whoami ${Constant.EMAIL_MESSAGE}
    curl ifconfig.me
    echo "welcome to Shared Libary"
    """
}