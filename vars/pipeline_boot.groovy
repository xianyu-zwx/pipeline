/*
*  Description: java pipeline as code
*  Date: 2019-04-23 16:14
*  Author: gaowei
*/
def call(Map map) {
    pipeline {

        agent {
            kubernetes {
                label 'mypod'
                yaml """
                    apiVersion: v1
                    kind: Pod
                    metadata:
                      labels:
                        some-label: some-label-value
                    spec:
                      containers:
                      - name: maven
                        image: maven:alpine
                        command:
                        - cat
                        tty: true
                      - name: busybox
                        image: busybox
                        command:
                        - cat
                        tty: true
                    """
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

            SYNC_TOKEN = credentials("sync-token")

            IMAGE_NAME = "${HARBOR}/library/${JOB_NAME}:${BUILD_ID}"

            DD_DEV = credentials("dd_dev")
            DD_TEST = credentials("dd_test")
            DD_UAT = credentials("dd_uat")
            DD_PROD = credentials("dd_prod")
        }

        parameters {
            choice(name: 'BUILD_ENV', choices: 'dev\ntest\nuat', description: '请选择部署环境:')
            gitParameter(branchFilter: 'origin/(.*)', defaultValue: 'dev', name: 'BUILD_BRANCH', type: 'PT_BRANCH', description: '请选择分支:', useRepository: "${map.git}")
        }

        stages {

            stage('Get a Maven project') {
                steps {
                    container('maven') {
                        git branch:'main', url: 'https://github.com/mogu1986/boot.git'
                        sh 'mvn -version'
                        sh 'pwd'
                    }
                }
            }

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

            stage('清空目录') {
                steps {
                    deleteDir()
                }
            }


            stage('单元测试') {
                when {
                    expression {
                        return false
                    }
                }
                steps {
                    allure([
                            disabled: false,
                            includeProperties: false,
                            jdk: '',
                            reportBuildPolicy: 'ALWAYS',
                            results: [[path: 'output/allure']]
                    ])
                }
            }

            stage('自动化测试') {
                when {
                    expression {
                        return !isUat()
                    }
                }
                failFast true
                parallel {
                    stage('UI自动化测试') {
                        steps {
                            echo "并行1"
                        }
                    }
                    stage('性能自动化测试') {
                        steps {
                            echo "并行二"
                        }
                    }
                    stage('接口自动化测试') {
                        steps {
                            echo "In stage Nested 1 within Branch C"
                        }
                    }
                }
            }

        }

    }
}
