// src/utils/project/ProjectTypeScanner.groovy
package utils.project

import groovy.json.JsonSlurper

class ProjectTypeScanner implements Serializable {

    private final def steps

    private static final List<Map> RULES = [
            [type: 'maven',  language: 'java',       markers: ['pom.xml']],
            [type: 'gradle', language: 'java',       markers: ['build.gradle', 'build.gradle.kts', 'settings.gradle', 'settings.gradle.kts']],
            [type: 'nodejs', language: 'javascript', markers: ['package.json']]
            
    ]

    private static final List<Map> FRONTEND_SIGNATURES = [
            [type: 'react',   deps: ['react', 'react-dom']],
            [type: 'nextjs',  deps: ['next']],
            [type: 'vue',     deps: ['vue']],
            [type: 'nuxt',    deps: ['nuxt']],
            [type: 'angular', deps: ['@angular/core']],
            [type: 'svelte',  deps: ['svelte']],
    ]

    ProjectTypeScanner(def steps) {
        this.steps = steps
    }

    Map<String, String> detectProject(String baseDir = '.') {
        String targetDir = baseDir?.trim() ?: '.'

        for (Map rule : RULES) {
            for (String marker : (rule.markers as List<String>)) {
                if (fileExistsIn(targetDir, marker)) {
                    String buildFile = joinPath(targetDir, marker)

                    if (rule.type == 'nodejs') {
                        String frontendType = detectFrontendFramework(buildFile)
                        if (frontendType) {
                            return [
                                    type     : frontendType,
                                    language : 'javascript',
                                    buildFile: buildFile
                            ]
                        }
                    }

                    return [
                            type     : rule.type as String,
                            language : rule.language as String,
                            buildFile: buildFile
                    ]
                }
            }
        }

        return [
                type     : 'unknown',
                language : 'unknown',
                buildFile: ''
        ]
    }

    private String detectFrontendFramework(String packageJsonPath) {
        String content = steps.readFile(packageJsonPath)
        Map pkg = parseJson(content)
        Map deps = [:]
        deps.putAll((pkg.dependencies ?: [:]) as Map)
        deps.putAll((pkg.devDependencies ?: [:]) as Map)

        for (Map sig : FRONTEND_SIGNATURES) {
            for (String dep : (sig.deps as List<String>)) {
                if (deps.containsKey(dep)) {
                    return sig.type as String
                }
            }
        }
        return null
    }

    @NonCPS
    private Map parseJson(String text) {
        return new JsonSlurper().parseText(text) as Map
    }

    private boolean fileExistsIn(String dir, String fileName) {
        return steps.fileExists(joinPath(dir, fileName))
    }

    private String joinPath(String dir, String fileName) {
        String cleanDir = dir.replaceAll('/+$', '')
        return (cleanDir == '.' || cleanDir.isEmpty()) ? fileName : "${cleanDir}/${fileName}"
    }
}