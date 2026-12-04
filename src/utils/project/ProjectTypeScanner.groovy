package utils.project

import groovy.json.JsonSlurper

class ProjectTypeScanners implements Serializable {

    private final def steps

    ProjectTypeScanner(def steps) {
        this.steps = steps
    }

    Map<String, String> detectProject(
            String baseDir = '.',
            String resourcePath = 'project-detection-rules.json'
    ) {
        print "it used this"
        String jsonContent = steps.libraryResource(resourcePath)
        return detectProjectFromJsonText(jsonContent, baseDir)
    }

    Map<String, String> detectProjectFromJsonText(String jsonContent, String baseDir = '.') {
        if (!jsonContent?.trim()) {
            steps.error("detectProjectFromJsonText: rule content cannot be empty")
        }

        Map parsed = parseJson(jsonContent)
        List<Map> rules = (parsed?.rules ?: []) as List<Map>
        String targetDir = baseDir?.trim() ?: '.'

        for (Map rule : rules) {
            List<String> markers = (rule.markers ?: []) as List<String>
            for (String marker : markers) {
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