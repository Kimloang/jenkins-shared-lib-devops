// src/utils/project/ProjectTypeScanner.groovy
package utils.project

class ProjectTypeScanner implements Serializable {

    private final def steps

    ProjectTypeScanner(def steps) {
        this.steps = steps
    }

    Map<String, String> detectProject(
            String baseDir = '.',
            String resourcePath = 'project-detection-rules.yml'
    ) {
        String yamlContent = steps.libraryResource(resourcePath)
        return detectProjectFromYamlText(yamlContent, baseDir)
    }

    Map<String, String> detectProjectFromYamlText(String yamlContent, String baseDir = '.') {
        if (!yamlContent?.trim()) {
            steps.error("detectProjectFromYamlText: YAML rule content cannot be empty")
        }

        Map parsed = steps.readYaml(text: yamlContent) as Map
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

    private boolean fileExistsIn(String dir, String fileName) {
        return steps.fileExists(joinPath(dir, fileName))
    }

    private String joinPath(String dir, String fileName) {
        String cleanDir = dir.replaceAll('/+$', '')
        return (cleanDir == '.' || cleanDir.isEmpty()) ? fileName : "${cleanDir}/${fileName}"
    }
}