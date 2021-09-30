def call(env, kubeExec) {
    configFileProvider([configFile(fileId: "${env}-k8s-config", variable: 'config')]) {
        kubeExec("docker run --rm -v ${config}:/.kube/config meiwu.tencentcloudcr.com/library/kubectl:1.15")
    }
}