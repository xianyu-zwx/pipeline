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
                app: "admin-server",
                lang: 'boot',
                artifact: 'target/admin-server.jar',
                namespace: 'default',
                git: 'git@gitee.com:mmbluex/admin-server.git'
            ],
            [
                app: "gateway",
                lang: 'boot',
                artifact: 'target/gateway.jar',
                namespace: 'default',
                git: 'git@gitee.com:mmbluex/gateway.git'
            ],
            [
                app: "order",
                lang: 'boot',
                artifact: 'order-service/target/order-service.jar',
                namespace: 'default',
                git: 'git@gitee.com:mmbluex/order.git'
            ],
            [
                app: "distribution",
                lang: 'boot',
                namespace: 'default',
                artifact: 'distribution-service/target/distribution-service.jar',
                git: 'git@gitee.com:mmbluex/distribution.git'
            ],
            [
                app: "boot",
                lang: 'boot',
                artifact: 'target/boot.jar',
                namespace: 'devops',
                git: 'git@gitee.com:mmbluex/boot.git'
            ],
            [
                app: "mall-search",
                namespace: 'devops',
                lang: 'boot',
                artifact: 'mall-search/target/mall-search-1.0-SNAPSHOT.jar',
                git: 'git@gitee.com:mmbluex/mall.git'
            ],
            [
                app: "mall-portal",
                namespace: 'devops',
                lang: 'boot',
                artifact: 'mall-portal/target/mall-portal-1.0-SNAPSHOT.jar',
                git: 'git@gitee.com:mmbluex/mall.git'
            ],
            [
                app: "mall-admin-web",
                namespace: 'devops',
                lang: 'npm',
                artifact: 'dist',
                git: 'git@gitee.com:mmbluex/mall-admin-web.git'
            ],
            [
                app: "redis-spring-boot-starter",
                lang: 'jar',
                git: 'https://github.com/mogu1986/redis-spring-boot-starter.git'
            ],
            [
                app: "devops-core",
                lang: 'boot',
                artifact: 'devops-core/target/devops-core.jar',
                namespace: 'devops',
                git: 'git@gitee.com:mmbluex/devops.git'
            ],
            [
                app: "devops-git",
                lang: 'boot',
                artifact: 'devops-git/target/devops-git.jar',
                namespace: 'devops',
                git: 'git@gitee.com:mmbluex/devops.git'
            ],
            [
                app: "devops-jenkins",
                lang: 'boot',
                artifact: 'devops-jenkins/target/devops-jenkins.jar',
                namespace: 'devops',
                git: 'git@gitee.com:mmbluex/devops.git'
            ],
            //  front
            [
                app: "components",
                lang: 'nodejs',
                artifact: 'dist',
                compile: false,
                git: 'http://gitlab.top.mw/front/components.git'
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
