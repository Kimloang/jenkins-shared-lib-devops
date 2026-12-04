// src/utils/project/ProjectTypeScanner.groovy
package utils.project

class ProjectTypeScanner implements Serializable {

    private final def steps

    private static final List<Map> RULES = [
            [type: 'maven',  language: 'java',       markers: ['pom.xml']],
            [type: 'gradle', language: 'java',       markers: ['build.gradle', 'build.gradle.kts', 'settings.gradle', 'settings.gradle.kts']],
            [type: 'nodejs', language: 'javascript', markers: ['package.json']]
    ]

    ProjectTypeScanner(def steps) {
        this.steps = steps
    }

    Map<String, String> detectProject(String baseDir = '.') {
        String targetDir = baseDir?.trim() ?: '.'

        for (Map rule : RULES) {
            for (String marker : (rule.markers as List<String>)) {
                if (fileExistsIn(targetDir, marker)) {
                    return [
                            type     : rule.type as String,
                            language : rule.language as String,
                            buildFile: joinPath(targetDir, marker)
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

    private boolean fileExistsIn(String dir, String fileName) {
        return steps.fileExists(joinPath(dir, fileName))
    }

    private String joinPath(String dir, String fileName) {
        String cleanDir = dir.replaceAll('/+$', '')
        return (cleanDir == '.' || cleanDir.isEmpty()) ? fileName : "${cleanDir}/${fileName}"
    }
}