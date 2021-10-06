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
            choice(name: 'BUILD_ENV', choices: 'dev\ntest\nuat', description: '请选择部署环境:')
            gitParameter(branchFilter: 'origin/(.*)', defaultValue: 'master', name: 'BUILD_BRANCH', type: 'PT_BRANCH', description: '请选择分支:', useRepository: "${map.git}")
        }

        stages {

//            stage('Auth') {
//                when {
//                    expression {
//                        return !isDev()
//                    }
//                }
//                steps {
//                    auth()
//                }
//            }

            stage('del') {
                steps {
                    deleteDir()
                }
            }

            stage('checkout') {
                steps {
                    script {
                        checkout([$class                           : 'GitSCM', branches: [[name: "${params.BUILD_BRANCH}"]],
                                  doGenerateSubmoduleConfigurations: false,
                                  extensions                       : [],
                                  submoduleCfg                     : [],
                                  userRemoteConfigs                : [[credentialsId: 'slave', url: map.git ]]])


//                        def projectInfo = readMavenPom file: 'pom.xml'
//
//                        println("app_version: ${projectInfo.version}")
//                        println("artifactId : ${projectInfo.artifactId}")
//
//                        env.ARTIFACT = "target/${projectInfo.artifactId}-${projectInfo.version}.jar"
//                        log.debug("ARTIFACT= ${env.ARTIFACT}")
                    }
                }
            }

            stage('build') {
                steps {
                    configFileProvider([configFile(fileId: "maven-global-settings", variable: 'MAVEN_SETTINGS_ENV')]) {
                        container('maven') {
                            sh "mvn -s ${MAVEN_SETTINGS_ENV} deploy -B -P${params.BUILD_ENV} -Dfile.encoding=UTF-8 -Dmaven.test.skip=true -U"
                        }
                    }
                }
            }

            stage('makefile') {
                steps {
                    configFileProvider([configFile(fileId: "Dockerfile", variable: 'DOCKER_FILE')]) {
                        sh "/kaniko/executor --context=${WORKSPACE} -f ${DOCKER_FILE} --build-arg JAR_PATH=${env.ARTIFACT} --build-arg JAR_NAME=${APP} --insecure --skip-tls-verify --cache=true --destination=${IMAGE_NAME}"
                    }
                }
            }

            stage('deploy') {
                environment {
                    AN_KUBE_CONFIG = credentials("${params.BUILD_ENV}-kubeconfig")
                }
                steps {
                    container('kubectl') {
                        script {
                            sh "kubectl --kubeconfig ${AN_KUBE_CONFIG} -n ${env.NS} set image deployment ${env.APP} ${env.APP}=${IMAGE_NAME}"
                        }
                    }
                }
            }

        }

    }
}
