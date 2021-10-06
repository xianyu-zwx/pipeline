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
            k8s = credentials("dev-kubeconfig")
        }

        parameters {
            choice(name: 'BUILD_ENV', choices: 'dev\ntest\nuat', description: '请选择部署环境:')
            gitParameter(branchFilter: 'origin/(.*)', defaultValue: 'dev', name: 'BUILD_BRANCH', type: 'PT_BRANCH', description: '请选择分支:', useRepository: "${map.git}")
        }

        stages {

            stage('认证') {
                when {
                    expression {
                        return !isDev()
                    }
                }
                steps {
                    auth()
                }
            }

            stage('清空目录') {
                steps {
                    deleteDir()
                }
            }

            stage('拉取代码') {
                steps {
                    script {
//                        checkout([$class                           : 'GitSCM', branches: [[name: "${params.BUILD_BRANCH}"]],
//                                  doGenerateSubmoduleConfigurations: false,
//                                  extensions                       : [],
//                                  submoduleCfg                     : [],
//                                  userRemoteConfigs                : [[credentialsId: 'slave', url: map.git ]]])

                          println("${k8s}")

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

//            stage('编译') {
//                steps {
//                    configFileProvider([configFile(fileId: "maven-global-settings", variable: 'MAVEN_SETTINGS_ENV')]) {
//                        container('maven') {
//                            sh "mvn -s ${MAVEN_SETTINGS_ENV} deploy -B -P${params.BUILD_ENV} -Dfile.encoding=UTF-8 -Dmaven.test.skip=true -U"
//                        }
//                    }
//                }
//            }

//            stage('构建镜像') {
//                steps {
//                    configFileProvider([configFile(fileId: "Dockerfile", variable: 'DOCKER_FILE')]) {
//                        sh "/kaniko/executor --context=${WORKSPACE} -f ${DOCKER_FILE} --build-arg JAR_PATH=${env.ARTIFACT} --build-arg JAR_NAME=${APP} --insecure --skip-tls-verify --cache=true --destination=${IMAGE_NAME}"
//                    }
//                }
//            }

            stage('部署') {
                steps {
//                    configFileProvider([configFile(fileId: "${params.BUILD_ENV}-kubeconfig", variable: 'config')]) {
                        container('kubectl') {
                            script {
                                sh "sleep 9999"
                                sh "kubectl --kubeconfig ${k8s} -n ${env.NS} set image deployment ${env.APP} ${env.APP}=${IMAGE_NAME}"
                            }
                        }
//                    }
                }
            }

        }

    }
}
