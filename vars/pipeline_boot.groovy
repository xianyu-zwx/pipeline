/*
*  Description: java pipeline as code
*  Date: 2019-04-23 16:14
*  Author: gaowei
*/
def call(Map map) {

    def yamlTxt = """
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

    println("=================" + yamlTxt)

    def cfg_text = libraryResource("KubernetesPod.yaml")

    println(cfg_text)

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
        }

        parameters {
            choice(name: 'BUILD_ENV', choices: 'dev\ntest\nuat\nmaster', description: 'Please choose env:')
            gitParameter(branchFilter: 'origin/(.*)', defaultValue: 'master', name: 'BUILD_BRANCH', type: 'PT_BRANCH', description: 'Please choose branch:', useRepository: "${map.git}")
        }

        stages {

            stage('Get a Maven project') {
                steps {
                    container('maven') {
                        git branch: "${params.BUILD_BRANCH}", credentialsId: 'gitlab', url: map.git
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

        }

    }
}
