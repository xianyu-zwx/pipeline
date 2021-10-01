/*
*  Description: java pipeline as code
*  Date: 2021-10-01 08:54
*  Author: gaowei
*/
def call(Map map) {
    pipeline {

        agent {
            kubernetes {
                defaultContainer 'kaniko'
                yaml libraryResource("KubernetesPod.yaml")
            }

        }

        options {
            buildDiscarder(logRotator(numToKeepStr: '50'))
            disableConcurrentBuilds()
            timeout(time: 30, unit: 'MINUTES')
            timestamps()
        }

        environment {
            APP = "${map.app}"
            LANG = "${map.lang}"

            ARTIFACT = "${map.artifact}"

            IMAGE_NAME = "registry.cn-shanghai.aliyuncs.com/mmblue/${JOB_NAME}:${BUILD_ID}"
        }

        parameters {
            choice(name: 'BUILD_ENV', choices: 'dev\ntest\nuat', description: 'Please choose env:')
            gitParameter(branchFilter: 'origin/(.*)', defaultValue: 'master', name: 'BUILD_BRANCH', type: 'PT_BRANCH', description: 'Please choose branch:', useRepository: "${map.git}")
        }

        stages {

            stage('Auth') {
                when {
                    expression {
                        return !isDev()
                    }
                }
                steps {
                    auth()
                }
            }

            stage('Delete Dir') {
                steps {
                    deleteDir()
                }
            }

            stage('Check Out') {
                steps {
                    script {
                        git branch: "${params.BUILD_BRANCH}", credentialsId: 'gitlab', url: map.git
                    }
                }
            }

//            stage('拉取配置') {
//                steps {
//                    script {
//                        sh "git clone -b ${params.BUILD_ENV} http://gitlab.top.mw/devops/config.git mw_config"
//                        sh "mv mw_config/${env.APP}/nginx.conf ./"
//                        sh "rm -rf mw_config"
//                        sh "ls -lh"
//                    }
//                }
//            }

            stage('build') {
                when {
                    expression {
                        return isIgnore(map)
                    }
                }
                steps {
                    container('nodejs') {
                        sh "yarn install"
                        sh "yarn run build"
                    }
                }
            }

            stage('Build with Kaniko') {
                steps {
                    configFileProvider([configFile(fileId: "Dockerfile", variable: 'DOCKER_FILE')]) {
                        sh "/kaniko/executor --context=${WORKSPACE} -f `pwd`/Dockerfile -c `pwd` --build-arg JAR_PATH=${ARTIFACT} --insecure --skip-tls-verify --cache=true --destination=${IMAGE_NAME}"
                    }
                }
            }

            stage('Deploy') {
                steps {
                    configFileProvider([configFile(fileId: "${params.BUILD_ENV}-k8s-config", variable: 'config')]) {
                        container('kubectl') {
                            sh "kubectl --kubeconfig ${config} -n devops set image deployment ${env.APP} ${env.APP}=${IMAGE_NAME}"
                        }
                    }
                }
            }

        }


    }
}