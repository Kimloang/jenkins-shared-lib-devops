import utils.docker.Constraint
def call(){
    printf " Data is ${Constraint.EMAIL_MESSAGE}"
    script{
    sh """
    whoami
    curl ifconfig.me
    echo "welcome to Shared Libary"
    """
    }
}