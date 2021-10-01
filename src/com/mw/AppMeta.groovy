package com.mw

class AppMeta {

    def meta = [
            //  jar
            [
                    app: "framework-parent",
                    lang: "jar",
                    git: "https://github.com/mogu1986/framework-parent.git"
            ],
            [
                    app: "feign-spring-boot-starter",
                    lang: 'jar',
                    git: 'https://github.com/mogu1986/feign-spring-boot-starter.git'
            ],
            [
                    app: "boot",
                    lang: 'boot',
                    artifact: 'target/boot.jar',
                    git: 'https://gitee.com/mmbluex/boot.git'
            ],
            [
                    app: "jenkins-vue",
                    lang: 'npm',
                    artifact: 'dist',
                    git: 'https://gitee.com/mmbluex/jenkins-vue.git'
            ],
            [
                    app: "redis-spring-boot-starter",
                    lang: 'jar',
                    git: 'https://github.com/mogu1986/redis-spring-boot-starter.git'
            ],
            [
                    app: "distribution",
                    lang: 'java',
                    namespace: 'default',
                    artifact: 'distribution-service/target/distribution-service.jar',
                    git: 'https://github.com/mogu1986/distribution.git'
            ],
            [
                    app: "order",
                    lang: 'java',
                    namespace: 'default',
                    artifact: 'order-service/target/order-service.jar',
                    git: 'https://github.com/mogu1986/order.git'
            ],
            //     start
            [
                    app: "mw-parent",
                    lang: 'jar',
                    git: 'http://gitlab.top.mw/mw-core/mw-parent.git'
            ],
            [
                    app: "mw-cloud-website",
                    lang: 'java',
                    namespace: 'dev',
                    artifact: 'target/mw-cloud-website.jar',
                    git: 'http://gitlab.top.mw/mw-website/mw-cloud-website.git'
            ],
            //  base
            [
                    app: "base",
                    lang: 'java',
                    artifact: 'base-service/target/base-service.jar',
                    git: 'http://gitlab.top.mw/base/base.git'
            ],
            // mes
            [
                    app: "mw-mes",
                    lang: 'java',
                    namespace: 'dev',
                    artifact: 'mw-mes-web/target/mw-mes-web.jar',
                    git: 'http://gitlab.top.mw/mes/mw-mes.git'
            ],
            //  front
            [
                    app: "surmax-admin-vue",
                    lang: 'nodejs',
                    artifact: 'dist',
                    git: 'http://gitlab.top.mw/front/surmax-admin-vue.git'
            ],
            [
                    app: "components",
                    lang: 'nodejs',
                    artifact: 'dist',
                    compile: false,
                    git: 'http://gitlab.top.mw/front/components.git'
            ],
            [
                    app: "mes-manager-vue",
                    lang: 'nodejs',
                    artifact: 'dist',
                    git: 'http://gitlab.top.mw/front/mes-manager-vue.git'
            ],
            [
                    app: "sync-harbor",
                    lang: 'sync-harbor'
            ],
            [
                    app: "release",
                    lang: 'release'
            ]
    ]

    def getMeta(String app) {
        def result = meta.find { value ->

            if (value.app.equals(app)) {
                return value
            }
            return null
        }
        return result
    }

    def getNamespace(String app) {
        def meta = this.getMeta(app)
        if (meta == null) {
            return null
        }
        return meta.get('namespace')
    }

    def getJavaOpts(Map map, String env) {
        def optsMap = map.get('javaOpts')
        def opts = optsMap.get(env)
        map.put('javaOpts', opts)
    }

    def getEnv(String env) {
        if (env.equals("dev")) {
            return "dev"
        }
        return "test"
//        return "release"
    }

    def getStr(String json) {
        def jsonSlpuer = new groovy.json.JsonSlurperClassic()
        def rs = jsonSlpuer.parseText(json)
        return rs
    }

}
