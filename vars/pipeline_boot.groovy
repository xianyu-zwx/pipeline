/*
*  Description: java pipeline as code
*  Date: 2019-04-23 16:14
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
            timeout(time: 20, unit: 'MINUTES')
        }

        environment {
            APP = "${map.app}"
            LANG = "${map.lang}"
            APP_PORT = "${map.appPort}"
            GROUP= "${map.group}"
            ARTIFACT = "${map.artifact}"
            NS = "${map.namespace}"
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

            stage('CheckOut') {
                steps {
                    checkout([$class                           : 'GitSCM', branches: [[name: "${params.BUILD_BRANCH}"]],
                              doGenerateSubmoduleConfigurations: false,
                              extensions                       : [],
                              submoduleCfg                     : [],
                              userRemoteConfigs                : [[credentialsId: 'bitbucket_secret', url: map.git ]]])
//
//                    container('maven') {
//                        git branch: "${params.BUILD_BRANCH}", credentialsId: 'gitlab', url: map.git
//                    }
                }
            }

            stage('Get a Maven project') {
                steps {
                    configFileProvider([configFile(fileId: "maven-global-settings", variable: 'MAVEN_SETTINGS_ENV')]) {
                            container('maven') {
                                sh "mvn -s ${MAVEN_SETTINGS_ENV} deploy -B -P${params.BUILD_ENV} -Dfile.encoding=UTF-8 -Dmaven.test.skip=true -U"
                            }
                    }
                }
            }

            stage('Build with Kaniko') {
                steps {
                    configFileProvider([configFile(fileId: "Dockerfile", variable: 'DOCKER_FILE')]) {
                        sh "/kaniko/executor --context=${WORKSPACE} -f ${DOCKER_FILE} --build-arg JAR_PATH=${ARTIFACT} --build-arg JAR_NAME=${APP} --insecure --skip-tls-verify --cache=true --destination=${IMAGE_NAME}"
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
