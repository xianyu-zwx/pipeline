/*
*  Description: java pipeline as code
*  Date: 2019-04-23 16:14
*  Author: gaowei
*/
def call(Map map) {

    def yamlTxt = libraryResource("KubernetesPod.yaml")

    pipeline {

        agent {
            kubernetes {
                label 'mypod'
                yaml yamlTxt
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
                    container('maven') {
                        git branch: "${params.BUILD_BRANCH}", credentialsId: 'gitlab', url: map.git
                    }
                }
            }            

            stage('Get a Maven project') {
                steps {
                    configFileProvider(
                        [configFile(fileId: "maven-global-settings", variable: 'MAVEN_SETTINGS_ENV')]) {
                            container('maven') {
                                sh 'pwd'
                                sh 'mvn -version'
                                sh "mvn -s ${MAVEN_SETTINGS_ENV} clean package -B -P${params.BUILD_ENV} -Dfile.encoding=UTF-8 -Dmaven.test.skip=true -U"
                            }
                    }                    

                }
            }

        }

    }
}
