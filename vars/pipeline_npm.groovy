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
            choice(name: 'BUILD_ENV', choices: 'dev\ntest\nuat\nprod', description: '请选择部署环境:')
            gitParameter(branchFilter: 'origin/(.*)', defaultValue: 'dev', name: 'BUILD_BRANCH', type: 'PT_BRANCH', description: '请选择分支:', useRepository: "${map.git}")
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

            stage('Debug') {
                steps {
                    script {
                        sh "sleep 999"
                    }
                }
            }

        }


    }
}